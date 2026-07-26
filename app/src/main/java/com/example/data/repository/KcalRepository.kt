package com.example.data.repository

import com.example.data.database.KcalDao
import com.example.data.model.*
import com.example.data.api.GeminiHelper
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

class KcalRepository(private val kcalDao: KcalDao) {

    val userProfileFlow: Flow<UserProfileEntity?> = kcalDao.getUserProfileFlow()
    val allMealLogsFlow: Flow<List<MealLogEntity>> = kcalDao.getAllMealLogsFlow()
    val allWaterLogsFlow: Flow<List<WaterLogEntity>> = kcalDao.getAllWaterLogsFlow()
    val allWeightLogsFlow: Flow<List<WeightLogEntity>> = kcalDao.getAllWeightLogsFlow()
    val coachMessagesFlow: Flow<List<CoachMessageEntity>> = kcalDao.getCoachMessagesFlow()

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        kcalDao.insertUserProfile(profile)
    }

    suspend fun insertMealLog(meal: MealLogEntity) {
        kcalDao.insertMealLog(meal)
    }

    suspend fun deleteMealLog(id: Int) {
        kcalDao.deleteMealLog(id)
    }

    suspend fun clearMealLogs() {
        kcalDao.clearAllMealLogs()
    }

    suspend fun insertWaterLog(water: WaterLogEntity) {
        kcalDao.insertWaterLog(water)
    }

    suspend fun clearWaterLogs() {
        kcalDao.clearAllWaterLogs()
    }

    suspend fun insertWeightLog(weight: WeightLogEntity) {
        kcalDao.insertWeightLog(weight)
    }

    suspend fun clearWeightLogs() {
        kcalDao.clearAllWeightLogs()
    }

    suspend fun insertCoachMessage(msg: CoachMessageEntity) {
        kcalDao.insertCoachMessage(msg)
    }

    suspend fun clearCoachMessages() {
        kcalDao.clearCoachMessages()
    }

    /**
     * AI Food recognition via gemini-3.5-flash.
     * Expects returned format in JSON:
     * {
     *   "predictedDishName": String,
     *   "items": [ { "name": String, "portion": String, "calories": Int, "protein": Int, "carbs": Int, "fat": Int } ],
     *   "confidenceScore": Int (usually 0-100),
     *   "summaryText": String
     * }
     */
    suspend fun analyzeFoodPhoto(base64Image: String): String {
        val systemPrompt = """
            You are Kcal AI's medical-grade vision model specializing in Indian and global foods. 
            Identify the food items on the plate separately with portion estimates, cooking method, calories, protein, carbs, and fat. 
            Be extremely precise. Factor in regional Indian preparations (e.g. pressure cooked dal vs fry, heavy ghee/butter use).
            Return values calibrated for standard Indian restaurant or home serving portions.
            Output JSON strictly matching this schema:
            {
              "predictedDishName": "Name of the main dish (e.g. South Indian Thali, Idli Vada)",
              "items": [
                { "name": "Item name", "portion": "Portion size (e.g., 2 pieces, 1 cup)", "calories": 150, "protein": 4, "carbs": 30, "fat": 2 }
              ],
              "confidenceScore": 92,
              "summaryText": "Brief clinical-themed summary of properties (e.g. high carbohydrate density, low protein, ideal with a side of curd)."
            }
        """.trimIndent()

        val prompt = "Analyze this meal photo. Return information in the specified JSON schema."
        return GeminiHelper.generateVisionResponse(base64Image, prompt, systemPrompt)
    }

    /**
     * AI Voice parser inputs. Hinglish friendly.
     * Expects:
     * {
     *   "items": [ { "name": String, "portion": String, "calories": Int, "protein": Int, "carbs": Int, "fat": Int } ]
     * }
     */
    suspend fun parseVoiceLog(voiceInput: String): String {
        val systemPrompt = """
            You are Kcal AI's Natural Language food logger. Parse Hinglish and regional dialects mixed with English.
            Extract food items, quantities, and map them to appropriate calories, protein (g), carbs (g), and fat (g).
            Example: "Maine do roti aur paneer bhurji khayi subah" -> extract 2 Roti/Chapati and 1 serving of Paneer Bhurji.
            Output JSON strictly matching this schema:
            {
              "items": [
                { "name": "Roti", "portion": "2 pieces", "calories": 160, "protein": 6, "carbs": 30, "fat": 1 },
                { "name": "Paneer Bhurji", "portion": "1 cup", "calories": 240, "protein": 14, "carbs": 6, "fat": 18 }
              ]
            }
        """.trimIndent()

        return GeminiHelper.generateJsonResponse(voiceInput, systemPrompt)
    }

    /**
     * Conversational Health Coach AI.
     * Integrates user stats, preferences and conditions for advice.
     */
    suspend fun getCoachResponse(
        userMessage: String,
        history: List<CoachMessageEntity>,
        profile: UserProfileEntity?
    ): String {
        val userBioContext = profile?.let {
            """
            User bio: Name: ${it.name}, Age: ${it.age}, Gender: ${it.gender}, Weight: ${it.currentWeight}kg, Target: ${it.targetWeight}kg, Height: ${it.height}cm.
            Activity Level: ${it.activityLevel}.
            Dietary Preferences: ${it.dietaryPreferences}.
            Allergies: ${it.allergies}.
            Medical conditions: ${it.medicalConditions}.
            Food Culture: ${it.foodCulture}.
            Current Calorie Target: ${it.calorieTarget} kcal, Macro splits: P=${it.proteinTarget}g, C=${it.carbTarget}g, F=${it.fatTarget}g.
            """.trimIndent()
        } ?: "No profile data loaded."

        val systemPrompt = """
            You are Kcal AI's certified 24/7 personal nutrition and health coach. 
            Your personality: Warm, highly encouraging, authoritative but approachable, culturally aware (especially regarding Indian regional contexts, e.g., you understand South/North Indian thali, regional snacks, vada options, and ghee's traditional relevance).
             Never replace a doctor—you must add a short medical disclaimer if the user asks about heavy health conditions.
            $userBioContext
            Use clinical-grade precision. Keep replies conversational, helpful, and split with clear bullet-points where appropriate.
        """.trimIndent()

        // Build simple conversational prompt wrapper including 10 recent messages
        val historyStr = history.takeLast(12).joinToString("\n") {
            "${it.sender}: ${it.content}"
        }
        val fullPrompt = "$historyStr\nUSER: $userMessage\nCOACH:"

        return GeminiHelper.generateResponse(fullPrompt, systemPrompt)
    }

    /**
     * Generates a weekly 7-day Indian meal plan based on goals.
     */
    suspend fun generateWeeklyMealPlan(profile: UserProfileEntity?): String {
        val userBioContext = profile?.let {
            """
            Goals: ${it.goals}.
            Dietary Preferences: ${it.dietaryPreferences}.
            Allergies: ${it.allergies}.
            Medical Conditions: ${it.medicalConditions}.
            Food Culture: ${it.foodCulture}.
            Calorie Target: ${it.calorieTarget} kcal, P=${it.proteinTarget}g, C=${it.carbTarget}g, F=${it.fatTarget}g.
            """.trimIndent()
        } ?: "Default Healthy Weight Loss, Vegetarian, 1800Kcal"

        val systemPrompt = """
            You are Kcal AI's Senior Dietitian. Generate a professional 7-day meal plan based on:
            $userBioContext
            Each day has Breakfast, Lunch, Dinner, and 2 Snack templates (with regional recipes, portion, prep-time, calories, protein, carbs, fat, and step-by-step instructions).
            Output JSON matching this structural outline:
            {
              "mealPlanner": [
                {
                  "day": "Day 1",
                  "meals": [
                    { "type": "Breakfast", "name": "Masala Oats", "portion": "1 bowl", "prepTime": "10 mins", "calories": 250, "protein": 8, "carbs": 35, "fat": 5, "instructions": "Boil oats, add spices, paneer, and veggies." },
                    { "type": "Snack 1", "name": "Apple", "portion": "1 medium", "prepTime": "2 mins", "calories": 80, "protein": 0, "carbs": 20, "fat": 0, "instructions": "Slice and enjoy." },
                    { "type": "Lunch", "name": "Roti Dal Sabzi", "portion": "2 rotis + dal + bhindi", "prepTime": "30 mins", "calories": 450, "protein": 15, "carbs": 65, "fat": 12, "instructions": "Prepare standard dal tadka and roasted okra." },
                    { "type": "Snack 2", "name": "Roasted Chana", "portion": "1 handful", "prepTime": "2 mins", "calories": 110, "protein": 6, "carbs": 18, "fat": 2, "instructions": "Ready to eat dry snack." },
                    { "type": "Dinner", "name": "Paneer Soya Chunks Bhurji", "portion": "1 plate", "prepTime": "15 mins", "calories": 350, "protein": 22, "carbs": 15, "fat": 15, "instructions": "Toss paneer cubes and cooked soya chunks in pan." }
                  ]
                }
              ]
            }
            Return ONLY the strict JSON format containing all 7 days (Day 1, Day 2, Day 3, Day 4, Day 5, Day 6, Day 7). Keep names descriptive and aligned with Indian diets.
        """.trimIndent()

        return GeminiHelper.generateJsonResponse("Generate full 7-day plan.", systemPrompt)
    }
}
