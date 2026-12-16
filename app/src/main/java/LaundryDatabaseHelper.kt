import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Laundry(
    val id: Int,
    val customer: String,
    val weight: Int,
    val startTime: Long,
    val finishTime: Long?,
    val fee: Int?
)

class LaundryDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "laundry.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE laundry (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                customer TEXT NOT NULL,
                weight INTEGER NOT NULL,
                start_time INTEGER NOT NULL,
                finish_time INTEGER,
                fee INTEGER
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
    }

    fun addLaundry(
        customer: String,
        weight: Int,
        startTime: Long
    ) {
        val values = ContentValues().apply {
            put("customer", customer)
            put("weight", weight)
            put("start_time", startTime)
        }

        writableDatabase.insert("laundry", null, values)
    }

    fun getActiveLaundry(): List<Laundry> {
        val laundryList = mutableListOf<Laundry>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM laundry WHERE finish_time IS NULL ORDER BY id DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                laundryList.add(
                    Laundry(
                        id = it.getInt(it.getColumnIndexOrThrow("id")),
                        customer = it.getString(it.getColumnIndexOrThrow("customer")),
                        weight = it.getInt(it.getColumnIndexOrThrow("weight")),
                        startTime = it.getLong(it.getColumnIndexOrThrow("start_time")),
                        finishTime = null,
                        fee = null
                    )
                )
            }
        }

        return laundryList
    }

    fun getHistory(): List<Laundry> {
        val laundryList = mutableListOf<Laundry>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM laundry WHERE finish_time IS NOT NULL ORDER BY id DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                val finishIndex = it.getColumnIndexOrThrow("finish_time")
                val feeIndex = it.getColumnIndexOrThrow("fee")

                laundryList.add(
                    Laundry(
                        id = it.getInt(it.getColumnIndexOrThrow("id")),
                        customer = it.getString(it.getColumnIndexOrThrow("customer")),
                        weight = it.getInt(it.getColumnIndexOrThrow("weight")),
                        startTime = it.getLong(it.getColumnIndexOrThrow("start_time")),
                        finishTime = if (it.isNull(finishIndex)) null else it.getLong(finishIndex),
                        fee = if (it.isNull(feeIndex)) null else it.getInt(feeIndex)
                    )
                )
            }
        }

        return laundryList
    }

    fun finishLaundry(
        id: Int,
        finishTime: Long,
        fee: Int
    ) {
        val values = ContentValues().apply {
            put("finish_time", finishTime)
            put("fee", fee)
        }

        writableDatabase.update(
            "laundry",
            values,
            "id = ? AND finish_time IS NULL",
            arrayOf(id.toString())
        )
    }
}
