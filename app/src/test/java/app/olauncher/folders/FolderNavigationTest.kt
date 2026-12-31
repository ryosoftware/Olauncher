package app.olauncher.folders

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Navegación al volver del selector: `P/E/H`, con `E` abierta desde Inicio o desde el cajón. */
class FolderNavigationTest {

    private val context = FakeContext()
    private val repository = FolderRepository(context)
    private val parent = repository.createFolder("P")
    private val opened = childOf(parent, "E")
    private val child = childOf(opened, "H")
    private val controller = FolderDrawerController(context)

    private fun childOf(folder: String, name: String): String =
        repository.createFolder(name).also { repository.addItemToFolder(folder, it) }

    @Test
    fun `abierta desde inicio, atras cierra el cajon tambien tras volver del selector`() {
        controller.open(opened, external = true)

        controller.openPathTo(opened)

        assertEquals("E", controller.currentFolderName())
        assertFalse(controller.goUp())
    }

    @Test
    fun `desde una subcarpeta vuelve primero a la carpeta abierta desde inicio`() {
        controller.open(opened, external = true)

        controller.openPathTo(child)

        assertTrue(controller.goUp())
        assertEquals("E", controller.currentFolderName())
        assertFalse(controller.goUp())
    }

    @Test
    fun `abierta desde el cajon, atras recorre la ruta completa hasta la raiz`() {
        controller.openPathTo(child)

        assertTrue(controller.goUp())
        assertTrue(controller.goUp())
        assertEquals("P", controller.currentFolderName())
        assertTrue(controller.goUp())
        assertFalse(controller.isInsideFolder)
    }
}
