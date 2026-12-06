package com.aditya.monepurse.features.aicoach

sealed interface CoachMessage {
    val id: String

    data class UserBubble(
        override val id: String,
        val text: String
    ) : CoachMessage

    data class ProjectionCard(
        override val id: String,
        val title: String,
        val statusBadge: String,
        val availableLeft: String,
        val salarySubtitle: String,
        val estPaydayRollover: String,
        val rolloverSubtitle: String,
        val summaryNote: String
    ) : CoachMessage

    data class ReadOnlyGuardrailCard(
        override val id: String,
        val title: String,
        val message: String,
        val actionLabel: String
    ) : CoachMessage

    data class AssistantInsightCard(
        override val id: String,
        val title: String,
        val message: String
    ) : CoachMessage
}

data class AiCoachUiState(
    val messages: List<CoachMessage> = emptyList(),
    val inputText: String = ""
)
