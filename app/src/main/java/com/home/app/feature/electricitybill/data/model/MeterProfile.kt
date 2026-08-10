package com.home.app.feature.electricitybill.data.model

/**
 * Represents a fixed electricity meter in the apartment.
 * These profiles are hardcoded — the user can change names/numbers directly in this file.
 */
data class MeterProfile(
    val id: String,
    val houseName: String,
    val houseNumber: String,
    val floor: String,
    val type: String,
    val rrNumber: String,
    val accId: String
) {
    companion object {
        val ALL_METERS = listOf(
            MeterProfile(
                id = "GF-01",
                houseName = "Vivekananda",
                houseNumber = "GF-01",
                floor = "Ground Floor",
                type = "Full House",
                rrNumber = "YEH67243",
                accId = "6317921504"
            ),
            MeterProfile(
                id = "1F-01",
                houseName = "Ganga",
                houseNumber = "1F-01",
                floor = "1st Floor",
                type = "Single Room",
                rrNumber = "YEH86802",
                accId = "2180844525"
            ),
            MeterProfile(
                id = "1F-02",
                houseName = "Sarasvati",
                houseNumber = "1F-02",
                floor = "1st Floor",
                type = "2 Room",
                rrNumber = "YEH86805",
                accId = "7474592679"
            ),
            MeterProfile(
                id = "2F-01",
                houseName = "Godavari",
                houseNumber = "2F-01",
                floor = "2nd Floor",
                type = "Single Room",
                rrNumber = "YEH86806",
                accId = "7710123308"
            ),
            MeterProfile(
                id = "2F-02",
                houseName = "Bharamaputra",
                houseNumber = "2F-02",
                floor = "2nd Floor",
                type = "2 Room",
                rrNumber = "YEH86801",
                accId = "3153279596"
            ),
            MeterProfile(
                id = "3F-01",
                houseName = "Kaveri",
                houseNumber = "3F-01",
                floor = "3rd Floor",
                type = "Single Room",
                rrNumber = "YEH86804",
                accId = "3144009399"
            ),
            MeterProfile(
                id = "CM-01",
                houseName = "Motor",
                houseNumber = "CM-01",
                floor = "Common",
                type = "Motor",
                rrNumber = "YEH86803",
                accId = "2967180194"
            ),
            MeterProfile(
                id = "CM-02",
                houseName = "Motor(extra)",
                houseNumber = "CM-01",
                floor = "Common(extra)",
                type = "Motor()extra",
                rrNumber = "YEH86807",
                accId = "8891226446"
            )
        )

        fun getById(id: String): MeterProfile? = ALL_METERS.find { it.id == id }
    }
}
