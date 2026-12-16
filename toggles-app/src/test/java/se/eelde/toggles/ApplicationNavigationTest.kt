package se.eelde.toggles

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test
import se.eelde.toggles.routes.Applications
import se.eelde.toggles.routes.BooleanConfiguration
import se.eelde.toggles.routes.Configurations
import se.eelde.toggles.routes.Help
import se.eelde.toggles.routes.Scope

class ApplicationNavigationTest {
    @Test
    fun `deleting an application removes only its screens including open editors`() {
        val deleted = Configurations(1)
        val other = Configurations(2)
        val stack = mutableListOf<NavKey>(
            Applications,
            deleted,
            BooleanConfiguration(10, 11),
            other,
            Scope(2),
            deleted,
            Help
        )

        stack.removeApplicationScreens(deleted)

        assertEquals(listOf(Applications, other, Scope(2), Help), stack)
    }
}
