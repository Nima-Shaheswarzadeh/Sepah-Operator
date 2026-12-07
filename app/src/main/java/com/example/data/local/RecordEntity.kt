package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.util.toPersianDigits
import java.util.UUID

@Entity(
    tableName = "records",
    indices = [Index(value = ["syncUuid"], unique = true)]
)
data class RecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val syncUuid: String = UUID.randomUUID().toString(),
    val operatorName: String = "اپراتور من",

    // Five optional identity fields
    val firstName: String? = null,
    val lastName: String? = null,
    val birthDateJalali: String? = null,
    val nationalCode: String? = null,
    val mobileNumber: String? = null,

    // Optional car plate box (e.g. 12 الف 345 | ایران 11)
    val carPlatePart1: String? = null,
    val carPlateLetter: String? = null,
    val carPlatePart2: String? = null,
    val carPlateCityCode: String? = null,

    // Optional motorcycle plate box (e.g. 123 / 45678)
    val motoPlateTop: String? = null,
    val motoPlateBottom: String? = null,

    // Optional geolocation at incident/recording time
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationAccuracy: Float? = null,
    val locationLabel: String? = null,
    val incidentTimestamp: Long? = null,

    // Extended description/notes & media/AI categorization
    val notes: String? = null,
    val autoCategory: String = "عمومی",
    val tags: String? = null,
    val coverImageUri: String? = null,

    // Sync & lifecycle timestamps
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
) {
    fun fullName(): String = listOfNotNull(
        firstName?.trim()?.takeIf { it.isNotEmpty() },
        lastName?.trim()?.takeIf { it.isNotEmpty() }
    ).joinToString(" ")

    fun hasCarPlate(): Boolean = listOf(
        carPlatePart1, carPlateLetter, carPlatePart2, carPlateCityCode
    ).any { !it.isNullOrBlank() }

    fun hasMotoPlate(): Boolean = listOf(
        motoPlateTop, motoPlateBottom
    ).any { !it.isNullOrBlank() }

    fun formattedCarPlate(): String {
        if (!hasCarPlate()) return ""
        val p1 = carPlatePart1?.trim().orEmpty().ifBlank { "--" }
        val letter = carPlateLetter?.trim().orEmpty().ifBlank { "-" }
        val p2 = carPlatePart2?.trim().orEmpty().ifBlank { "---" }
        val city = carPlateCityCode?.trim().orEmpty().ifBlank { "--" }
        return toPersianDigits("$p1 $letter $p2 | ایران $city")
    }

    fun formattedMotoPlate(): String {
        if (!hasMotoPlate()) return ""
        val top = motoPlateTop?.trim().orEmpty().ifBlank { "---" }
        val bottom = motoPlateBottom?.trim().orEmpty().ifBlank { "-----" }
        return toPersianDigits("$top / $bottom")
    }

    fun hasLocation(): Boolean = latitude != null && longitude != null

    fun displayTitle(): String {
        val name = fullName()
        if (name.isNotBlank()) return name
        val car = formattedCarPlate()
        if (car.isNotBlank()) return "پلاک خودرو $car"
        val moto = formattedMotoPlate()
        if (moto.isNotBlank()) return "پلاک موتور $moto"
        if (!mobileNumber.isNullOrBlank()) return toPersianDigits(mobileNumber)
        if (!nationalCode.isNullOrBlank()) return "کد ملی ${toPersianDigits(nationalCode)}"
        if (!locationLabel.isNullOrBlank()) return locationLabel
        if (!notes.isNullOrBlank()) return notes.trim().take(42)
        return "پرونده بدون عنوان"
    }

    fun hasAnyFieldFilled(): Boolean = listOf(
        firstName, lastName, birthDateJalali, nationalCode, mobileNumber,
        carPlatePart1, carPlateLetter, carPlatePart2, carPlateCityCode,
        motoPlateTop, motoPlateBottom, locationLabel, notes, tags, coverImageUri
    ).any { !it.isNullOrBlank() } || hasLocation()

    fun searchableBlob(): String = listOfNotNull(
        firstName, lastName, birthDateJalali, nationalCode, mobileNumber,
        formattedCarPlate(), formattedMotoPlate(),
        carPlatePart1, carPlateLetter, carPlatePart2, carPlateCityCode,
        motoPlateTop, motoPlateBottom,
        locationLabel, notes, autoCategory, tags, operatorName
    ).joinToString(" ")
}
