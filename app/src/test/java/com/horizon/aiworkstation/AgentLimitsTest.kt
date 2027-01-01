package com.horizon.aiworkstation

import org.junit.Assert.*
import org.junit.Test

class AgentLimitsTest {
    @Test fun retriesFromLastSuccessfulModelBeforeEarlierCandidates() {
        assertEquals(listOf(2, 3, 0, 1), AgentLimits.candidateOrder(4, 2))
        assertEquals(listOf(0, 1, 2), AgentLimits.candidateOrder(3, 0))
        assertEquals(emptyList<Int>(), AgentLimits.candidateOrder(0, 0))
    }

    @Test fun permitsCallsWithinPerResponseAndPerTurnBudgets() {
        assertTrue(AgentLimits.canExecuteTool(0, 0))
        assertTrue(AgentLimits.canExecuteTool(3, 11))
    }

    @Test fun rejectsCallsBeyondEitherBudget() {
        assertFalse(AgentLimits.canExecuteTool(4, 0))
        assertFalse(AgentLimits.canExecuteTool(0, 12))
        assertFalse(AgentLimits.canExecuteTool(4, 12))
    }

    @Test fun reportsRoundLimitOnlyWhenModelStillRequestsTools() {
        assertFalse(AgentLimits.requiresAnotherTurn(12, false))
        assertTrue(AgentLimits.requiresAnotherTurn(12, true))
        assertFalse(AgentLimits.requiresAnotherTurn(11, true))
    }
}
