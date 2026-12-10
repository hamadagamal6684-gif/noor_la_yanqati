package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        BookmarkEntity::class,
        TasbihPresetEntity::class,
        DeceasedPersonEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NoorDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun tasbihDao(): TasbihDao
    abstract fun deceasedPersonDao(): DeceasedPersonDao

    companion object {
        @Volatile
        private var INSTANCE: NoorDatabase? = null

        fun getInstance(context: Context): NoorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NoorDatabase::class.java,
                    "noor_la_yanqati.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { seedDefaults(it) }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun ensureSeeded(db: NoorDatabase) {
            if (db.tasbihDao().getPresetCount() == 0) {
                seedDefaults(db)
            }
        }

        private suspend fun seedDefaults(db: NoorDatabase) {
            db.tasbihDao().insertAll(
                listOf(
                    TasbihPresetEntity(phrase = "سُبْحَانَ اللَّهِ", targetCount = 33, isDefault = true),
                    TasbihPresetEntity(phrase = "الْحَمْدُ لِلَّهِ", targetCount = 33, isDefault = true),
                    TasbihPresetEntity(phrase = "اللَّهُ أَكْبَرُ", targetCount = 33, isDefault = true),
                    TasbihPresetEntity(phrase = "لَا إِلَٰهَ إِلَّا اللَّهُ", targetCount = 100, isDefault = true),
                    TasbihPresetEntity(phrase = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ", targetCount = 100, isDefault = true),
                    TasbihPresetEntity(phrase = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ", targetCount = 100, isDefault = true),
                    TasbihPresetEntity(phrase = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", targetCount = 33, isDefault = true)
                )
            )
        }
    }
}
