package com.tveasy.app

import com.tveasy.app.ui.player.ServerFailoverController
import org.junit.Assert.assertEquals
import org.junit.Test

class ServerFailoverControllerTest {

    @Test
    fun triesEveryServerOnceThenReportsAllFailed() {
        val ctrl = ServerFailoverController(serverCount = 3, initialIndex = 1, autoFailoverEnabled = true)
        assertEquals(1, ctrl.currentIndex)

        val first = ctrl.onFailure(isImmediateError = true)
        assertEquals(ServerFailoverController.FailoverAction.SwitchTo(2), first)

        val second = ctrl.onFailure(isImmediateError = false)
        assertEquals(ServerFailoverController.FailoverAction.SwitchTo(0), second)

        val third = ctrl.onFailure(isImmediateError = true)
        assertEquals(ServerFailoverController.FailoverAction.AllServersFailed, third)
    }

    @Test
    fun manualSelectionAndMarkWorkingResetTriedSet() {
        val ctrl = ServerFailoverController(serverCount = 3, initialIndex = 0, autoFailoverEnabled = true)
        assertEquals(ServerFailoverController.FailoverAction.SwitchTo(1), ctrl.onFailure())
        ctrl.markWorking()

        // After server 1 works, failing later should still retry server 2 and 0
        assertEquals(ServerFailoverController.FailoverAction.SwitchTo(2), ctrl.onFailure())
        assertEquals(ServerFailoverController.FailoverAction.SwitchTo(0), ctrl.onFailure())
        assertEquals(ServerFailoverController.FailoverAction.AllServersFailed, ctrl.onFailure())

        ctrl.selectManually(2)
        assertEquals(2, ctrl.currentIndex)
        assertEquals(0, ctrl.nextServerManual())
        assertEquals(2, ctrl.prevServerManual())
    }

    @Test
    fun respectsDisabledAutoFailover() {
        val ctrl = ServerFailoverController(serverCount = 3, initialIndex = 0, autoFailoverEnabled = false)
        assertEquals(ServerFailoverController.FailoverAction.StayOnCurrent, ctrl.onFailure(isImmediateError = false))
        assertEquals(ServerFailoverController.FailoverAction.AllServersFailed, ctrl.onFailure(isImmediateError = true))
    }
}
