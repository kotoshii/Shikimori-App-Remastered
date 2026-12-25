package com.gnoemes.shikimori.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Between a folder's address in Android's picker and its path ([pickedFolderPath], [pickerFolderId]). */
class AppFolderTest {

    private val memory = "/storage/emulated/0"

    private fun path(id: String, provider: String? = "com.android.externalstorage.documents") =
            pickedFolderPath(provider, id, memory, "$memory/Documents", "$memory/Download")

    @Test
    fun `a folder in the phone's memory`() {
        assertEquals("$memory/Download/Аниме", path("primary:Download/Аниме"))
        assertEquals(memory, path("primary:"))
        assertEquals("$memory/Documents/Аниме", path("home:Аниме"))
        assertEquals("$memory/Documents", path("home:"))
    }

    @Test
    fun `a folder on an SD card`() {
        assertEquals("/storage/1A2B-3C4D/Аниме/Новое", path("1A2B-3C4D:Аниме/Новое"))
        assertEquals("/storage/1A2B-3C4D", path("1A2B-3C4D:"))
    }

    @Test
    fun `a folder from the picker's own downloads`() {
        val downloads = "com.android.providers.downloads.documents"
        assertEquals("$memory/Download", path("downloads", downloads))
        assertEquals("$memory/Download/Аниме", path("raw:$memory/Download/Аниме", downloads))
        //Android 10 and newer can answer with a number, which says no path
        assertNull(path("msd:42", downloads))
    }

    @Test
    fun `a folder of another app has no path`() {
        assertNull(path("primary:Download", "com.example.cloud.documents"))
        assertNull(path("primary:Download", null))
    }

    @Test
    fun `the picker finds the same folder again`() {
        listOf("primary:Download/Shikigami", "primary:", "1A2B-3C4D:Аниме/Новое", "1A2B-3C4D:").forEach { id ->
            assertEquals(id, pickerFolderId(path(id)!!, memory))
        }
    }

    @Test
    fun `a path outside the phone's storage is not known to the picker`() {
        assertNull(pickerFolderId("/data/data/app/files", memory))
        assertNull(pickerFolderId("", memory))
    }
}
