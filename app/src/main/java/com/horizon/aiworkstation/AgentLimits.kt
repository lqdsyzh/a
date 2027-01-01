package com.horizon.aiworkstation

/** Centralized hard limits for one user-initiated Agent execution. */
internal object AgentLimits {
    const val MAX_TOOL_ROUNDS = 12
    const val MAX_TOOL_CALLS_PER_ROUND = 4
    const val MAX_TOOL_CALLS_PER_TURN = 12

    fun requiresAnotherTurn(round: Int, assistantReturnedToolCalls: Boolean): Boolean =
        assistantReturnedToolCalls && round >= MAX_TOOL_ROUNDS

    fun canExecuteTool(callIndexInResponse: Int, completedCallsThisTurn: Int): Boolean =
        callIndexInResponse in 0 until MAX_TOOL_CALLS_PER_ROUND &&
            completedCallsThisTurn < MAX_TOOL_CALLS_PER_TURN
}
