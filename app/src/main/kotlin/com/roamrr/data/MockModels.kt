package com.roamrr.data

import androidx.annotation.DrawableRes
import com.roamrr.R

enum class TripStatus {
    ACTIVE,
    UPCOMING,
    PAST
}

data class MockMember(
    val id: String,
    val name: String,
    val colorIndex: Int,
    val isPlaceholder: Boolean = false
)

data class MockTrip(
    val id: String,
    val title: String,
    val subtitle: String,
    val status: TripStatus,
    @param:DrawableRes val coverResId: Int,
    val currencyCode: String = "PHP",
    val remainingBalanceMinor: Long = 0L,
    val dayProgressLabel: String? = null,
    val temperatureLabel: String? = null,
    val nextStopLabel: String? = null,
    val nextStopEtaLabel: String? = null,
    val members: List<MockMember> = emptyList()
)

data class CreateTripDraft(
    val title: String,
    val currencyCode: String,
    val dateLabel: String?,
    val isGroup: Boolean,
    @param:DrawableRes val coverResId: Int
)

data class CreatedTripInvite(
    val trip: MockTrip,
    val inviteCode: String
)

object MockData {
    val me = MockMember(id = "m-1", name = "Ana Reyes", colorIndex = 0)

    private val migs = MockMember(id = "m-2", name = "Migs Santos", colorIndex = 1)
    private val bea = MockMember(id = "m-3", name = "Bea Cruz", colorIndex = 2)
    private val jo = MockMember(id = "m-4", name = "Jo Lim", colorIndex = 3)
    private val carlo = MockMember(id = "m-5", name = "Carlo Tan", colorIndex = 4, isPlaceholder = true)

    val trips: List<MockTrip> = listOf(
        MockTrip(
            id = "t-kyoto",
            title = "Kyoto Trip",
            subtitle = "6 of 8 stops · 4.2 km today",
            status = TripStatus.ACTIVE,
            coverResId = R.drawable.fushimi_inari,
            currencyCode = "JPY",
            dayProgressLabel = "Day 2 of 5",
            temperatureLabel = "18°C",
            nextStopLabel = "Next: Fushimi Inari Shrine · 17:45",
            nextStopEtaLabel = "12 min",
            members = listOf(me, migs, bea, jo)
        ),
        MockTrip(
            id = "t-tokyo",
            title = "Tokyo Weekender",
            subtitle = "May 14–17 · 12 stops saved",
            status = TripStatus.UPCOMING,
            coverResId = R.drawable.tokyo_weekend,
            currencyCode = "JPY",
            members = listOf(me, migs, carlo)
        ),
        MockTrip(
            id = "t-naoshima",
            title = "Naoshima Art Island",
            subtitle = "Jun 2–4 · 7 stops saved",
            status = TripStatus.UPCOMING,
            coverResId = R.drawable.naoshima_coast,
            currencyCode = "JPY",
            members = listOf(me, bea)
        ),
        MockTrip(
            id = "t-taipei",
            title = "Taipei Food Run",
            subtitle = "Jul 11–14 · 9 stops saved",
            status = TripStatus.UPCOMING,
            coverResId = R.drawable.taipei_food,
            currencyCode = "TWD",
            members = listOf(me, migs, bea, jo)
        ),
        MockTrip(
            id = "t-el-nido",
            title = "El Nido Getaway",
            subtitle = "Aug 8–12 · 5 stops saved",
            status = TripStatus.UPCOMING,
            coverResId = R.drawable.el_nido_lagoon,
            currencyCode = "PHP",
            members = listOf(me, migs, bea, jo)
        ),
        MockTrip(
            id = "t-baguio",
            title = "Baguio weekend",
            subtitle = "Oct 2026",
            status = TripStatus.PAST,
            coverResId = R.drawable.baguio_pine,
            currencyCode = "PHP",
            remainingBalanceMinor = 0L,
            members = listOf(me, bea, jo)
        ),
        MockTrip(
            id = "t-seoul",
            title = "Seoul in spring",
            subtitle = "Apr 2026",
            status = TripStatus.PAST,
            coverResId = R.drawable.seoul_spring,
            currencyCode = "PHP",
            remainingBalanceMinor = 32_000L,
            members = listOf(me, migs, bea)
        )
    )
}
