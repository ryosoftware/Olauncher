package app.olauncher.folders

import android.content.Context
import android.os.Process
import app.olauncher.data.AppModel
import app.olauncher.data.Constants
import java.text.Collator

/**
 * Estado de navegación y construcción de listas del App Drawer.
 *
 * Mantiene una pila de carpetas abiertas. La lista visible se construye a partir de las
 * aplicaciones que ya tiene cargadas el App Drawer, insertando las filas de carpeta y aplicando la
 * ordenación y el filtrado de pertenencia sin modificar los modelos originales.
 */
class FolderDrawerController(context: Context) {

    private val repository = FolderRepository(context)
    private val collator = Collator.getInstance()
    private var store = repository.load()
    private val stack = ArrayDeque<String>()
    private var openedExternally = false

    /** Pantallas que solo admiten apps: reloj, calendario y tiempo de uso no pueden abrir carpetas. */
    private val flagsWithoutFolders = setOf(
        Constants.FLAG_HIDDEN_APPS,
        Constants.FLAG_SET_CLOCK_APP,
        Constants.FLAG_SET_CALENDAR_APP,
        Constants.FLAG_SET_SCREEN_TIME_APP,
    )

    val isInsideFolder: Boolean
        get() = stack.isNotEmpty()

    val currentFolderId: String?
        get() = stack.lastOrNull()

    val showKeyboardInFolders: Boolean
        get() = repository.showKeyboardInFolders

    fun canHandleBack(): Boolean = stack.isNotEmpty()

    fun reload() {
        store = repository.load()
        while (stack.isNotEmpty() && store.folderName(stack.last()) == null) stack.removeLast()
        if (stack.isEmpty()) openedExternally = false
    }

    /** Abre [folderId]. [external] indica escritorio o deslizamiento. */
    fun open(folderId: String, external: Boolean = false): Boolean {
        if (!store.isFolderId(folderId)) return false
        if (stack.isEmpty()) openedExternally = external
        stack.addLast(folderId)
        return true
    }

    /** Abre [appModel] si es una fila de carpeta. */
    fun openFolderRow(appModel: AppModel, external: Boolean = false): Boolean =
        if (isFolderRow(appModel)) open(appModel.appPackage, external) else false

    fun isFolderRow(appModel: AppModel): Boolean =
        isFolderMarker(appModel.appPackage) && store.isFolderId(appModel.appPackage)

    /**
     * Sube un nivel. Devuelve `false` cuando se ha llegado al contexto inicial abierto desde fuera
     * y el llamador debe cerrar el App Drawer.
     */
    fun goUp(): Boolean {
        if (stack.isEmpty()) return false
        if (openedExternally && stack.size == 1) return false
        stack.removeLast()
        if (stack.isEmpty()) openedExternally = false
        return true
    }

    fun reset() {
        stack.clear()
        openedExternally = false
    }

    /**
     * Reabre la ruta hasta [folderId], p. ej. al volver del selector de carpetas. Si el cajón se abrió
     * desde Inicio o un gesto, la ruta empieza en la carpeta de origen; si no, en la raíz.
     */
    fun openPathTo(folderId: String) {
        val origin = stack.firstOrNull().takeIf { openedExternally }
        reload()
        val chain = store.ancestorIds(folderId)
        openedExternally = origin in chain
        stack.clear()
        stack.addAll(if (openedExternally) chain.dropWhile { it != origin } else chain)
    }

    /** Nombre de la carpeta abierta, o `null` en la raíz del App Drawer. */
    fun currentFolderName(): String? = currentFolderId?.let { store.folderName(it) }

    /** `true` si al retirar la referencia actual la carpeta se eliminará definitivamente. */
    fun folderWillBeDeleted(folderId: String): Boolean =
        store.isFolderId(folderId) && store.referenceCount(folderId) <= 1

    fun addItemToFolder(folderId: String, itemId: String): FolderStore.AddResult {
        val result = repository.addItemToFolder(folderId, itemId)
        reload()
        return result
    }

    fun createRootFolderAndAdd(name: String, itemId: String): FolderStore.AddResult {
        val result = repository.createRootFolderAndAddItem(name, itemId)
        reload()
        return result
    }

    fun renameFolder(folderId: String, name: String): Boolean {
        val result = repository.renameFolder(folderId, name)
        reload()
        return result
    }

