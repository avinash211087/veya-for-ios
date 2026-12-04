package com.veya.app.data.db

import androidx.room.TypeConverter
import com.veya.app.data.db.entity.AccountType
import com.veya.app.data.db.entity.BillCadence
import com.veya.app.data.db.entity.CategoryKind
import com.veya.app.data.db.entity.ImportBatchStatus
import com.veya.app.data.db.entity.SplitPerson
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.db.entity.TxSource
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

class Converters {
    @TypeConverter
    fun bigDecimalToString(value: BigDecimal?): String? = value?.toPlainString()

    @TypeConverter
    fun stringToBigDecimal(value: String?): BigDecimal? = value?.let { BigDecimal(it) }

    @TypeConverter
    fun localDateToString(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun stringToLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun localTimeToString(value: LocalTime?): String? = value?.toString()

    @TypeConverter
    fun stringToLocalTime(value: String?): LocalTime? = value?.let(LocalTime::parse)

    @TypeConverter
    fun instantToLong(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun longToInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun accountTypeToString(value: AccountType?): String? = value?.name

    @TypeConverter
    fun stringToAccountType(value: String?): AccountType? = value?.let(AccountType::valueOf)

    @TypeConverter
    fun categoryKindToString(value: CategoryKind?): String? = value?.name

    @TypeConverter
    fun stringToCategoryKind(value: String?): CategoryKind? = value?.let(CategoryKind::valueOf)

    @TypeConverter
    fun directionToString(value: TxDirection?): String? = value?.name

    @TypeConverter
    fun stringToDirection(value: String?): TxDirection? = value?.let(TxDirection::valueOf)

    @TypeConverter
    fun sourceToString(value: TxSource?): String? = value?.name

    @TypeConverter
    fun stringToSource(value: String?): TxSource? = value?.let(TxSource::valueOf)

    @TypeConverter
    fun importStatusToString(value: ImportBatchStatus?): String? = value?.name

    @TypeConverter
    fun stringToImportStatus(value: String?): ImportBatchStatus? =
        value?.let(ImportBatchStatus::valueOf)

    @TypeConverter
    fun billCadenceToString(value: BillCadence?): String? = value?.name

    @TypeConverter
    fun stringToBillCadence(value: String?): BillCadence? = value?.let(BillCadence::valueOf)

    @TypeConverter
    fun splitPeopleToString(people: List<SplitPerson>?): String? {
        if (people == null) return null
        val array = JSONArray()
        people.forEach { person ->
            array.put(
                JSONObject()
                    .put("name", person.name)
                    .put("share", person.share.toPlainString())
                    .put("settled", person.settled),
            )
        }
        return array.toString()
    }

    @TypeConverter
    fun stringToSplitPeople(raw: String?): List<SplitPerson>? {
        if (raw == null) return null
        val array = JSONArray(raw)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    SplitPerson(
                        name = obj.getString("name"),
                        share = BigDecimal(obj.getString("share")),
                        settled = obj.getBoolean("settled"),
                    ),
                )
            }
        }
    }
}
