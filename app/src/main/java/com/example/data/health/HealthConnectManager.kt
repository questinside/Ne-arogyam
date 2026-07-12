package com.example.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant

class HealthConnectManager(context: Context) {
    private val healthConnectClient by lazy {
        try {
            HealthConnectClient.getOrCreate(context)
        } catch (e: Exception) {
            null
        }
    }

    fun isSdkAvailable(): Boolean {
        return healthConnectClient != null
    }

    suspend fun hasPermissions(permissions: Set<String>): Boolean {
        val client = healthConnectClient ?: return false
        val granted = client.permissionController.getGrantedPermissions()
        return granted.containsAll(permissions)
    }

    suspend fun getSteps(startTime: Instant, endTime: Instant): Long {
        val client = healthConnectClient ?: return 0L
        val response = client.readRecords<StepsRecord>(
            ReadRecordsRequest(
                recordType = StepsRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )
        )
        return response.records.sumOf { it.count }
    }

    suspend fun getAverageHeartRate(startTime: Instant, endTime: Instant): Int {
        val client = healthConnectClient ?: return 0
        val response = client.readRecords<HeartRateRecord>(
            ReadRecordsRequest(
                recordType = HeartRateRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )
        )
        val allSamples = response.records.flatMap { it.samples }
        if (allSamples.isEmpty()) return 0
        return (allSamples.sumOf { it.beatsPerMinute } / allSamples.size).toInt()
    }

    suspend fun getSleepDurationHours(startTime: Instant, endTime: Instant): Double {
        val client = healthConnectClient ?: return 0.0
        val response = client.readRecords<SleepSessionRecord>(
            ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )
        )
        if (response.records.isEmpty()) return 0.0
        val totalMinutes = response.records.sumOf { record ->
            val duration = java.time.Duration.between(record.startTime, record.endTime)
            duration.toMinutes()
        }
        return totalMinutes / 60.0
    }

    suspend fun getDistanceMeters(startTime: Instant, endTime: Instant): Double {
        val client = healthConnectClient ?: return 0.0
        val response = client.readRecords<DistanceRecord>(
            ReadRecordsRequest(
                recordType = DistanceRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )
        )
        return response.records.sumOf { it.distance.inMeters }
    }
}
