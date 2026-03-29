package dev.earbook.app

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "earbook")
data class JobProperties(
    val persistenceMode: String = "json",
    val jobsDirectory: String = "jobs",
    val databasePath: String = "application.db"
)
