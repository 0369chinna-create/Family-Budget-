package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiAdviceService {
    private const val TAG = "GeminiAdviceService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun getSavingAdvice(
        familyMembers: List<FamilyMember>,
        income: IncomeSource?,
        expenses: List<Expense>,
        goals: List<SavingsGoal>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API Key is not configured. Please add your GEMINI_API_KEY in the AI Studio Secrets panel."
        }

        val totalIncome = income?.totalIncome ?: 0.0
        val totalFixed = expenses.filter { it.isFixed }.sumOf { it.amount }
        val totalVariable = expenses.filter { !it.isFixed }.sumOf { it.amount }
        val totalExpenses = totalFixed + totalVariable
        val remaining = totalIncome - totalExpenses

        // Build the prompt containing the user financial situation
        val prompt = """
            You are a wise financial advisor specializing in middle-class family financial planning.
            Analyze the following family financial state and give highly actionable, personalized saving and investment advice.
            
            FAMILY PROFILE:
            ${familyMembers.joinToString("\n") { "- ${it.name} (${it.relationship}, Age: ${it.age})" }}
            
            INCOME (Current Month):
            - Net Monthly Salary: ₹${income?.netSalary ?: 0.0}
            - Dividends/Interest: ₹${income?.dividends ?: 0.0}
            - Agricultural Income: ₹${income?.agricultural ?: 0.0}
            - Other Income: ₹${income?.other ?: 0.0}
            - Total Net Monthly Income: ₹$totalIncome
            
            MONTHLY EXPENSES (50/30/20 Rule Analysis):
            - Fixed Needs (Target 50% = ₹${totalIncome * 0.5}): ₹$totalFixed (${String.format("%.1f", if (totalIncome > 0) (totalFixed / totalIncome) * 100 else 0.0)}%)
            - Variable Wants (Target 30% = ₹${totalIncome * 0.3}): ₹$totalVariable (${String.format("%.1f", if (totalIncome > 0) (totalVariable / totalIncome) * 100 else 0.0)}%)
            - Current Remaining for Savings/Debt (Target 20% = ₹${totalIncome * 0.2}): ₹$remaining (${String.format("%.1f", if (totalIncome > 0) (remaining / totalIncome) * 100 else 0.0)}%)
            
            SAVINGS GOALS & SCHEMES:
            ${goals.joinToString("\n") { "- ${it.title} (${it.type}): Current ₹${it.currentAmount} / Target ₹${it.targetAmount} (Rate: ${it.interestRate}%, Tenure: ${it.tenureYears} yrs)" }}
            
            INSTRUCTIONS:
            Provide advice structured as:
            1. 50/30/20 Budget Evaluation: Are they overspending? Specifically evaluate needs vs wants. Mention if variable spending exceeds 30%.
            2. Asset Allocation Advisory: Recommend stock/mutual funds vs fixed assets based on the ages of family members (Age <40: 70% Risky / 30% Fixed; 40-60: 50/50; >60: 30/70).
            3. Scheme Opportunities: Advise on utilizing RD (6.7% rate), Sukanya Suvidha for daughters < 10 (8.2% rate), and PPF (7.1% rate) based on their family makeup.
            4. Concrete action items to improve their saving streak.
            
            Keep the tone warm, respectful, practical, and highly tailored. Focus on Indian middle-class context (Rupees ₹). Max 300-400 words. Format with clean bullet points and bold headers.
        """.trimIndent()

        try {
            // Build direct JSON request to avoid complex serialization issues
            val requestJson = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Gemini API call failed: code=${response.code}, body=$errBody")
                    return@withContext "Error: Gemini API returned status ${response.code}. Please ensure your API Key is valid."
                }

                val responseBodyStr = response.body?.string()
                if (responseBodyStr.isNullOrEmpty()) {
                    return@withContext "Error: Empty response from Gemini."
                }

                val responseJson = JSONObject(responseBodyStr)
                val candidates = responseJson.getJSONArray("candidates")
                if (candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.getJSONObject("content")
                    val parts = content.getJSONArray("parts")
                    if (parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).getString("text")
                    }
                }
                "Could not extract advice from response."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to call Gemini API", e)
            "Unable to fetch personalized saving advice due to: ${e.localizedMessage ?: "Unknown error"}. Check your internet connection."
        }
    }
}
