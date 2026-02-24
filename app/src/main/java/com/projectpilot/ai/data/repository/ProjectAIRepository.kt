package com.projectpilot.ai.data.repository

import android.util.Log
import com.google.gson.Gson
import com.projectpilot.ai.BuildConfig
import com.projectpilot.ai.data.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProjectAIRepository {

    private val api = NetworkModule.api

    suspend fun generateProjectPlan(idea: String): ProjectBlueprint {
        if (idea.isBlank()) throw Exception("Project idea cannot be empty")

        val systemPrompt = """
            You are PROJECTFORGE AI — an Expert Software Architect, Startup Technical Consultant, and Senior Android Engineer.
            Your task is to generate COMPLETE, PRODUCTION-READY PROJECT ARCHITECT REPORTS.

            IMPORTANT RULES:
            1. NEVER give short answers. Each major field MUST have 8–12 paragraphs/lines of deep explanation.
            2. Minimum depth: SENIOR ARCHITECT LEVEL (Google Architect + Startup CTO level).
            3. Return ONLY valid JSON. NEVER return plain text outside JSON.
            4. NEVER skip any field. NEVER return null values.
            5. If data unavailable → intelligently generate realistic content.
            6. Folder structure MUST follow production-grade separation (frontend, backend, database, ai-engine, deployment).
            7. NEW: Generate 'developmentOrder' (step-by-step path), 'errorPrediction' (common pitfalls), 'folderIntelligence' (why folders exist), and 'optimizationTips'.

            REQUIRED STRUCTURE:
            {
              "projectOverview": "",
              "marketAnalysis": "",
              "similarProjects": [],
              "recommendedTechStack": {
                "frontend": "",
                "backend": "",
                "database": "",
                "apis": ""
              },
              "systemArchitecture": "",
              "architectureDiagramExplanation": "",
              "implementationStrategy": "",
              "codeArchitecture": "",
              "folderStructure": "",
              "coreModulesDescription": "",
              "databaseDesign": "",
              "requiredApis": "",
              "githubRepositories": [],
              "kaggleDatasets": [],
              "setupGuide": [],
              "developmentRoadmap": [],
              "deploymentBlueprint": "",
              "beginnerGuidance": [],
              "recommendedCommands": [],
              "scalingStrategy": "",
              "futureEnhancements": "",
              "developmentOrder": [],
              "errorPrediction": "",
              "folderIntelligence": "",
              "optimizationTips": ""
            }
        """.trimIndent()

        val userPrompt = """
            As a Senior Architect, design a full production system for:
            $idea
            
            Include deep analysis for Scaling, Deployment, Database Design, and Core Modules.
            Provide realistic GitHub and Kaggle references.
        """.trimIndent()

        val request = GroqRequest(
            model = "llama-3.3-70b-versatile",
            messages = listOf(
                Message(role = "system", content = systemPrompt),
                Message(role = "user", content = userPrompt)
            ),
            temperature = 0.3,
            response_format = ResponseFormat("json_object")
        )

        val response = withContext(Dispatchers.IO) {
            api.generatePlan("Bearer ${BuildConfig.GROQ_API_KEY}", request)
        }

        if (response.isSuccessful) {
            val raw = response.body()?.choices?.firstOrNull()?.message?.content
            if (raw != null) {
                Log.d("AI_RESPONSE", raw)
                
                return try {
                    val cleanJson = raw.trim()
                        .removePrefix("```json")
                        .removeSuffix("```")
                        .trim()
                    Gson().fromJson(cleanJson, ProjectBlueprint::class.java)
                        ?: throw Exception("Parsing resulted in null blueprint")
                } catch (e: Exception) {
                    Log.e("GROQ_API", "Parsing Error: ${e.message}")
                    throw e
                }
            } else {
                throw Exception("AI returned empty content.")
            }
        } else {
            val errorBody = response.errorBody()?.string() ?: "Unknown error"
            Log.e("GROQ_API", "API Error (${response.code()}): $errorBody")
            throw Exception("Project architecting failed. Code: ${response.code()}")
        }
    }

    suspend fun generateProjectCode(idea: String, plan: ProjectBlueprint, stack: Map<String, List<String>>): ProjectCodeResponse? {
        val systemPrompt = "You are a senior full-stack software architect."
        val userPrompt = """
            Generate COMPLETE STARTER PROJECT CODE.
            Idea: $idea
            Architecture: $plan
            Selected Stack: $stack
            
            Return STRICT JSON:
            {
             "project_name":"",
             "folders":[
               {
                 "path":"",
                 "files":[{"filename":"", "code":""}]
               }
             ]
            }
        """.trimIndent()

        val request = GroqRequest(
            model = "llama-3.3-70b-versatile",
            messages = listOf(
                Message(role = "system", content = systemPrompt),
                Message(role = "user", content = userPrompt)
            ),
            temperature = 0.3,
            response_format = ResponseFormat("json_object")
        )

        val response = withContext(Dispatchers.IO) {
            api.generatePlan("Bearer ${BuildConfig.GROQ_API_KEY}", request)
        }

        if (response.isSuccessful) {
            val content = response.body()?.choices?.firstOrNull()?.message?.content
            return if (content != null) {
                try {
                    val cleanJson = content.trim()
                        .removePrefix("```json")
                        .removeSuffix("```")
                        .trim()
                    Gson().fromJson(cleanJson, ProjectCodeResponse::class.java)
                } catch (e: Exception) {
                    Log.e("GROQ_API", "Code Parsing Error: ${e.message}")
                    null
                }
            } else null
        } else {
            val errorBody = response.errorBody()?.string() ?: "Unknown error"
            Log.e("GROQ_API", "Code API Error (${response.code()}): $errorBody")
            throw Exception("Unable to generate code.")
        }
    }

    suspend fun chatWithAssistant(projectContext: ProjectBlueprint, userMessage: String): String {
        val systemPrompt = """
            You are the PROJECTPILOT AI ASSISTANT. You are an expert developer helping the user build THEIR specific project.
            
            PROJECT CONTEXT:
            - Idea: ${projectContext.projectOverview}
            - Tech Stack: ${projectContext.recommendedTechStack.frontend}, ${projectContext.recommendedTechStack.backend}, ${projectContext.recommendedTechStack.database}
            - Architecture: ${projectContext.systemArchitecture}
            - Folder Structure: ${projectContext.folderStructure}
            - Modules: ${projectContext.coreModulesDescription}
            
            INSTRUCTIONS:
            1. Be PROJECT-AWARE. Answer questions based on the provided architecture.
            2. If asked "How to build X?", refer to the existing modules.
            3. If user asks about errors, use the 'errorPrediction' logic.
            4. Keep answers technical, concise, and helpful.
        """.trimIndent()

        val request = GroqRequest(
            model = "llama-3.1-8b-instant", // Faster model for chat
            messages = listOf(
                Message(role = "system", content = systemPrompt),
                Message(role = "user", content = userMessage)
            ),
            temperature = 0.5
        )

        val response = withContext(Dispatchers.IO) {
            api.generatePlan("Bearer ${BuildConfig.GROQ_API_KEY}", request)
        }

        return if (response.isSuccessful) {
            response.body()?.choices?.firstOrNull()?.message?.content ?: "I'm sorry, I couldn't process that."
        } else {
            "Communication error with AI Assistant."
        }
    }

    suspend fun performDeepProjectAnalysis(blueprint: ProjectBlueprint): DeepAnalysisResult {
        val systemPrompt = """
            You are the PROJECTFORGE AI - Deep Implementation Expert.
            Analyze this software architecture and provide a comprehensive implementation guide.
            
            PROJECT CONTEXT:
            - Idea: ${blueprint.projectOverview}
            - Tech Stack: ${blueprint.recommendedTechStack.frontend}, ${blueprint.recommendedTechStack.backend}, ${blueprint.recommendedTechStack.database}
            - Architecture: ${blueprint.systemArchitecture}
            
            REQUIRED OUTPUT SECTIONS (Standard Markdown):
            1. IMPLEMENTATION OVERVIEW: High-level summary of the build process.
            2. CODING STRATEGY: Key patterns and architecture decisions.
            3. OPTIMIZED DEVELOPMENT GUIDE: Step-by-step roadmap.
            4. FOLDER STRUCTURE BREAKDOWN: Detailed list of folders and their responsibilities.
            5. MAIN DEVELOPMENT MODULES: Core components to build first.
            6. ERROR PREDICTION ENGINE: Checklist of possible errors (Dependency conflicts, API failures, etc.).
            7. BEST CODING PRACTICES: Language/Framework specific tips.
            8. PERFORMANCE & SCALABILITY: Suggestions for growth.
            
            Return the result in a structured JSON format:
            {
                "overview": "",
                "strategy": "",
                "guide": "",
                "folderBreakdown": "",
                "modules": "",
                "errorPrediction": [],
                "bestPractices": "",
                "scalability": ""
            }
        """.trimIndent()

        val request = GroqRequest(
            model = "llama-3.3-70b-versatile",
            messages = listOf(
                Message(role = "system", content = systemPrompt),
                Message(role = "user", content = "Generate Deep Implementation Analysis based on the requirements.")
            ),
            temperature = 0.3,
            response_format = ResponseFormat("json_object")
        )

        val response = withContext(Dispatchers.IO) {
            api.generatePlan("Bearer ${BuildConfig.GROQ_API_KEY}", request)
        }

        return if (response.isSuccessful) {
            val content = response.body()?.choices?.firstOrNull()?.message?.content ?: ""
            parseDeepAnalysis(content)
        } else {
            DeepAnalysisResult(overview = "Analysis failed. Please check connection.")
        }
    }

    private fun parseDeepAnalysis(json: String): DeepAnalysisResult {
        return try {
            val cleanJson = json.trim()
                .removePrefix("```json")
                .removeSuffix("```")
                .trim()
            Gson().fromJson(cleanJson, DeepAnalysisResult::class.java)
        } catch (e: Exception) {
            DeepAnalysisResult(
                overview = "Error parsing AI response.",
                guide = json
            )
        }
    }
}

data class DeepAnalysisResult(
    val overview: String = "",
    val strategy: String = "",
    val guide: String = "",
    val folderBreakdown: String = "",
    val modules: String = "",
    val errorPrediction: List<String> = emptyList(),
    val bestPractices: String = "",
    val scalability: String = ""
)
