package com.trainstatus.app.dto

data class TrainStatusUiResponse(
    val trainNumber: String,
    val date: String,
    val currentStationCode: String?,
    val currentStationName: String?,
    val statusMessage: String,
    val delayMinutes: Int,
    val terminated: Boolean,
    val nextStation: StationInfo?,
    val route: List<StationInfo>
)