    /**
     * Quita [appModel] de la carpeta abierta. Si es un resultado de búsqueda que solo está en
     * subcarpetas, lo quita de todas ellas.
     */
    fun removeFromCurrentFolder(appModel: AppModel): Boolean {
        val folderId = currentFolderId ?: return false
        val itemId = itemIdOf(appModel) ?: return false
        val containing = store.containingFolders(itemId)
        val targets = if (folderId in containing) listOf(folderId)
        else containing.intersect(store.subtreeFolderIds(folderId).toSet())
        targets.forEach { repository.removeItemFromFolder(it, itemId) }
        reload()
        return targets.isNotEmpty()
    }

    /** Quita una carpeta de la raíz o, si es un resultado de búsqueda anidado, de su carpeta padre. */
    fun removeFolderFromDrawer(appModel: AppModel): Boolean {
        val folderId = appModel.appPackage
        if (!isFolderMarker(folderId)) return false
        val parentId = store.parentOf(folderId)
        val result = if (parentId == null) repository.removeFolderFromDrawer(folderId)
        else repository.removeFolderFromParent(parentId, folderId)
        reload()
        return result
    }

    /**
     * Lista visible: raíz decorada con carpetas o contenido de la carpeta actual.
     * [extraApps] aporta elementos adicionales (espacio privado) para resolver contenido.
     */
    fun visibleItems(
        apps: List<AppModel>,
        extraApps: List<AppModel>,
        flag: Int,
    ): MutableList<AppModel> {
        val folderId = currentFolderId ?: return rootItems(apps, flag)
        return folderItems(folderId, apps, extraApps)
    }

    /**
     * Corpus para la búsqueda: los elementos visibles del nivel actual más todo el contenido de
     * las carpetas de ese nivel y de sus subcarpetas. [resolveApps] debe incluir las apps ocultas
     * que puedan vivir dentro de carpetas. En la raíz añade [extraApps] al final, como upstream.
     * El contenido de carpetas que ya está visible no se repite; las distintas entradas de un mismo
     * paquete comparten identidad y se conservan todas.
     */
    fun searchItems(
        visible: List<AppModel>,
        resolveApps: List<AppModel>,
        extraApps: List<AppModel>,
        flag: Int,
    ): List<AppModel> {
        if (flag != Constants.FLAG_LAUNCH_APP) return visible

        val privateApps = if (isInsideFolder) emptyList() else extraApps
        val found = (visible + privateApps).mapTo(HashSet()) { itemIdOf(it) }
        val nestedIds = store.subtreeItemIds(currentFolderId).filterNot { it in found }
        if (nestedIds.isEmpty()) return visible + privateApps
        return sorted(visible + resolve(nestedIds, resolveApps + extraApps)) + privateApps
    }

    /** Filas de [itemIds]; de un paquete con varias entradas devuelve todas. */
    private fun resolve(itemIds: List<String>, apps: List<AppModel>): List<AppModel> {
        val byId = apps.distinct().groupBy { itemIdOf(it) }
        return itemIds.flatMap { id ->
            if (store.isFolderId(id)) listOfNotNull(folderRow(id)) else byId[id].orEmpty()
        }
    }

    private fun sorted(items: List<AppModel>): MutableList<AppModel> = FolderSort.sorted(
        items = items,
        labelOf = { it.appLabel },
        isFolder = { isFolderMarker(it.appPackage) },
        foldersFirst = repository.showFoldersFirst,
    ).toMutableList()

    private fun rootItems(apps: List<AppModel>, flag: Int): MutableList<AppModel> {
        if (flag in flagsWithoutFolders) return apps.toMutableList()

        val visible = apps.toMutableList()
        // Con allowDuplicateItems=false, la raíz oculta lo que ya está en una carpeta alcanzable
        // desde el cajón. Las carpetas que solo están en Inicio o en un gesto no ocultan nada.
        if (flag == Constants.FLAG_LAUNCH_APP && !repository.allowDuplicateItems) {
            val reachable = store.subtreeItemIds(null).toSet()
            visible.removeAll { item -> itemIdOf(item) in reachable }
        }

        val folderRows = store.rootFolderIds().mapNotNull { folderRow(it) }
        if (folderRows.isEmpty()) return visible

        return sorted(visible + folderRows)
    }

    private fun folderItems(
        folderId: String,
        apps: List<AppModel>,
        extraApps: List<AppModel>,
    ): MutableList<AppModel> =
        sorted(resolve(store.childrenOf(folderId), apps + extraApps))

    private fun folderRow(folderId: String): AppModel.App? {
        val name = store.folderName(folderId) ?: return null
        return AppModel.App(
            appLabel = name,
            key = collator.getCollationKey(name),
            appPackage = folderId,
            activityClassName = null,
            isNew = false,
            user = Process.myUserHandle(),
        )
    }
}
