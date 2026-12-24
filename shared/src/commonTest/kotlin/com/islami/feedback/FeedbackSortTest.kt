package com.islami.feedback

import com.islami.domain.entities.FeedbackMessage
import com.islami.presentation.feedback.FeedbackSort
import com.islami.presentation.feedback.filterAndSort
import kotlin.test.Test
import kotlin.test.assertEquals

class FeedbackSortTest {

    private fun message(date: String, version: String = "4.6.0") = FeedbackMessage(
        id = "$version $date",
        appVersion = version,
        deviceName = "",
        email = "",
        phone = "",
        date = date,
        msg = "hi"
    )

    private fun sortedDates(sort: FeedbackSort, vararg dates: String) =
        dates.map { message(it) }.filterAndSort("", sort).map { it.date }

    @Test
    fun newestComparesYearThenMonthThenDay() {
        assertEquals(
            listOf("6/12/2026", "30/9/2025", "9/8/2025", "10/7/2024", "8/7/2024", "5/6/2022"),
            sortedDates(FeedbackSort.NEWEST, "9/8/2025", "8/7/2024", "6/12/2026", "5/6/2022", "10/7/2024", "30/9/2025")
        )
    }

    @Test
    fun oldestIsTheReverse() {
        assertEquals(
            listOf("5/6/2022", "9/8/2025", "6/12/2026"),
            sortedDates(FeedbackSort.OLDEST, "9/8/2025", "6/12/2026", "5/6/2022")
        )
    }

    @Test
    fun unreadableDatesGoLastEitherWay() {
        val dates = arrayOf("", "9/8/2025", "yesterday", "31/13/2025", "5/6/2022")
        val unreadable = listOf("", "yesterday", "31/13/2025")
        assertEquals(listOf("9/8/2025", "5/6/2022") + unreadable, sortedDates(FeedbackSort.NEWEST, *dates))
        assertEquals(listOf("5/6/2022", "9/8/2025") + unreadable, sortedDates(FeedbackSort.OLDEST, *dates))
    }

    @Test
    fun appVersionPutsTheNewestMessageFirstWithinAVersion() {
        val sorted = listOf(
            message("9/8/2025", "4.6.0"),
            message("1/1/2020", "4.10.0"),
            message("6/12/2026", "4.6.0")
        ).filterAndSort("", FeedbackSort.APP_VERSION)
        assertEquals(listOf("4.10.0 1/1/2020", "4.6.0 6/12/2026", "4.6.0 9/8/2025"), sorted.map { it.id })
    }
}
