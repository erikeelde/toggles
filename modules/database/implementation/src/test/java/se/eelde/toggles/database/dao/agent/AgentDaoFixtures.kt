// Detekt 1.23.8 misparses named context parameters and removes the database import.
@file:Suppress("Wrapping", "NoUnusedImports", "SpacingAroundColon")

package se.eelde.toggles.database.dao.agent

import se.eelde.toggles.database.TogglesApplication
import se.eelde.toggles.database.TogglesConfiguration
import se.eelde.toggles.database.TogglesDatabase
import se.eelde.toggles.database.TogglesScope
import kotlin.time.Instant

context(db: TogglesDatabase)
internal fun insertApplication(packageName: String, label: String): Long =
    db.providerApplicationDao().insert(
        TogglesApplication(
            id = 0,
            shortcutId = packageName,
            packageName = packageName,
            applicationLabel = label
        )
    )

context(db: TogglesDatabase)
internal fun insertScope(applicationId: Long, name: String): Long =
    db.providerScopeDao().insert(
        TogglesScope(
            id = 0,
            applicationId = applicationId,
            name = name,
            timeStamp = Instant.fromEpochMilliseconds(0)
        )
    )

context(db: TogglesDatabase)
internal fun insertConfiguration(applicationId: Long, key: String): Long =
    db.providerConfigurationDao().insert(
        TogglesConfiguration(
            id = 0,
            applicationId = applicationId,
            key = key,
            type = "boolean",
            lastUse = Instant.fromEpochMilliseconds(0)
        )
    )
