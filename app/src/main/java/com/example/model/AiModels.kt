package com.example.model

enum class ChatSender {
    USER,
    ASSISTANT;

    companion object {
        fun fromName(name: String?): ChatSender =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ASSISTANT
    }
}

enum class AiKnowledgeCategory(
    val label: String,
    val shortHint: String
) {
    WORKOUTS("Workouts", "Strength, cardio, mobility & routines"),
    NUTRITION("Nutrition & Diet", "Protein, carbs, balanced meals & whole foods"),
    CALORIES("Calories & Energy", "Approximate kcal, BMR & activity energy"),
    FITNESS("Fitness", "Endurance, recovery, rest & warm-ups"),
    SPORTS("Sports", "Rules, positioning, drills & fundamentals"),
    MARTIAL_ARTS("Martial Arts", "Styles, technique, etiquette & safety")
}

data class ChatConversation(
    val id: Long = 0L,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val messageCount: Int = 0,
    val previewText: String = ""
)

data class ChatMessage(
    val id: Long = 0L,
    val conversationId: Long,
    val sender: ChatSender,
    val text: String,
    val timestampMillis: Long,
    val isError: Boolean = false
)

sealed interface AiGenerationState {
    data object Idle : AiGenerationState
    data object Loading : AiGenerationState
    data class Streaming(val partialText: String) : AiGenerationState
    data class Error(val message: String, val failedPrompt: String) : AiGenerationState
}

data class AiPreferences(
    val voiceInputEnabled: Boolean = true,
    val personalizedContextEnabled: Boolean = true
)

data class SuggestedQuestion(
    val id: String,
    val title: String,
    val prompt: String,
    val category: AiKnowledgeCategory
)

object AiPromptValidator {
    fun normalizeOrNull(rawInput: String): String? {
        val trimmed = rawInput.trim()
        return trimmed.takeIf { it.isNotEmpty() }
    }

    fun buildConversationTitle(firstPrompt: String): String {
        val cleaned = firstPrompt.trim().replace(Regex("\\s+"), " ")
        return if (cleaned.length <= 44) cleaned else cleaned.take(41).trimEnd() + "..."
    }
}

object FitStreakAiPrompts {
    val suggestedQuestions: List<SuggestedQuestion> = listOf(
        SuggestedQuestion(
            id = "beginner_workout",
            title = "Beginner workout guide",
            prompt = "Give me a beginner-friendly weekly workout guide with dynamic warm-up, balanced exercises, and rest days.",
            category = AiKnowledgeCategory.WORKOUTS
        ),
        SuggestedQuestion(
            id = "protein_carbs",
            title = "Explain protein and carbohydrates",
            prompt = "Explain how protein and carbohydrates support fitness and recovery, with everyday whole-food examples.",
            category = AiKnowledgeCategory.NUTRITION
        ),
        SuggestedQuestion(
            id = "common_foods",
            title = "Nutrition in common foods",
            prompt = "Break down the protein, carbs, healthy fats, and approximate calories in common foods like eggs, oats, rice, chicken, lentils, and bananas.",
            category = AiKnowledgeCategory.CALORIES
        ),
        SuggestedQuestion(
            id = "walking_cycling",
            title = "Walking and cycling benefits",
            prompt = "Compare the cardiovascular fitness, joint impact, and estimated calorie burn benefits of brisk walking and cycling.",
            category = AiKnowledgeCategory.FITNESS
        ),
        SuggestedQuestion(
            id = "sports_rules",
            title = "Sports rules and techniques",
            prompt = "Explain core rules, foundational techniques, and safe beginner drills for popular sports like basketball, badminton, and running.",
            category = AiKnowledgeCategory.SPORTS
        ),
        SuggestedQuestion(
            id = "martial_arts_compare",
            title = "Martial arts comparison",
            prompt = "Compare boxing, taekwondo, judo, and Brazilian jiu-jitsu by movement focus, training style, protective gear, and supervised class etiquette.",
            category = AiKnowledgeCategory.MARTIAL_ARTS
        ),
        SuggestedQuestion(
            id = "recovery_rest",
            title = "Recovery and rest",
            prompt = "Explain why sleep, hydration, rest days, and light mobility matter for consistency and preventing overtraining.",
            category = AiKnowledgeCategory.FITNESS
        ),
        SuggestedQuestion(
            id = "warmup_stretching",
            title = "Warm-up and stretching basics",
            prompt = "Give me a 5-minute dynamic warm-up before workouts and gentle cool-down stretches afterward.",
            category = AiKnowledgeCategory.WORKOUTS
        )
    )
}
