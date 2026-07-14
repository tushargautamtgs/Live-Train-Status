package com.trainstatus.app.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "train-api")
class TrainApiProperties {
    lateinit var baseUrl: String
    lateinit var host: String
    lateinit var key: String
}
