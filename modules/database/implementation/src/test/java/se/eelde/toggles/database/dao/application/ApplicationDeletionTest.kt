package se.eelde.toggles.database.dao.application

import android.os.Build
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import se.eelde.toggles.database.TogglesApplication
import se.eelde.toggles.database.TogglesConfiguration
import se.eelde.toggles.database.TogglesDatabase
import se.eelde.toggles.database.TogglesScope
import kotlin.time.Clock

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.P])
class ApplicationDeletionTest {

    @Test
    fun `configuration and scope flows return null after deleting the application`() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            TogglesDatabase::class.java
        ).allowMainThreadQueries().build()
        try {
            val application = TogglesApplication(0, "example", "com.example", "Example")
            application.id = database.providerApplicationDao().insert(application)
            val scopeDao = database.togglesScopeDao()
            val defaultId = scopeDao.insert(TogglesScope.defaultScope(application.id, Clock.System))
            val selectedId = scopeDao.insert(TogglesScope.developmentScope(application.id, Clock.System))
            val configurationDao = database.togglesConfigurationDao()
            val configurationId = configurationDao.insert(
                TogglesConfiguration(0, application.id, "feature", "boolean", Clock.System.now())
            )
            val configuration = configurationDao.getConfiguration(configurationId)
            val selectedScope = scopeDao.getSelectedScopeFlow(application.id)
            val defaultScope = scopeDao.getDefaultScopeFlow(application.id)
            assertEquals("feature", configuration.first()?.key)
            assertEquals(selectedId, selectedScope.first()?.id)
            assertEquals(defaultId, defaultScope.first()?.id)

            database.togglesApplicationDao().delete(application)

            assertNull(selectedScope.first())
            assertNull(defaultScope.first())
            assertNull(configuration.first())
        } finally {
            database.close()
        }
    }
}
