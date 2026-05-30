package com.example.services

import android.util.Log
import com.example.BuildConfig
import com.example.data.BankDetails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiAnalystService {
    private const val TAG = "GeminiAnalyst"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun generateAnalysisReport(
        principal: Double,
        isSenior: Boolean,
        withTds: Boolean,
        banks: List<BankDetails>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is not set. Generating high-quality local analysis.")
            return@withContext generateLocalAnalysis(principal, isSenior, withTds, banks)
        }

        val prompt = buildAnalysisPrompt(principal, isSenior, withTds, banks)

        try {
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBodyJson = JSONObject().apply {
                val contentsArray = org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                }
                put("contents", contentsArray)
                // Add system instructions for formatting
                put("systemInstruction", JSONObject().apply {
                    put("parts", org.json.JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", "You are an expert Indian Certified Financial Planner (CFP) specializing in Fixed Income investments and safe treasury assets. Provide standard, helpful advice in beautiful Markdown. Do not include salutations or verbose preamble.")
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(requestBodyJson.toString().toRequestBody(mediaType))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: ""
                    Log.e(TAG, "API call failed with code ${response.code}: $errorBody")
                    return@withContext "API Error: Failed to fetch online analysis (${response.code}). Falling back to local calculator intelligence.\n\n" + 
                        generateLocalAnalysis(principal, isSenior, withTds, banks)
                }

                val bodyText = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyText)
                val candidates = responseJson.optJSONArray("candidates")
                val firstCandidate = candidates?.optJSONObject(0)
                val content = firstCandidate?.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                val firstPart = parts?.optJSONObject(0)
                val text = firstPart?.optString("text")

                if (!text.isNullOrBlank()) {
                    text
                } else {
                    "Empty response from analyzer. Fallback analysis:\n\n" + 
                        generateLocalAnalysis(principal, isSenior, withTds, banks)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during analysis generation", e)
            "Could not connect to live financial service (${e.localizedMessage}). Utilizing offline local calculator intelligence:\n\n" +
                generateLocalAnalysis(principal, isSenior, withTds, banks)
        }
    }

    private fun buildAnalysisPrompt(
        principal: Double,
        isSenior: Boolean,
        withTds: Boolean,
        banks: List<BankDetails>
    ): String {
        val bankSummary = banks.joinToString("\n") { bank ->
            "- **${bank.name}**: Regular Rates: ${bank.regularRates.joinToString(", ")}% | Senior Rate Bonus: +${bank.seniorCitizenBonus}%"
        }

        return """
        Please write a customized FD Investment Analysis and Strategy Report based on these variables:
        - **Investment Principal**: ₹${String.format("%,.2f", principal)}
        - **Senior Citizen Status**: ${if (isSenior) "Yes (Senior citizen interest rates apply)" else "No (Regular rates apply)"}
        - **TDS Deduction Simulation**: ${if (withTds) "Enabled (10% Tax on annual interest exceeding limit)" else "Disabled"}

        Our current bank interest rate catalog:
        $bankSummary

        Your report should include:
        1. **Rate Assessment**: Briefly highlight which banks offer the maximum yielded returns for 1-Year and 5-Year terms for this individual.
        2. **Laddering Advisory**: Formulate how splitting ₹${String.format("%,.2f", principal)} into 5 different maturities under the laddering concept optimizes liquidity and protects against changing interest environments (interest rate risk). Specify the exact breakdown of ₹${String.format("%,.2f", principal / 5.0)} per year.
        3. **Tax/TDS Impact Analysis**: Advise how TDS deductions impact their final yields (annual interest accrued vs compounding efficiency) and provide a professional tip to manage/reduce TDS (like Form 15G or 15H).
        Keep the tone encouraging, highly analytical, and professionally organized in clean Markdown bullet points. Emphasize numerical clarity.
        """.trimIndent()
    }

    private fun generateLocalAnalysis(
        principal: Double,
        isSenior: Boolean,
        withTds: Boolean,
        banks: List<BankDetails>
    ): String {
        // High quality local fallback generated offline
        val regularSeniorText = if (isSenior) "Senior Citizen (+0.50% premium)" else "Regular Standard Individual"
        val maxBank = banks.maxByOrNull { it.regularRates.last() + (if (isSenior) it.seniorCitizenBonus else 0.0) }
        val max5YRate = (maxBank?.regularRates?.last() ?: 7.50) + (if (isSenior) maxBank?.seniorCitizenBonus ?: 0.5 else 0.0)
        
        val basePart = principal / 5.0

        return """
        ### 📊 Offline Advisory & Portfolio Strategy Report
        *(Note: Set up your GEMINI_API_KEY in the AI Studio Secrets panel to unlock custom active generative wisdom reports!)*

        This calculated report assesses optimal placements for your principal profile of **₹${String.format("%,.2f", principal)}** as a **$regularSeniorText**.

        ---

        #### 1. 📈 Interest Rate Comparison Assessment
        - **Premium Rate Advantage**: The highest yielding 5-Year FD option in your database is **${maxBank?.name}** at **${String.format("%.2f", max5YRate)}%** per annum.
        - **Short-term Placement**: For short-term liquidity (1-Year), **State Bank of India** and **Post Office** provide highly stable 1-Year rates.
        - **Growth Projections**: Sticking to a single bank's 5-Year tenure without laddering yields a total compounding growth, but locks up 100% of your funds for half a decade.

        ---

        #### 2. 🪜 The Laddering Advantage (Liquidity Optimization)
        By splitting your investment of **₹${String.format("%,.2f", principal)}** into 5 FDs of **₹${String.format("%,.2f", basePart)}** maturing vertically each year:
        - **Protection from Lock-In**: Every 12 months, ₹${String.format("%,.2f", basePart)} + accrued compounding maturity is paid out, giving you guaranteed annual cash flows.
        - **Reinvestment Loop**: By reinvesting each matured tranche into a fresh high-yield 5-Year FD, you will soon establish a perpetual mature loop where you enjoy both **high 5-Year interest rates** and **annual 1/5th liquidity**.
        - **Mitigates Inflation**: If interest rates rise in Year 2 or 3, you are not trapped in a low-rate long-term lock-in. You can reinvest the newly maturing ₹${String.format("%,.2f", basePart)} at the higher interest rates of that time.

        ---

        #### 3. 🛡️ Tax & TDS (Tax Deducted at Source) Insights
        - **Threshold limits**: Under the simulated tax system:
          - Regular citizens pay TDS if interest exceeds **₹40,000** annually.
          - Senior citizens pay TDS if interest exceeds **₹50,000** annually.
        - **Efficiency Impact**: Since interest is deducted at the source annually (at 10%), enabling TDS reduces the compounding principal base for subsequent years.
        - **CFP Pro-Tip**: To prevent automatic TDS deductions if your total annual taxable income is below the exemption limits, submit **Form 15G** (Regular) or **Form 15H** (Senior Citizens) directly to your bank at the start of each fiscal year.
        """.trimIndent()
    }
}
