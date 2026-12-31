package app.olauncher.folders

import android.os.Process
import app.olauncher.data.AppModel
import app.olauncher.data.Constants
import app.olauncher.data.Prefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderReferencesTest {

    private val context = FakeContext()
    private val prefs = Prefs(context)
    private val repository = FolderRepository(context)
    private val user = Process.myUserHandle()
    private val alfa = app("Alfa", "com.a")
    private val beta = app("Beta", "com.b")
    private val apps = listOf(alfa, beta)

    private fun app(label: String, packageName: String) =
        AppModel.App(label, null, packageName, "Main", false, user)

    private fun itemId(app: AppModel.App) = appItemId(app.appPackage, app.user.toString())

    private fun createDrawerFolder(name: String, app: AppModel.App): String {
        repository.createRootFolderAndAddItem(name, itemId(app))
        return repository.rootFolderIds().first { repository.folderName(it) == name }
    }

    /** Carpeta con [alfa] cuya única referencia es la que asigne [assign]. */
    private fun folderOnlyAt(assign: (String) -> Unit): String {
        val folder = createDrawerFolder("F", alfa)
        assign(folder)
        repository.removeFolderFromDrawer(folder)
        return folder
    }

    private fun visibleLabels(controller: FolderDrawerController) =
        controller.visibleItems(apps, emptyList(), Constants.FLAG_LAUNCH_APP).map { it.appLabel }

    private fun searchLabels(controller: FolderDrawerController): List<String> {
        val flag = Constants.FLAG_LAUNCH_APP
        val visible = controller.visibleItems(apps, emptyList(), flag)
        return controller.searchItems(visible, apps, emptyList(), flag).map { it.appLabel }
    }

    // ------------------------------------------------- raíz del App Drawer

    @Test
    fun `las apps de una carpeta quitada del cajon vuelven a la lista aunque siga en inicio`() {
        val folder = folderOnlyAt { prefs.appPackage1 = it }
        val controller = FolderDrawerController(context)

        assertEquals(listOf("Alfa", "Beta"), visibleLabels(controller))
        assertEquals(listOf("Alfa", "Beta"), searchLabels(controller))
        assertTrue(repository.folderExists(folder))
    }

    @Test
    fun `las apps de una subcarpeta de una carpeta quitada del cajon vuelven a la lista`() {
        val parent = createDrawerFolder("P", alfa)
        val child = createDrawerFolder("H", beta)
        repository.addItemToFolder(parent, child)
        prefs.appPackage1 = parent
        repository.removeFolderFromDrawer(parent)
        val controller = FolderDrawerController(context)

        assertEquals(listOf("Alfa", "Beta"), visibleLabels(controller))
        assertEquals(listOf("Alfa", "Beta"), searchLabels(controller))
        assertTrue(repository.folderExists(parent))
        assertTrue(repository.folderExists(child))
    }

    @Test
    fun `una app en una carpeta o subcarpeta del cajon sigue oculta de la raiz`() {
        val parent = repository.createFolder("P")
        val child = createDrawerFolder("H", beta)
        repository.addItemToFolder(parent, child)
        val controller = FolderDrawerController(context)

        assertEquals(listOf("Alfa", "P"), visibleLabels(controller))
    }

    // ------------------------------------------------- referencias desactivadas

    @Test
    fun `reducir los huecos de inicio conserva la carpeta y el hueco`() {
        val folder = folderOnlyAt { prefs.appPackage4 = it }
        prefs.homeAppsNum = 3

        repository.createFolder("Otra")

        assertTrue(repository.folderExists(folder))
        assertEquals(folder, prefs.appPackage4)
        assertEquals("F", prefs.appName4)
    }

    @Test
    fun `renombrar una carpeta actualiza el nombre de un hueco oculto`() {
        val folder = createDrawerFolder("F", alfa)
        prefs.appPackage4 = folder
        prefs.homeAppsNum = 3

        repository.renameFolder(folder, "Nuevo")

        assertEquals("Nuevo", prefs.appName4)
    }

    @Test
    fun `desactivar el gesto izquierdo conserva la carpeta y la asignacion`() {
        val folder = folderOnlyAt { prefs.appPackageSwipeLeft = it }
        prefs.swipeLeftEnabled = false

        repository.createFolder("Otra")

        assertTrue(repository.folderExists(folder))
        assertEquals(folder, prefs.appPackageSwipeLeft)
        assertEquals("F", prefs.appNameSwipeLeft)
    }

    @Test
    fun `desactivar el gesto derecho conserva la carpeta y la asignacion`() {
        val folder = folderOnlyAt { prefs.appPackageSwipeRight = it }
        prefs.swipeRightEnabled = false

        repository.createFolder("Otra")

        assertTrue(repository.folderExists(folder))
        assertEquals(folder, prefs.appPackageSwipeRight)
        assertEquals("F", prefs.appNameSwipeRight)
    }

    @Test
    fun `sustituir el hueco por una app elimina la carpeta si era su ultima referencia`() {
        val folder = folderOnlyAt { prefs.appPackage1 = it }
        prefs.appPackage1 = beta.appPackage
        prefs.appName1 = beta.appLabel

        repository.createFolder("Otra")

        assertFalse(repository.folderExists(folder))
        assertEquals(beta.appPackage, prefs.appPackage1)
    }

    // ------------------------------------------- quitar un elemento de una carpeta

    private val shortcut = AppModel.PinnedShortcut("Atajo", null, "com.s", "id", false, user)

    private fun assertBackInRoot(item: AppModel, folder: String) {
        val flag = Constants.FLAG_LAUNCH_APP
        val label = item.appLabel
        val items = listOf(item)
        val hidden = FolderDrawerController(context).visibleItems(items, emptyList(), flag)
        assertFalse(hidden.any { it.appLabel == label })

        repository.removeItemFromFolder(folder, itemIdOf(item)!!)

        val controller = FolderDrawerController(context)
        val visible = controller.visibleItems(items, emptyList(), flag)
        assertTrue(visible.any { it.appLabel == label })
        val found = controller.searchItems(visible, items, emptyList(), flag)
        assertTrue(found.any { it.appLabel == label })
    }

    private fun assertAssignedDirectly(item: AppModel) {
        val folder = repository.createFolder("Cajon")
        repository.addItemToFolder(folder, itemIdOf(item)!!)
        prefs.appPackage1 = item.appPackage
        prefs.appPackageSwipeLeft = item.appPackage

        assertBackInRoot(item, folder)
    }

    /** [item] está en una carpeta del cajón y en otra cuya única referencia asigna [assign]. */
    private fun assertAlsoInFolderOutsideDrawer(item: AppModel, assign: (String) -> Unit) {
        val id = itemIdOf(item)!!
        val inDrawer = repository.createFolder("Cajon")
        val outside = repository.createFolder("Fuera")
        repository.addItemToFolder(inDrawer, id)
        repository.addItemToFolder(outside, id)
        assign(outside)
        repository.removeFolderFromDrawer(outside)

        assertBackInRoot(item, inDrawer)
        assertEquals(listOf(outside), repository.containingFolders(id))
    }

    @Test
    fun `una app asignada a inicio y a un gesto vuelve a la lista al quitarla de la carpeta`() {
        assertAssignedDirectly(alfa)
    }

    @Test
    fun `un shortcut asignado a inicio y a un gesto vuelve a la lista al quitarlo de la carpeta`() {
        assertAssignedDirectly(shortcut)
    }

    @Test
    fun `una app que sigue en una carpeta de inicio vuelve a la lista`() {
        assertAlsoInFolderOutsideDrawer(alfa) { prefs.appPackage1 = it }
    }

    @Test
    fun `un shortcut que sigue en una carpeta de inicio vuelve a la lista`() {
        assertAlsoInFolderOutsideDrawer(shortcut) { prefs.appPackage1 = it }
    }

    @Test
    fun `una app que sigue en una carpeta de un gesto vuelve a la lista`() {
        assertAlsoInFolderOutsideDrawer(alfa) { prefs.appPackageSwipeRight = it }
    }

    @Test
    fun `un shortcut que sigue en una carpeta de un gesto vuelve a la lista`() {
        assertAlsoInFolderOutsideDrawer(shortcut) { prefs.appPackageSwipeRight = it }
    }
}
