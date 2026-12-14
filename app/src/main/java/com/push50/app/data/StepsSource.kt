package com.push50.app.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period

/** Reads step counts from Health Connect (fed by Google Fit, Fitbit, Samsung Health, or the phone itself). */
class StepsSource(private val context: Context) {

    enum class Status { CHECKING, UNAVAILABLE, NEEDS_INSTALL, NO_PERMISSION, READY }

    val permissions = setOf(HealthPermission.getReadPermission(StepsRecord::class))

    var status by mutableStateOf(Status.CHECKING)
        private set
    var today by mutableLongStateOf(0L)
        private set
    var week by mutableStateOf<List<Pair<LocalDate, Long>>>(emptyList())
        private set

    private val client by lazy { HealthConnectClient.getOrCreate(context) }

    suspend fun refresh() {
        when (HealthConnectClient.getSdkStatus(context)) {
            HealthConnectClient.SDK_UNAVAILABLE -> { status = Status.UNAVAILABLE; return }
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> { status = Status.NEEDS_INSTALL; return }
        }
        runCatching {
            val granted = client.permissionController.getGrantedPermissions()
            if (!granted.containsAll(permissions)) {
                status = Status.NO_PERMISSION
                return
            }
            val now = LocalDateTime.now()
            val startToday = LocalDate.now().atStartOfDay()

            val t = client.aggregate(
                AggregateRequest(setOf(StepsRecord.COUNT_TOTAL), TimeRangeFilter.between(startToday, now))
            )
            today = t[StepsRecord.COUNT_TOTAL] ?: 0L

            val groups = client.aggregateGroupByPeriod(
                AggregateGroupByPeriodRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(startToday.minusDays(6), now),
                    timeRangeSlicer = Period.ofDays(1),
                )
            )
            val byDay = groups.associate { it.startTime.toLocalDate() to (it.result[StepsRecord.COUNT_TOTAL] ?: 0L) }
            week = (6 downTo 0).map { back ->
                val day = LocalDate.now().minusDays(back.toLong())
                day to (byDay[day] ?: 0L)
            }
            status = Status.READY
        }.onFailure {
            status = Status.NO_PERMISSION
        }
    }

    /** Play Store page for Health Connect (only needed on Android 13 and older). */
    fun installIntent(): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding"))
            .setPackage("com.android.vending")
            .putExtra("overlay", true)
            .putExtra("callerId", context.packageName)
}
