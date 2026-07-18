package com.example.data

import com.example.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class Part(val text: String)

data class Content(val parts: List<Part>)

data class GenerateContentRequest(
    val contents: List<Content>
)

data class GeminiSuggestionResult(
    val storeName: String,
    val productName: String,
    val description: String,
    val additionalCost: Double,
    val localSlangReason: String
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): okhttp3.ResponseBody
}

object GeminiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val api: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    suspend fun getSmartSuggestions(cartItems: List<CartItem>): List<GeminiSuggestionResult> {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Return curated local backup suggestion logic immediately!
            return getBackupSuggestions(cartItems)
        }

        val cartSummary = cartItems.joinToString(", ") { "${it.quantity}x ${it.product.name} from ${it.product.storeName}" }
        val prompt = """
            You are a smart Nigerian urban logistics AI model. The user has these items in their cart: [$cartSummary].
            They are ordering from a multi-store delivery app called "ORDER AT ONCE".
            Suggest 2 complementary items they should add from these nearby partner merchants:
            - Chicken Republic
            - The Place Restaurant
            - Domino's Pizza
            - Hubmart Supermarket
            - Medplus Pharmacy
            - Drinks.ng Outlet
            - SLOT Gadgets
            
            Return ONLY a raw JSON array matching this schema:
            [
              {
                "storeName": "Name of Store",
                "productName": "Name of Product",
                "description": "Short delicious description",
                "additionalCost": 1500.0,
                "localSlangReason": "A comical, witty, local Nigerian broken English (Pidgin) recommendation on why they need this, keeping it brief and extremely funny."
              }
            ]
            Do not include markdowns, code blocks, or extra text. Only JSON.
        """.trimIndent()

        return try {
            val request = GenerateContentRequest(listOf(Content(listOf(Part(prompt)))))
            val responseBody = api.generateContent(apiKey, request)
            val jsonString = responseBody.string()
            
            // Extract JSON array from text candidates
            val textValue = extractTextFromGeminiResponse(jsonString)
            parseSuggestionsJson(textValue)
        } catch (e: Exception) {
            getBackupSuggestions(cartItems)
        }
    }

    private fun extractTextFromGeminiResponse(rawJson: String): String {
        // Simple search for first text block in candidates -> content -> parts -> text
        try {
            val startIndex = rawJson.indexOf("\"text\": \"")
            if (startIndex != -1) {
                var textSnippet = rawJson.substring(startIndex + 9)
                val endIndex = textSnippet.indexOf("\"")
                if (endIndex != -1) {
                    textSnippet = textSnippet.substring(0, endIndex)
                        .replace("\\n", "\n")
                        .replace("\\\"", "\"")
                    
                    // Now find the json array inside if model wrapped it in markdown
                    val arrayStart = textSnippet.indexOf("[")
                    val arrayEnd = textSnippet.lastIndexOf("]")
                    if (arrayStart != -1 && arrayEnd != -1 && arrayEnd > arrayStart) {
                        return textSnippet.substring(arrayStart, arrayEnd + 1)
                    }
                    return textSnippet
                }
            }
        } catch (_: Exception) {}
        return ""
    }

    private fun parseSuggestionsJson(jsonText: String): List<GeminiSuggestionResult> {
        val list = mutableListOf<GeminiSuggestionResult>()
        try {
            // Regex parsing or manual token scanning to avoid complex library matching
            val jsonClean = jsonText.trim()
            if (jsonClean.startsWith("[") && jsonClean.endsWith("]")) {
                val objects = jsonClean.substring(1, jsonClean.length - 1).split("},")
                for (obj in objects) {
                    val rawObj = if (obj.endsWith("}")) obj else "$obj}"
                    val storeVal = getValueForKey(rawObj, "storeName") ?: "Drinks.ng Outlet"
                    val prodVal = getValueForKey(rawObj, "productName") ?: "Chilled Chapman Drink"
                    val descVal = getValueForKey(rawObj, "description") ?: "Ice-cold refreshing mocktail."
                    val costVal = getValueForKey(rawObj, "additionalCost")?.toDoubleOrNull() ?: 900.0
                    val slangVal = getValueForKey(rawObj, "localSlangReason") ?: "Cold chapman to step down the Jollof. Body go select sharp sharp!"
                    list.add(GeminiSuggestionResult(storeVal, prodVal, descVal, costVal, slangVal))
                }
            }
        } catch (e: Exception) {
            return emptyList()
        }
        return list.ifEmpty { throw Exception("Parse fail") }
    }

    private fun getValueForKey(objStr: String, key: String): String? {
        val keyPattern = "\"$key\":\\s*\"([^\"]*)\""
        val regex = Regex(keyPattern, RegexOption.IGNORE_CASE)
        val match = regex.find(objStr)
        if (match != null) {
            return match.groupValues[1]
        }
        // fall back for numeric values like additionalCost
        val numPattern = "\"$key\":\\s*([0-9.]+)"
        val numRegex = Regex(numPattern, RegexOption.IGNORE_CASE)
        val numMatch = numRegex.find(objStr)
        return numMatch?.groupValues?.get(1)
    }

    private fun getBackupSuggestions(cartItems: List<CartItem>): List<GeminiSuggestionResult> {
        // Let's analyze what stores are in the cart
        val hasPizza = cartItems.any { it.product.storeId == "dominos" }
        val hasRice = cartItems.any { it.product.storeId == "chicken_republic" || it.product.storeId == "the_place" }
        val hasPharmacy = cartItems.any { it.product.storeId == "medplus" }

        return when {
            hasPizza -> listOf(
                GeminiSuggestionResult(
                    storeName = "Drinks.ng Outlet",
                    productName = "Golden Chilled Chapman Drink",
                    description = "Freshly mixed fruit infusion chapman mocktail style.",
                    additionalCost = 900.0,
                    localSlangReason = "Pizza contains plenty cheese o! You need this chilled chapman to flush am with premium speed! 🍹"
                ),
                GeminiSuggestionResult(
                    storeName = "Medplus Pharmacy",
                    productName = "Panadol Extra Pain Relief",
                    description = "Fast comfort for food coma headache or stress reliefs.",
                    additionalCost = 950.0,
                    localSlangReason = "Because that cheese weight will knock you off to sleep. Keep this close just in case! 💊"
                )
            )
            hasRice -> listOf(
                GeminiSuggestionResult(
                    storeName = "Drinks.ng Outlet",
                    productName = "Chilled Coca-Cola Pet Pack",
                    description = "6-Pack carbonated refreshing coke bottles.",
                    additionalCost = 1500.0,
                    localSlangReason = "Smokey Nigerian Jollof without cold Coke is a complete dry setup! Step down your Jollof with cola. 🥤"
                ),
                GeminiSuggestionResult(
                    storeName = "Chicken Republic",
                    productName = "Yam Fries with Pepper Sauce",
                    description = "Crispy golden yams directly fried.",
                    additionalCost = 1200.0,
                    localSlangReason = "Add some yam fries to nibble on. Jollof rice is good but side snacks carry extra blessing! 🍟"
                )
            )
            hasPharmacy -> listOf(
                GeminiSuggestionResult(
                    storeName = "Drinks.ng Outlet",
                    productName = "Eva Premium Water",
                    description = "Purified spring drinking mineral water pack.",
                    additionalCost = 2200.0,
                    localSlangReason = "You can't swallow tablets without premium soft water! No go choke, add hydration pack. 💧"
                ),
                GeminiSuggestionResult(
                    storeName = "Hubmart Supermarket",
                    productName = "Dano Full Cream Milk Powder",
                    description = "Instant rich milk sachet.",
                    additionalCost = 2800.0,
                    localSlangReason = "Recovering bodies need stamina. Combine milk with the meds to gain strength sharp-sharp!"
                )
            )
            else -> listOf(
                GeminiSuggestionResult(
                    storeName = "Drinks.ng Outlet",
                    productName = "Golden Chilled Chapman Drink",
                    description = "Fruity sparkling Nigerian mocktail treat.",
                    additionalCost = 900.0,
                    localSlangReason = "Chilled Chapman na premium joint, it step down absolutely any street food beautifully! 🍹"
                ),
                GeminiSuggestionResult(
                    storeName = "Chicken Republic",
                    productName = "Spicy Refuel Meal",
                    description = "Jollof rice and legendary chicken fried crispy.",
                    additionalCost = 2400.0,
                    localSlangReason = "Since we are ordering, make we add legendary spicy refuel chicken make we secure extra lunch. No dull! 🍗"
                )
            )
        }
    }
}
