package com.aditya.monepurse.features.aicoach

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class AiCoachViewModel : ViewModel() {

    private val initialMessages = listOf(
        CoachMessage.UserBubble(
            id = "msg_1",
            text = "At my current spending pace, will my salary last until payday?"
        ),
        CoachMessage.ProjectionCard(
            id = "msg_2",
            title = "Salary Pace &\nRollover Projection",
            statusBadge = "On Track",
            availableLeft = "₹31,600",
            salarySubtitle = "of ₹50,000 salary",
            estPaydayRollover = "₹14,200",
            rolloverSubtitle = "Into Lifetime Savings",
            summaryNote = "You're averaging ₹840/day with 18 days left until your 1st of the month salary reset."
        ),
        CoachMessage.UserBubble(
            id = "msg_3",
            text = "Update my monthly salary to ₹60,000."
        ),
        CoachMessage.ReadOnlyGuardrailCard(
            id = "msg_4",
            title = "Read-Only Assistant",
            message = "To protect your monthly rollover calculations, I can't edit your salary or payday directly. You can update it safely in Settings.",
            actionLabel = "Open Salary & Profile Settings →"
        )
    )

    private val _uiState = MutableStateFlow(
        AiCoachUiState(messages = initialMessages)
    )
    val uiState: StateFlow<AiCoachUiState> = _uiState.asStateFlow()

    fun onInputTextChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun onSendMessage() {
        val query = _uiState.value.inputText.trim()
        if (query.isEmpty()) return

        val userBubble = CoachMessage.UserBubble(
            id = UUID.randomUUID().toString(),
            text = query
        )

        val lower = query.lowercase()
        val aiResponse: CoachMessage = when {
            lower.contains("update") || lower.contains("change") || lower.contains("edit") || lower.contains("set") -> {
                CoachMessage.ReadOnlyGuardrailCard(
                    id = UUID.randomUUID().toString(),
                    title = "Read-Only Assistant",
                    message = "To protect your monthly rollover calculations, I can't edit your salary, payday, or profile settings directly. You can update them safely in Settings.",
                    actionLabel = "Open Salary & Profile Settings →"
                )
            }
            lower.contains("pace") || lower.contains("salary") || lower.contains("rollover") || lower.contains("payday") -> {
                CoachMessage.ProjectionCard(
                    id = UUID.randomUUID().toString(),
                    title = "Salary Pace &\nRollover Projection",
                    statusBadge = "On Track",
                    availableLeft = "₹31,600",
                    salarySubtitle = "of ₹50,000 salary",
                    estPaydayRollover = "₹14,200",
                    rolloverSubtitle = "Into Lifetime Savings",
                    summaryNote = "Keeping daily spend under ₹950 keeps your projected ₹14,200 payday rollover intact."
                )
            }
            else -> {
                CoachMessage.AssistantInsightCard(
                    id = UUID.randomUUID().toString(),
                    title = "Spending & Savings Insight",
                    message = "Your current pace of ₹840/day leaves you comfortably ahead for the month. Consider moving part of your projected ₹14,200 rollover into your SIP Wealth goal."
                )
            }
        }

        _uiState.update { current ->
            current.copy(
                messages = current.messages + userBubble + aiResponse,
                inputText = ""
            )
        }
    }
}
