package com.trainstatus.app.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class TrainStatusResponse(
    val error: String?,
    val status: StatusInfo?,
    val body: TrainStatusBody?,
    val code: Int
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class StatusInfo(
    val result: String?,
    val message: MessageInfo?
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class MessageInfo(
    val title: String?,
    val message: String?
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class TrainStatusBody(
    @JsonProperty("time_of_availability") val timeOfAvailability: String?,
    @JsonProperty("current_station") val currentStation: String?,
    val terminated: Boolean = false,
    @JsonProperty("server_timestamp") val serverTimestamp: String?,
    @JsonProperty("train_status_message") val trainStatusMessage: String?,
    val stations: List<StationInfo> = emptyList()
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class StationInfo(
    val arrivalTime: String?,
    val departureTime: String?,
    val dayCount: String?,
    val distance: String?,
    val haltTime: Int = 0,
    val routeNumber: String?,
    val stationCode: String?,
    val stationName: String?,
    val stnSerialNumber: String?,
    @JsonProperty("actual_arrival_date") val actualArrivalDate: String?,
    @JsonProperty("actual_arrival_time") val actualArrivalTime: String?,
    @JsonProperty("actual_departure_date") val actualDepartureDate: String?,
    @JsonProperty("actual_departure_time") val actualDepartureTime: String?,
    @JsonProperty("expected_platform") val expectedPlatform: Int?
)
