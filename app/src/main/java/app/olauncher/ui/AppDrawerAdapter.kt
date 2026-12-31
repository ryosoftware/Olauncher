package app.olauncher.ui

import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserHandle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Filter
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import app.olauncher.R
import app.olauncher.data.AppModel
import app.olauncher.data.Constants
import app.olauncher.databinding.AdapterAppDrawerBinding
import app.olauncher.databinding.AdapterPrivateSpaceHeaderBinding
import app.olauncher.folders.isFolderMarker
import app.olauncher.helper.appLabelMatches
import app.olauncher.helper.hideKeyboard
import app.olauncher.helper.isSystemApp
import app.olauncher.helper.matchesPrivateSpaceLabel
import app.olauncher.helper.vibrateTap
import java.util.concurrent.atomic.AtomicInteger

class AppDrawerAdapter(
    private var flag: Int,
    private val appLabelGravity: Int,
    private val appClickListener: (AppModel) -> Unit,
    private val appInfoListener: (AppModel) -> Unit,
    private val appDeleteListener: (AppModel) -> Unit,
    private val appHideListener: (AppModel) -> Unit,
    private val appRenameListener: (AppModel, String) -> Unit,
    privateSpaceLabel: String,
    private val privateSpaceToggleListener: (Boolean) -> Unit,
    private val privateSpaceSettingsListener: () -> Unit = {},
) : ListAdapter<AppModel, RecyclerView.ViewHolder>(DIFF_CALLBACK) {

    companion object {
        const val VIEW_TYPE_APP = 0
        const val VIEW_TYPE_PRIVATE_HEADER = 1

        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<AppModel>() {
            override fun areItemsTheSame(oldItem: AppModel, newItem: AppModel): Boolean = when {
                oldItem is AppModel.App && newItem is AppModel.App ->
                    oldItem.appPackage == newItem.appPackage && oldItem.user == newItem.user &&
                        oldItem.activityClassName == newItem.activityClassName

                oldItem is AppModel.PinnedShortcut && newItem is AppModel.PinnedShortcut ->
                    oldItem.identity == newItem.identity

                oldItem is AppModel.PrivateSpaceHeader && newItem is AppModel.PrivateSpaceHeader -> true

                else -> false
            }

            override fun areContentsTheSame(oldItem: AppModel, newItem: AppModel): Boolean =
                oldItem == newItem
        }
    }

    var folderContext = false
    var onFolderAction: (AppModel) -> Unit = {}
    var folderRemoveLabel: (AppModel) -> Int = { R.string.remove_from_folder }

    private val search = DrawerSearch()
    private val privateSpaceLabels = listOf(privateSpaceLabel, "Private space")
    private var privateUnlockOffered = false
    private val appFilter = createAppFilter()
    private val myUserHandle = android.os.Process.myUserHandle()
    private val listVersion = AtomicInteger(0)
    private val pendingCommitCallbacks = ArrayDeque<Runnable>()

    @Volatile
    private var appsList: List<AppModel> = emptyList()

    /**
     * Corpus opcional para la búsqueda. Incluye las apps ocultas dentro de carpetas y el contenido
     * de las subcarpetas; cuando es `null` se filtra sobre [appsList].
     */
    @Volatile
    var searchCorpus: List<AppModel>? = null

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is AppModel.PrivateSpaceHeader -> VIEW_TYPE_PRIVATE_HEADER
            else -> VIEW_TYPE_APP
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_PRIVATE_HEADER -> PrivateSpaceHeaderViewHolder(
                AdapterPrivateSpaceHeaderBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )

            else -> ViewHolder(
                AdapterAppDrawerBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            val appModel = getItem(position)
            when (holder) {
                is PrivateSpaceHeaderViewHolder -> {
                    holder.bind(
                        (appModel as AppModel.PrivateSpaceHeader).isLocked,
                        appLabelGravity,
                        { locked ->
                            privateUnlockOffered = true
                            privateSpaceToggleListener(locked)
                        },
                        privateSpaceSettingsListener,
                    )
                }

                is ViewHolder -> holder.bind(
                    flag,
                    appLabelGravity,
                    myUserHandle,
                    appModel,
                    appClickListener,
                    appDeleteListener,
                    appInfoListener,
                    appHideListener,
                    appRenameListener,
                    onFolderAction,
                    { folderContext },
                    folderRemoveLabel,
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun onQueryChanged(query: String, allowAutoLaunch: Boolean) {
        if (query.isBlank()) privateUnlockOffered = false
        search.changeQuery(query, allowAutoLaunch && flag == Constants.FLAG_LAUNCH_APP)
        appFilter.filter(query)
    }

    fun cancelAutoLaunch() = search.cancelAutoLaunch()

    private fun filterRows(
        rows: List<AppModel>,
        corpus: List<AppModel>?,
        query: CharSequence?,
    ): List<AppModel> {
        val index = rows.indexOfFirst { it is AppModel.PrivateSpaceHeader }
        val header = rows.getOrNull(index) as? AppModel.PrivateSpaceHeader
        if (query.isNullOrBlank()) {
            return if (header?.hiddenUntilSearched == true) rows.filterNot { it === header } else rows
        }
        // Las apps normales y carpetas se buscan en el corpus recursivo; el espacio privado se
        // resuelve aparte a partir de sus propias filas para no perder su cabecera ni duplicarla.
        val searchBase = corpus ?: rows
        val matches = searchBase.filter { item ->
            item !is AppModel.PrivateSpaceHeader &&
                    item.appPackage.isNotEmpty() &&
                    appLabelMatches(item.appLabel, query)
        }
        if (header == null) return matches
        // A shorter prefix must also hold back auto-launch when only one ordinary app matches.
        val matchingApps = matches.count { !isFolderMarker(it.appPackage) }
        if (!matchesPrivateSpaceLabel(query, privateSpaceLabels, matchingApps)) return matches
        if (header.isLocked) return matches + header
        // Searching for the space itself reveals its apps together, below its lock control.
        val privateSpaceSection = rows.subList(index, rows.size).filterNot { item ->
            item !is AppModel.PrivateSpaceHeader && item.appPackage.isEmpty()
        }
        return matches.filterNot { it.user == header.user } + privateSpaceSection
    }

    private class Matches(
        val source: List<AppModel>,
        val corpus: List<AppModel>?,
        val version: Int,
        val rows: List<AppModel>,
    )

    private fun createAppFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSearch: CharSequence?): FilterResults {
                val source = appsList
                val corpus = searchCorpus
                return FilterResults().apply {
                    values = Matches(source, corpus, listVersion.get(), filterRows(source, corpus, charSearch))
                }
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                // Descarta filtros obsoletos por lista/corpus/query antiguos (upstream #802 + MOD-014)
                val matches = results?.values as? Matches ?: return
                val query = constraint.toString()
                if (matches.source !== appsList || matches.corpus !== searchCorpus ||
                    matches.version != listVersion.get() || query != search.query
                ) return
                submitList(matches.rows) {
                    if (matches.source === appsList) {
                        while (pendingCommitCallbacks.isNotEmpty()) {
                            val callback = pendingCommitCallbacks.removeFirst()
                            runCatching { callback.run() }
                        }
                        if (search.consumeAutoLaunch(query)) autoLaunch()
                    }
                }
            }
        }
    }

    private fun autoLaunch() {
        val app = currentList.singleOrNull() ?: return
        if (app is AppModel.PrivateSpaceHeader) {
            if (app.isLocked && !privateUnlockOffered) {
                privateUnlockOffered = true
                privateSpaceToggleListener(false)
            }
            return
        }
        // Entrar en una carpeta no es "lanzar": la autoapertura solo aplica a apps
        if (app.appPackage.isEmpty() || isFolderMarker(app.appPackage)) return
        try {
            appClickListener(app)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setAppList(apps: List<AppModel>, onCommitted: Runnable? = null) {
        if (onCommitted != null) pendingCommitCallbacks.add(onCommitted)
        // Keep submitted lists immutable while DiffUtil compares them. The last row adds padding.
        appsList = apps + AppModel.App(
            appLabel = "",
            key = null,
            appPackage = "",
            activityClassName = "",
            user = myUserHandle
        )
        // La versión se incrementa después de asignar la lista: cualquier filtro posterior ya ve
        // los elementos nuevos y los anteriores quedan invalidados.
        listVersion.incrementAndGet()
        appFilter.filter(search.query)
    }

    fun launchFirstInList() {
        when (val first = currentList.firstOrNull()) {
            is AppModel.PrivateSpaceHeader -> if (first.isLocked) {
                privateUnlockOffered = true
                privateSpaceToggleListener(false)
            }

            null -> return
            else -> if (first.appPackage.isNotEmpty()) appClickListener(first)
        }
    }

    class PrivateSpaceHeaderViewHolder(private val binding: AdapterPrivateSpaceHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(
            locked: Boolean,
            appLabelGravity: Int,
            toggleListener: (Boolean) -> Unit,
            settingsListener: () -> Unit,
        ) = with(binding) {
            privateSpaceTitle.gravity = appLabelGravity
            privateSpaceTitle.contentDescription = root.context.getString(
                if (locked) R.string.private_space_unlock else R.string.private_space_lock
            )
            privateSpaceTitle.setOnClickListener { toggleListener(!locked) }
            privateSpaceTitle.setOnLongClickListener {
                settingsListener()
                true
            }
        }
    }

    class ViewHolder(private val binding: AdapterAppDrawerBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(
            flag: Int,
            appLabelGravity: Int,
            myUserHandle: UserHandle,
            appModel: AppModel,
            clickListener: (AppModel) -> Unit,
            appDeleteListener: (AppModel) -> Unit,
            appInfoListener: (AppModel) -> Unit,
            appHideListener: (AppModel) -> Unit,
            appRenameListener: (AppModel, String) -> Unit,
            appFolderListener: (AppModel) -> Unit,
            isFolderContext: () -> Boolean,
            folderRemoveLabel: (AppModel) -> Int,
        ) = with(binding) {
            val isFolder = isFolderMarker(appModel.appPackage)
            val hasActions = appModel.appPackage.isNotEmpty()
            appHideLayout.visibility = View.GONE
            renameLayout.visibility = View.GONE
            appTitle.visibility = View.VISIBLE

            // Show indicators in title based on app type and state
            appTitle.text = buildString {
                append(appModel.appLabel)
                if (appModel.isNew) append(" ✦")
            }
            appTitle.gravity = appLabelGravity
            appTitle.importantForAccessibility = if (appModel.appPackage.isEmpty())
                View.IMPORTANT_FOR_ACCESSIBILITY_NO else View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
            // Indicador de carpeta alineado a la derecha, escalado con el tamaño de texto
            if (isFolder) {
                val maxSize = (24 * root.resources.displayMetrics.density).toInt()
                val iconSize = (appTitle.textSize * 0.7f).toInt().coerceAtMost(maxSize)
                val chevron = ContextCompat.getDrawable(root.context, R.drawable.ic_chevron_right)
                chevron?.setBounds(0, 0, iconSize, iconSize)
                appTitle.setCompoundDrawables(null, null, chevron, null)
            } else {
                appTitle.setCompoundDrawables(null, null, null, null)
            }
            otherProfileIndicator.isVisible = appModel.user != myUserHandle

            appTitle.setOnClickListener {
                root.context.vibrateTap()
                clickListener(appModel)
            }

            appTitle.setOnLongClickListener {
                // En modo selección las carpetas solo sirven como destino, sin menú propio
                val canShowMenu = hasActions && (!isFolder || flag == Constants.FLAG_LAUNCH_APP)
                if (canShowMenu) {
                    val inFolder = isFolderContext()
                    val isShortcut = appModel is AppModel.PinnedShortcut
                    // Un pinned-shortcut solo se desancla desde el App Drawer, no dentro de carpetas
                    appDelete.isVisible = !isFolder && !(isShortcut && inFolder)
                    appInfo.isVisible = !isFolder
                    // Ocultar un shortcut no está soportado: solo se muestra al retirarlo de una carpeta
                    appHide.isVisible = !(isShortcut && !inFolder)
                    // Añadir a carpeta solo tiene sentido en el App Drawer real
                    appFolder.isVisible = flag == Constants.FLAG_LAUNCH_APP
                    appDelete.alpha = when (
                        appModel is AppModel.PinnedShortcut || !root.context.isSystemApp(appModel.appPackage, appModel.user)
                    ) {
                        true -> 1.0f
                        false -> 0.5f
                    }
                    // «Borrar», no «Quitar»: elimina el shortcut del todo, no solo de una carpeta
                    appDelete.text = if (appModel is AppModel.PinnedShortcut)
                        root.context.getString(R.string.folder_delete)
                    else
                        root.context.getString(R.string.delete)
                    val folderLabel = if (isFolder) folderRemoveLabel(appModel) else 0
                    appHide.text = when {
                        flag == Constants.FLAG_HIDDEN_APPS ->
                            root.context.getString(R.string.adapter_show)

                        isFolder -> root.context.getString(folderLabel)
                        inFolder -> root.context.getString(R.string.remove_from_folder)
                        else -> root.context.getString(R.string.adapter_hide)
                    }
                    val hideIcon = if (isFolder && folderLabel == R.string.folder_delete)
                        R.drawable.ic_delete
                    else
                        R.drawable.ic_hide
                    appHide.setCompoundDrawablesWithIntrinsicBounds(0, hideIcon, 0, 0)
                    appTitle.visibility = View.INVISIBLE
                    appHide.alpha = 1.0f
                    appHideLayout.visibility = View.VISIBLE
                    // Only allow renaming non hidden apps
                    appRename.isVisible = flag != Constants.FLAG_HIDDEN_APPS
                }
                true
            }

            // Configure rename behavior
            appRename.setOnClickListener {
                if (hasActions) {
                    etAppRename.hint = if (isFolder) ""
                    else getAppName(etAppRename.context, appModel.appPackage, appModel.user)
                    etAppRename.setText(appModel.appLabel)
                    etAppRename.setSelectAllOnFocus(true)
                    renameLayout.visibility = View.VISIBLE
                    appHideLayout.visibility = View.GONE
                    etAppRename.imeOptions = EditorInfo.IME_ACTION_DONE
                    etAppRename.requestFocus()
                    ViewCompat.getWindowInsetsController(etAppRename)?.show(WindowInsetsCompat.Type.ime())
                }
            }
            etAppRename.onFocusChangeListener = View.OnFocusChangeListener { _, hasFocus ->
                appTitle.visibility = if (hasFocus) View.INVISIBLE else View.VISIBLE
                root.requestApplyInsets()
            }
            etAppRename.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    etAppRename.hint = if (isFolder) ""
                    else getAppName(etAppRename.context, appModel.appPackage, appModel.user)
                }

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    etAppRename.hint = ""
                }
            })
            etAppRename.setOnEditorActionListener { _, actionCode, _ ->
                if (actionCode == EditorInfo.IME_ACTION_DONE) {
                    val renameLabel = etAppRename.text.toString().trim()
                    if (renameLabel.isNotBlank() && hasActions) {
                        appRenameListener(appModel, renameLabel)
                        renameLayout.visibility = View.GONE
                    }
                    true
                }
                false
            }
            tvSaveRename.setOnClickListener {
                etAppRename.hideKeyboard()
                val renameLabel = etAppRename.text.toString().trim()
                if (renameLabel.isNotBlank() && hasActions) {
                    appRenameListener(appModel, renameLabel)
                    renameLayout.visibility = View.GONE
                } else if (isFolder) {
                    // El nombre de una carpeta no puede quedar vacío: se conserva el actual
                    renameLayout.visibility = View.GONE
                } else {
                    appRenameListener(
                        appModel,
                        getAppName(etAppRename.context, appModel.appPackage, appModel.user)
                    )
                    renameLayout.visibility = View.GONE
                }
            }
            appInfo.setOnClickListener { appInfoListener(appModel) }
            appDelete.setOnClickListener { appDeleteListener(appModel) }
            appMenuClose.setOnClickListener {
                appHideLayout.visibility = View.GONE
                appTitle.visibility = View.VISIBLE
            }
            appRenameClose.setOnClickListener {
                etAppRename.hideKeyboard()
                renameLayout.visibility = View.GONE
                appTitle.visibility = View.VISIBLE
            }
            appHide.setOnClickListener { appHideListener(appModel) }
            appFolder.setOnClickListener {
                appHideLayout.visibility = View.GONE
                appTitle.visibility = View.VISIBLE
                appFolderListener(appModel)
            }
        }

        private fun getAppName(context: Context, appPackage: String, user: UserHandle): String {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
            return try {
                val activityList = launcherApps.getActivityList(appPackage, user)
                if (activityList.isNotEmpty()) {
                    activityList.first().label.toString()
                } else {
                    val packageManager = context.packageManager
                    packageManager.getApplicationLabel(
                        packageManager.getApplicationInfo(appPackage, 0)
                    ).toString()
                }
            } catch (_: Exception) {
                "" // As a fallback, display an empty string.
            }
        }
    }
}
