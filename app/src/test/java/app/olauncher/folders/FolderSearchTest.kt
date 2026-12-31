package app.olauncher.folders

import android.content.Context
import android.os.Process
import android.os.UserHandle
import app.olauncher.data.AppModel
import app.olauncher.data.Constants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Corpus de búsqueda: debe contener todo lo que upstream encuentra, más el contenido de carpetas. */
class FolderSearchTest {

    private val context = FakeContext()
    private val repository = FolderRepository(context)
    private val user = Process.myUserHandle()
    private val alfa = app("Alfa", "com.a")
    private val duoOne = app("Duo 1", "com.duo", activity = "One")
    private val duoTwo = app("Duo 2", "com.duo", activity = "Two")
    private val private = app("Privada", "com.p", user = UserHandle(10))

    private fun app(label: String, packageName: String, activity: String = "Main", user: UserHandle = this.user) =
        AppModel.App(label, null, packageName, activity, false, user)

    private fun folderWith(app: AppModel): String =
        repository.createFolder("F").also { repository.addItemToFolder(it, itemIdOf(app)!!) }

    private fun search(
        apps: List<AppModel>,
        privateApps: List<AppModel> = emptyList(),
        openFolder: String? = null,
    ): List<String> {
        val flag = Constants.FLAG_LAUNCH_APP
        val controller = FolderDrawerController(context)
        openFolder?.let { controller.open(it) }
        val visible = controller.visibleItems(apps, privateApps, flag)
        return controller.searchItems(visible, apps, privateApps, flag).map { it.appLabel }
    }

    @Test
    fun `la raiz encuentra las apps del espacio privado`() {
        assertEquals(listOf("Alfa", "Privada"), search(listOf(alfa), listOf(private)))
    }

    @Test
    fun `una app privada que esta en una carpeta sale una sola vez`() {
        folderWith(private)

        assertEquals(listOf("Alfa", "F", "Privada"), search(listOf(alfa), listOf(private)))
    }

    @Test
    fun `dentro de una carpeta no salen las apps privadas ajenas a ella`() {
        val folder = folderWith(alfa)

        assertEquals(listOf("Alfa"), search(listOf(alfa), listOf(private), openFolder = folder))
    }

    @Test
    fun `la raiz encuentra todas las entradas de un paquete`() {
        assertEquals(listOf("Duo 1", "Duo 2"), search(listOf(duoOne, duoTwo)))
    }

    @Test
    fun `tambien encuentra todas las entradas si el paquete esta en una carpeta`() {
        folderWith(duoOne)

        assertEquals(listOf("Duo 1", "Duo 2", "F"), search(listOf(duoOne, duoTwo)))
    }

    @Test
    fun `lo visible en la raiz y en una carpeta no se repite`() {
        context.getSharedPreferences("app.olauncher", Context.MODE_PRIVATE)
            .edit().putBoolean("FOLDERS_ALLOW_DUPLICATE_ITEMS", true).apply()
        folderWith(duoOne)

        assertEquals(listOf("Duo 1", "Duo 2", "F"), search(listOf(duoOne, duoTwo)))
    }

    @Test
    fun `los resultados de carpetas se ordenan con los demas y el espacio privado va al final`() {
        val zeta = app("Zeta", "com.z")
        val aaa = app("Aaa privada", "com.aaa", user = UserHandle(10))
        folderWith(alfa)

        assertEquals(listOf("Alfa", "F", "Zeta", "Aaa privada"), search(listOf(alfa, zeta), listOf(aaa)))
    }

    @Test
    fun `al abrir una carpeta se ven todas las entradas de un paquete`() {
        val folder = folderWith(duoOne)
        val controller = FolderDrawerController(context).apply { open(folder) }

        val visible = controller.visibleItems(listOf(duoOne, duoTwo), emptyList(), Constants.FLAG_LAUNCH_APP)

        assertEquals(listOf("Duo 1", "Duo 2"), visible.map { it.appLabel })
    }

    // ------------------------------------------- quitar desde un resultado de búsqueda

    private val alfaId = itemIdOf(alfa)!!

    /** Subcarpeta de [parent] que contiene a [alfa]. */
    private fun subfolderWithAlfa(parent: String, name: String): String =
        repository.createFolder(name).also {
            repository.addItemToFolder(parent, it)
            repository.addItemToFolder(it, alfaId)
        }

    private fun removeInside(folder: String, item: AppModel) =
        FolderDrawerController(context).apply { open(folder) }.removeFromCurrentFolder(item)

    @Test
    fun `quitar un resultado de subcarpetas lo quita de ellas y no de otras carpetas`() {
        val open = repository.createFolder("Abierta")
        subfolderWithAlfa(open, "H1")
        subfolderWithAlfa(open, "H2")
        val other = folderWith(alfa)
        assertEquals(listOf("Alfa", "H1", "H2"), search(listOf(alfa), openFolder = open))

        assertTrue(removeInside(open, alfa))

        assertEquals(listOf(other), repository.containingFolders(alfaId))
    }

    @Test
    fun `si esta en la carpeta abierta solo se quita de ella`() {
        val open = folderWith(alfa)
        val child = subfolderWithAlfa(open, "H")

        assertTrue(removeInside(open, alfa))

        assertEquals(listOf(child), repository.containingFolders(alfaId))
    }

    @Test
    fun `quitar una carpeta anidada funciona desde la raiz y desde una carpeta superior`() {
        val open = repository.createFolder("Abierta")
        val middle = subfolderWithAlfa(open, "Media")
        val first = subfolderWithAlfa(middle, "N1")
        val second = subfolderWithAlfa(middle, "N2")

        assertTrue(FolderDrawerController(context).removeFolderFromDrawer(app("N1", first)))
        assertTrue(removeInside(open, app("N2", second)))

        assertFalse(repository.folderExists(first))
        assertFalse(repository.folderExists(second))
        assertTrue(repository.folderExists(middle))
    }
}
