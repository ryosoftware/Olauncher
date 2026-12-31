package app.olauncher.folders

import android.os.Process
import app.olauncher.data.AppModel
import app.olauncher.data.Constants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Pertenencia a carpetas a través del repositorio, con `allowDuplicateItems` por defecto. */
class FolderMembershipTest {

    private val context = FakeContext()
    private val repository = FolderRepository(context)
    private val user = Process.myUserHandle()
    private val alfa = AppModel.App("Alfa", null, "com.a", "Main", false, user)
    private val alfaId = appItemId(alfa.appPackage, user.toString())
    private val shortcutId = "shortcut:3:a.b5:x,y|z4:u{0}"

    private fun rootLabels() = FolderDrawerController(context)
        .visibleItems(listOf(alfa), emptyList(), Constants.FLAG_LAUNCH_APP)
        .map { it.appLabel }

    private fun assertInBothFolders(itemId: String) {
        val first = repository.createFolder("F1")
        val second = repository.createFolder("F2")
        repository.addItemToFolder(first, itemId)

        assertEquals(FolderStore.AddResult.ADDED, repository.addItemToFolder(second, itemId))
        assertEquals(listOf(first, second), repository.containingFolders(itemId))
    }

    @Test
    fun `anadir una app a una segunda carpeta la conserva en ambas`() {
        assertInBothFolders(alfaId)
    }

    @Test
    fun `anadir un shortcut a una segunda carpeta lo conserva en ambas`() {
        assertInBothFolders(shortcutId)
    }

    @Test
    fun `crear una carpeta desde el selector no retira la app de las demas`() {
        repository.createRootFolderAndAddItem("F1", alfaId)

        assertEquals(FolderStore.AddResult.ADDED, repository.createRootFolderAndAddItem("F2", alfaId))
        assertEquals(2, repository.containingFolders(alfaId).size)
    }

    @Test
    fun `la app sigue oculta de la raiz hasta que se quita de su ultima carpeta`() {
        val first = repository.createFolder("F1")
        val second = repository.createFolder("F2")
        repository.addItemToFolder(first, alfaId)
        repository.addItemToFolder(second, alfaId)
        assertEquals(listOf(first, second), repository.containingFolders(alfaId))

        repository.removeItemFromFolder(first, alfaId)

        assertEquals(listOf(second), repository.containingFolders(alfaId))
        assertEquals(listOf("F1", "F2"), rootLabels())

        repository.removeItemFromFolder(second, alfaId)

        assertEquals(listOf("Alfa", "F1", "F2"), rootLabels())
    }

    @Test
    fun `una carpeta anadida a otra se mueve y no se duplica`() {
        val first = repository.createFolder("P1")
        val second = repository.createFolder("P2")
        val child = repository.createFolder("H")
        repository.addItemToFolder(first, child)

        assertEquals(FolderStore.AddResult.ADDED, repository.addItemToFolder(second, child))
        assertEquals(listOf(second), repository.containingFolders(child))
        assertFalse(child in repository.rootFolderIds())
    }
}
