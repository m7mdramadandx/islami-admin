package com.islami.presentation.feedback

import com.islami.domain.entities.FeedbackMessage

enum class FeedbackSort(val label: String) {
    NEWEST("Newest"),
    OLDEST("Oldest"),
    APP_VERSION("App version")
}

/** Case-insensitive search across every visible field, then [sort]. Unreadable dates go last. */
fun List<FeedbackMessage>.filterAndSort(query: String, sort: FeedbackSort): List<FeedbackMessage> {
    val term = query.trim()
    val matches = if (term.isEmpty()) this else filter { message ->
        with(message) { listOf(msg, email, phone, deviceName, appVersion, date) }
            .any { it.contains(term, ignoreCase = true) }
    }
    return when (sort) {
        FeedbackSort.NEWEST -> matches.sortedByDescending { it.dayOrNull() ?: Int.MIN_VALUE }
        FeedbackSort.OLDEST -> matches.sortedBy { it.dayOrNull() ?: Int.MAX_VALUE }
        FeedbackSort.APP_VERSION -> matches.sortedWith(
            versionOrder.reversed().thenByDescending { it.dayOrNull() ?: Int.MIN_VALUE }
        )
    }
}

/** The app sends `date` as "d/M/yyyy" text; as yyyymmdd it sorts by day. Null if it isn't a date. */
private fun FeedbackMessage.dayOrNull(): Int? {
    val parts = date.trim().split('/').map { it.toIntOrNull() ?: return null }
    if (parts.size != 3) return null
    val (day, month, year) = parts
    if (day !in 1..31 || month !in 1..12 || year !in 1..9999) return null
    return year * 10_000 + month * 100 + day
}

/** Compares "1.10.2" > "1.9.0" by numeric parts; blank versions sort lowest. */
private val versionOrder = Comparator<FeedbackMessage> { a, b ->
    val aParts = a.appVersion.split('.', '-', '+', ' ').map { it.toIntOrNull() ?: 0 }
    val bParts = b.appVersion.split('.', '-', '+', ' ').map { it.toIntOrNull() ?: 0 }
    for (i in 0 until maxOf(aParts.size, bParts.size)) {
        val diff = aParts.getOrElse(i) { 0 }.compareTo(bParts.getOrElse(i) { 0 })
        if (diff != 0) return@Comparator diff
    }
    0
}
