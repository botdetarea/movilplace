package com.movilplace.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseConfig {
    fun init(environment: io.ktor.server.application.ApplicationEnvironment) {
        val url = environment.config.propertyOrNull("database.url")?.getString() ?: "jdbc:mysql://localhost:3306/movilplace?useSSL=false&serverTimezone=UTC"
        val user = environment.config.propertyOrNull("database.user")?.getString() ?: "root"
        val password = environment.config.propertyOrNull("database.password")?.getString() ?: ""
        val driver = environment.config.propertyOrNull("database.driver")?.getString() ?: "com.mysql.cj.jdbc.Driver"

        val config = HikariConfig().apply {
            jdbcUrl = url
            username = user
            this.password = password
            driverClassName = driver
            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        val dataSource = HikariDataSource(config)
        Database.connect(dataSource)
    }

    fun checkConnection(): Boolean {
        return try {
            transaction {
                val result = exec("SELECT 1") { rs ->
                    rs.next()
                }
                result ?: false
            }
        } catch (e: Exception) {
            false
        }
    }
}
