package com.roamrr.data

enum class TripStatus {
    PLANNING,
    ACTIVE,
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
    val dateLabel: String?,
    val currencyCode: String,
    val myBalanceMinor: Long,
    val status: TripStatus,
    val members: List<MockMember>,
    val isSolo: Boolean = false
)

object MockData {
    val me = MockMember(id = "m-1", name = "Ana Reyes", colorIndex = 0)

    private val migs = MockMember(id = "m-2", name = "Migs Santos", colorIndex = 1)
    private val bea = MockMember(id = "m-3", name = "Bea Cruz", colorIndex = 2)
    private val jo = MockMember(id = "m-4", name = "Jo Lim", colorIndex = 3)
    private val carlo = MockMember(id = "m-5", name = "Carlo Tan", colorIndex = 4, isPlaceholder = true)

    val trips: List<MockTrip> = listOf(
        MockTrip(
            id = "t-siargao",
            title = "Siargao",
            dateLabel = "Nov 4 – 8",
            currencyCode = "PHP",
            myBalanceMinor = 56_000L,
            status = TripStatus.ACTIVE,
            members = listOf(me, migs, bea, jo)
        ),
        MockTrip(
            id = "t-tokyo",
            title = "Tokyo & Kyoto",
            dateLabel = null,
            currencyCode = "JPY",
            myBalanceMinor = -12_500L,
            status = TripStatus.PLANNING,
            members = listOf(me, migs, carlo)
        ),
        MockTrip(
            id = "t-palawan",
            title = "El Nido",
            dateLabel = "Aug 14 – 17",
            currencyCode = "PHP",
            myBalanceMinor = 0L,
            status = TripStatus.PAST,
            members = listOf(me, bea, jo)
        )
    )
}
