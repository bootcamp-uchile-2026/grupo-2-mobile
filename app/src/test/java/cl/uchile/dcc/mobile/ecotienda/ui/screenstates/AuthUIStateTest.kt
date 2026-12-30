package cl.uchile.dcc.mobile.ecotienda.ui.screenstates

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthUIStateTest {
    @Test
    fun locallyRegisteredAccountWithoutBackendCustomerIdIsNotRestricted() {
        val state = AuthUIState(
            isLoggedIn = true,
            userRole = null,
            customerId = null,
        )

        assertFalse(state.isRestrictedRole)
    }

    @Test
    fun administratorAccountIsRestricted() {
        val state = AuthUIState(
            isLoggedIn = true,
            userRole = "ADMIN",
        )

        assertTrue(state.isRestrictedRole)
    }
}
