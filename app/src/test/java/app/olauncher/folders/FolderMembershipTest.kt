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

    private fun assertMoves(itemId: String) {
        val source = repository.createFolder("F1")
        val target = repository.createFolder("F2")
        repository.addItemToFolder(source, itemId)

        assertEquals(FolderStore.AddResult.ADDED, repository.addItemToFolder(target, itemId, source))
        assertEquals(listOf(target), repository.containingFolders(itemId))
    }

    @Test
    fun `mover una app la quita de la carpeta de origen`() {
        assertMoves(alfaId)
    }

    @Test
    fun `mover un shortcut lo quita de la carpeta de origen`() {
        assertMoves(shortcutId)
    }

    @Test
    fun `mover no afecta a una tercera carpeta`() {
        val source = repository.createFolder("F1")
        val target = repository.createFolder("F2")
        val other = repository.createFolder("F3")
        repository.addItemToFolder(source, alfaId)
        repository.addItemToFolder(other, alfaId)

        repository.addItemToFolder(target, alfaId, source)

        assertEquals(listOf(target, other), repository.containingFolders(alfaId))
    }

    @Test
    fun `mover a una carpeta que ya lo contenia lo quita del origen`() {
        val source = repository.createFolder("F1")
        val target = repository.createFolder("F2")
        repository.addItemToFolder(source, alfaId)
        repository.addItemToFolder(target, alfaId)

        assertEquals(
            FolderStore.AddResult.ALREADY_PRESENT,
            repository.addItemToFolder(target, alfaId, source),
        )
        assertEquals(listOf(target), repository.containingFolders(alfaId))
    }

    @Test
    fun `no se quita nada si el destino es el origen o no existe`() {
        val source = repository.createFolder("F1")
        repository.addItemToFolder(source, alfaId)

        repository.addItemToFolder(source, alfaId, source)
        assertEquals(listOf(source), repository.containingFolders(alfaId))

        assertEquals(
            FolderStore.AddResult.FOLDER_NOT_FOUND,
            repository.addItemToFolder("folder:no-existe", alfaId, source),
        )
        assertEquals(listOf(source), repository.containingFolders(alfaId))
    }

    @Test
    fun `crear una carpeta desde el selector puede mover la app`() {
        val source = repository.createFolder("F1")
        repository.addItemToFolder(source, alfaId)

        repository.createRootFolderAndAddItem("F2", alfaId, source)

        assertEquals(listOf("F2"), repository.containingFolders(alfaId).map { repository.folderName(it) })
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
