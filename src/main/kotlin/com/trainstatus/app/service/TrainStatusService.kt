package com.trainstatus.app.service

import com.trainstatus.app.config.TrainApiProperties
import com.trainstatus.app.dto.StationInfo
import com.trainstatus.app.dto.TrainStatusResponse
import com.trainstatus.app.dto.TrainStatusUiResponse
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import org.springframework.web.util.UriComponentsBuilder
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class TrainStatusService(
    private val restTemplate: RestTemplate,
    private val properties: TrainApiProperties
) {

    /**
     * Fetches live status for a train on a given date (yyyyMMdd) and
     * converts the raw external API response into a clean UI-friendly shape.
     */
    fun getTrainStatus(trainNumber: String, date: String): TrainStatusUiResponse {
        val url = UriComponentsBuilder
            .fromHttpUrl(properties.baseUrl)
            .queryParam("departure_date", date)
            .queryParam("isH5", true)
            .queryParam("client", "web")
            .queryParam("deviceIdentifier", "Mozilla Firefox-138.0.0.0")
            .queryParam("train_number", trainNumber)
            .build()
            .toUri()

        val headers = HttpHeaders().apply {
            set("x-rapidapi-key", properties.key)
            set("x-rapidapi-host", properties.host)
            set("Content-Type", "application/json")
            set("x-rapid-api", "rapid-api-database")
        }

        val response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            HttpEntity<Void>(headers),
            TrainStatusResponse::class.java
        ).body ?: throw IllegalStateException("No response from train status API")

        return mapToUiResponse(trainNumber, date, response)
    }

    private fun mapToUiResponse(
        trainNumber: String,
        date: String,
        response: TrainStatusResponse
    ): TrainStatusUiResponse {
        val body = response.body
            ?: throw IllegalStateException("Train status API returned no data")

        val stations = body.stations
        val currentIndex = stations.indexOfFirst { it.stationCode == body.currentStation }

        val nextStation = if (currentIndex in stations.indices && currentIndex + 1 < stations.size) {
            stations[currentIndex + 1]
        } else null

        val currentStationInfo = stations.getOrNull(currentIndex)
        val delayMinutes = currentStationInfo?.let { calculateDelayMinutes(it) } ?: 0

        val cleanMessage = (body.trainStatusMessage ?: "")
            .replace(Regex("<[^>]*>"), "")

        return TrainStatusUiResponse(
            trainNumber = trainNumber,
            date = date,
            currentStationCode = body.currentStation,
            currentStationName = currentStationInfo?.stationName,
            statusMessage = cleanMessage,
            delayMinutes = delayMinutes,
            terminated = body.terminated,
            nextStation = nextStation,
            route = stations
        )
    }

    /**
     * Compares scheduled arrival time vs actual arrival time (same day) to estimate delay.
     * Falls back to 0 if data is missing or unparsable.
     */
    private fun calculateDelayMinutes(station: StationInfo): Int {
        val scheduled = station.arrivalTime
        val actualDate = station.actualArrivalDate
        val actualTime = station.actualArrivalTime

        if (scheduled.isNullOrBlank() || actualDate.isNullOrBlank() || actualTime.isNullOrBlank()) {
            return 0
        }

        return try {
            val dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd HH:mm")
            val actual = LocalDateTime.parse("$actualDate $actualTime", dateFormatter)
            val scheduledDateTime = LocalDateTime.parse("$actualDate $scheduled", dateFormatter)

            val minutes = java.time.Duration.between(scheduledDateTime, actual).toMinutes()
            if (minutes < 0) 0 else minutes.toInt()
        } catch (ex: Exception) {
            0
        }
    }
}
