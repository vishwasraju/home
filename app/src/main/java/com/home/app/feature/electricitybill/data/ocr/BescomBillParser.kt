package com.home.app.feature.electricitybill.data.ocr

import javax.inject.Inject
import javax.inject.Singleton

data class BillParseResult(
    val houseName: String? = null,
    val rrNumber: String? = null,
    val accId: String? = null,
    val entitlementUnits: Double? = null,
    val presentReading: Double? = null,
    val previousReading: Double? = null,
    val consumptionUnits: Double? = null,
    val netPayable: Double? = null,
    val dueDate: String? = null,
    val parseErrors: List<String> = emptyList()
)

@Singleton
class BescomBillParser @Inject constructor() {
    // OCR disabled for instant UI load and manual bill entry
}
