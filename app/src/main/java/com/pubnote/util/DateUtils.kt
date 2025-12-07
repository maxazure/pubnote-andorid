package com.pubnote.util

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object DateUtils {
    private val isoFormatter = DateTimeFormatter.ISO_DATE_TIME

    fun parseIsoDate(dateString: String): LocalDateTime? {
        return try {
            val instant = Instant.parse(dateString)
            LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
        } catch (e: Exception) {
            try {
                LocalDateTime.parse(dateString, isoFormatter)
            } catch (e: Exception) {
                null
            }
        }
    }

    fun formatRelativeTime(dateString: String): String {
        val dateTime = parseIsoDate(dateString) ?: return dateString
        val now = LocalDateTime.now()

        val minutes = ChronoUnit.MINUTES.between(dateTime, now)
        val hours = ChronoUnit.HOURS.between(dateTime, now)
        val days = ChronoUnit.DAYS.between(dateTime, now)

        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            days < 30 -> "${days / 7}w ago"
            days < 365 -> "${days / 30}mo ago"
            else -> "${days / 365}y ago"
        }
    }

    fun formatDate(dateString: String): String {
        val dateTime = parseIsoDate(dateString) ?: return dateString
        val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy")
        return dateTime.format(formatter)
    }

    fun formatDateTime(dateString: String): String {
        val dateTime = parseIsoDate(dateString) ?: return dateString
        val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm")
        return dateTime.format(formatter)
    }
}
