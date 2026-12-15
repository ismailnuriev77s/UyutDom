package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseSeed
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("УютДом", appName)
    }

    @Test
    fun `room database inserts and toggles favorite apartment`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = db.apartmentDao()
            val seed = DatabaseSeed.initialApartments().take(2)
            dao.insertAll(seed)

            val all = dao.observeAll().first()
            assertEquals(2, all.size)

            val target = all.first { !it.isFavorite }
            dao.updateFavorite(target.id, true)

            val favs = dao.observeFavorites().first()
            assertTrue(favs.any { it.id == target.id })
        } finally {
            db.close()
        }
    }
}
