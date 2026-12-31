package app.olauncher.folders

import android.content.Context
import android.os.Process
import android.os.UserHandle
import app.olauncher.data.AppModel
import app.olauncher.data.Constants
import org.junit.Assert.assertEquals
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

        assertEquals(listOf("F", "Duo 1", "Duo 2"), search(listOf(duoOne, duoTwo)))
    }

    @Test
    fun `lo visible en la raiz y en una carpeta no se repite`() {
        context.getSharedPreferences("app.olauncher", Context.MODE_PRIVATE)
            .edit().putBoolean("FOLDERS_ALLOW_DUPLICATE_ITEMS", true).apply()
        folderWith(duoOne)

        assertEquals(listOf("Duo 1", "Duo 2", "F"), search(listOf(duoOne, duoTwo)))
    }
}
