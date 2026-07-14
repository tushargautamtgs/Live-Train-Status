package com.trainstatus.app

import com.trainstatus.app.config.TrainApiProperties
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean

private val log = LoggerFactory.getLogger(TrainStatusApplication::class.java)

@SpringBootApplication
class TrainStatusApplication {

    // Temporary diagnostic: confirms whether RAPIDAPI_KEY was actually
    // picked up, without ever printing the real key. Safe to delete once
    // things are working.
    @Bean
    fun logApiKeyStatus(properties: TrainApiProperties): CommandLineRunner {
        return CommandLineRunner {
            val key = properties.key
            if (key.isBlank() || key == "\${RAPIDAPI_KEY}") {
                log.warn("RAPIDAPI_KEY was NOT picked up — it is blank or unresolved. Set it in your run configuration's environment variables.")
            } else {
                log.info("RAPIDAPI_KEY was picked up (length: ${key.length}, starts with: ${key.take(4)}***)")
            }
        }
    }
}

fun main(args: Array<String>) {
    runApplication<TrainStatusApplication>(*args)
}
