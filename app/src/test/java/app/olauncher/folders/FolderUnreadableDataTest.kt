package app.olauncher.folders

import android.content.Context
import app.olauncher.data.Prefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Datos de carpetas dañados o de otra versión: leer no borra nada y guardar conserva una copia. */
class FolderUnreadableDataTest {

    private val context = FakeContext()
    private val prefs = Prefs(context)
    private val settings = context.getSharedPreferences("app.olauncher", Context.MODE_PRIVATE)
    private val repository = FolderRepository(context)

    private var data: String?
        get() = settings.getString("FOLDERS_DATA", null)
        set(value) = settings.edit().putString("FOLDERS_DATA", value).apply()

    private val copy get() = settings.getString("FOLDERS_DATA_UNREADABLE", null)

    /** Carpeta asignada a un hueco y a ambos gestos. */
    private fun assignedFolder(): String {
        val folder = repository.createFolder("F")
        prefs.appPackage1 = folder
        prefs.appPackageSwipeLeft = folder
        prefs.appPackageSwipeRight = folder
        repository.load()
        return folder
    }

    private fun assertStillAssigned(folder: String) {
        assertEquals(listOf(folder, "F"), listOf(prefs.appPackage1, prefs.appName1))
        assertEquals(listOf(folder, "F"), listOf(prefs.appPackageSwipeLeft, prefs.appNameSwipeLeft))
        assertEquals(listOf(folder, "F"), listOf(prefs.appPackageSwipeRight, prefs.appNameSwipeRight))
    }

    @Test
    fun `leer datos de otra version no vacia huecos ni gestos`() {
        val folder = assignedFolder()
        val original = data
        data = original!!.replace("folders-v1", "folders-v2")

        assertFalse(repository.folderExists(folder))
        assertStillAssigned(folder)

        data = original
        assertEquals("F", repository.folderName(folder))
    }

    @Test
    fun `guardar sobre datos de otra version conserva una copia y las asignaciones`() {
        val folder = assignedFolder()
        val unreadable = data!!.replace("folders-v1", "folders-v2")
        data = unreadable

        val other = repository.createFolder("Otra")
        repository.renameFolder(other, "Otra 2")

        assertEquals(unreadable, copy)
        assertEquals("Otra 2", repository.folderName(other))
        assertStillAssigned(folder)
    }

    @Test
    fun `guardar con una sola linea danada tambien conserva una copia`() {
        val kept = repository.createFolder("F")
        val damaged = data + "F\tincompleta\n"
        data = damaged

        repository.createFolder("Otra")

        assertEquals(damaged, copy)
        assertEquals("F", repository.folderName(kept))
    }

    @Test
    fun `con datos legibles no se guarda copia`() {
        val folder = repository.createFolder("Ñu, 100% \t|")
        repository.addItemToFolder(folder, "shortcut:3:a.b5:x,y|z4:u{0}")
        repository.createFolder("Otra")

        assertEquals(null, copy)
    }
}
