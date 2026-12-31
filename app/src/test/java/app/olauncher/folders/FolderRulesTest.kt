package app.olauncher.folders

import android.os.Process
import app.olauncher.data.AppModel
import app.olauncher.data.Constants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Dónde se puede elegir una carpeta y nombres únicos al moverla dentro de otra. */
class FolderRulesTest {

    private val context = FakeContext()
    private val repository = FolderRepository(context)
    private val alfa = AppModel.App("Alfa", null, "com.a", "Main", false, Process.myUserHandle())

    private fun labels(flag: Int) =
        FolderDrawerController(context).visibleItems(listOf(alfa), emptyList(), flag).map { it.appLabel }

    @Test
    fun `reloj, calendario y tiempo de uso no ofrecen carpetas`() {
        repository.createFolder("F")

        listOf(
            Constants.FLAG_SET_CLOCK_APP,
            Constants.FLAG_SET_CALENDAR_APP,
            Constants.FLAG_SET_SCREEN_TIME_APP,
        ).forEach { assertEquals(listOf("Alfa"), labels(it)) }
    }

    @Test
    fun `inicio y gestos siguen ofreciendo carpetas`() {
        repository.createFolder("F")

        listOf(
            Constants.FLAG_SET_HOME_APP_1,
            Constants.FLAG_SET_HOME_APP_8,
            Constants.FLAG_SET_SWIPE_LEFT_APP,
            Constants.FLAG_SET_SWIPE_RIGHT_APP,
        ).forEach { assertEquals(listOf("Alfa", "F"), labels(it)) }
    }

    @Test
    fun `no se mueve una carpeta donde ya hay otra con su nombre`() {
        val target = repository.createFolder("Destino")
        val existing = repository.createFolder("Música")
        repository.addItemToFolder(target, existing)
        val moved = repository.createFolder("musica")

        assertEquals(FolderStore.AddResult.NAME_CONFLICT, repository.addItemToFolder(target, moved))
        assertEquals(FolderStore.MoveResult.NAME_CONFLICT, repository.moveFolder(moved, target))
        assertEquals(
            FolderStore.AddResult.NAME_CONFLICT,
            repository.createRootFolderAndAddItem("Destino", moved),
        )

        assertEquals(listOf(existing), repository.childrenOf(target))
        assertEquals(listOf(target, moved), repository.rootFolderIds())
    }

    @Test
    fun `los datos guardados con nombres repetidos se conservan`() {
        val text = "folders-v1\nF\tfolder%3Ap\tP\tfolder%3Aa,folder%3Ab\n" +
                "F\tfolder%3Aa\tX\t\nF\tfolder%3Ab\tX\t\nR\tdrawer\tfolder%3Ap\n"
        val store = FolderStore(FolderStore.deserialize(text))

        assertEquals(listOf("folder:a", "folder:b"), store.childrenOf("folder:p"))
        assertNull(store.parentOf("folder:p"))
    }
}
