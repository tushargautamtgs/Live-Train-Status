package com.trainstatus.app.controller

import com.trainstatus.app.dto.TrainStatusUiResponse
import com.trainstatus.app.service.TrainStatusService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class TrainStatusController(
    private val trainStatusService: TrainStatusService
) {

    /**
     * Example: GET /api/train-status?trainNumber=12191&date=20260707
     * date must be in yyyyMMdd format.
     */
    @GetMapping("/api/train-status")
    fun getTrainStatus(
        @RequestParam trainNumber: String,
        @RequestParam date: String
    ): TrainStatusUiResponse {
        return trainStatusService.getTrainStatus(trainNumber, date)
    }
}
