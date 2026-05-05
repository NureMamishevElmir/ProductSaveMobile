package com.productsave.mobile.notifications

import com.productsave.mobile.data.model.Measurement
import com.productsave.mobile.data.model.Product
import com.productsave.mobile.data.model.Sensor

enum class AlertSeverity { WARNING, CRITICAL }

data class AlertSummary(
    val key: String,
    val title: String,
    val detail: String,
    val severity: AlertSeverity
)

object AlertEvaluator {

    private const val TEMPERATURE_TOLERANCE = 4.0
    private const val HUMIDITY_TOLERANCE = 10.0
    private const val CRITICAL_TEMPERATURE_GAP = 8.0

    fun evaluate(
        measurements: List<Measurement>,
        sensors: List<Sensor>,
        products: List<Product>
    ): List<AlertSummary> {
        if (measurements.isEmpty()) return emptyList()

        val avgT = products.takeIf { it.isNotEmpty() }?.map { it.temperature }?.average()
        val avgH = products.takeIf { it.isNotEmpty() }?.map { it.humidity }?.average()

        val latestPerSensor = measurements
            .groupBy { it.sensorId }
            .mapValues { entry -> entry.value.maxByOrNull { it.timestamp }!! }

        val alerts = mutableListOf<AlertSummary>()

        latestPerSensor.values.forEach { m ->
            val sensorLabel = sensors.firstOrNull { it.id == m.sensorId }?.let { "Сенсор ${it.id.take(8)}…" }
                ?: "Сенсор ${m.sensorId.take(8)}…"

            m.temperature?.let { t ->
                if (avgT != null) {
                    val gap = kotlin.math.abs(t - avgT)
                    if (gap > TEMPERATURE_TOLERANCE) {
                        val severity = if (gap > CRITICAL_TEMPERATURE_GAP) AlertSeverity.CRITICAL else AlertSeverity.WARNING
                        alerts += AlertSummary(
                            key = "temp-${m.sensorId}",
                            title = "Температура поза нормою",
                            detail = "$sensorLabel: %.1f °C (норма ≈ %.1f °C)".format(t, avgT),
                            severity = severity
                        )
                    }
                }
            }

            m.humidity?.let { h ->
                if (avgH != null) {
                    val gap = kotlin.math.abs(h - avgH)
                    if (gap > HUMIDITY_TOLERANCE) {
                        alerts += AlertSummary(
                            key = "hum-${m.sensorId}",
                            title = "Вологість поза нормою",
                            detail = "$sensorLabel: %.1f %% (норма ≈ %.1f %%)".format(h, avgH),
                            severity = AlertSeverity.WARNING
                        )
                    }
                }
            }

            if (m.light == false) {
                alerts += AlertSummary(
                    key = "light-${m.sensorId}",
                    title = "Сенсор у автономному режимі",
                    detail = "$sensorLabel — освітлення вимкнено, дані тимчасово в черзі",
                    severity = AlertSeverity.WARNING
                )
            }
        }

        return alerts
    }
}
