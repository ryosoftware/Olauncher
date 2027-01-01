package app.olauncher.ui

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.text.Spannable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.view.animation.PathInterpolator
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.InputMethodManager
import android.widget.Scroller
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.widget.SearchView
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Recycler
import app.olauncher.MainViewModel
import app.olauncher.R
import app.olauncher.data.AppModel
import app.olauncher.data.Constants
import app.olauncher.data.Prefs
import app.olauncher.databinding.FragmentAppDrawerBinding
import app.olauncher.folders.ARG_FOLDER_EXTERNAL
import app.olauncher.folders.ARG_FOLDER_ID
import app.olauncher.folders.ARG_PICKER_CURRENT_FOLDER
import app.olauncher.folders.ARG_PICKER_ITEM_ID
import app.olauncher.folders.FOLDER_PICKER_RESULT
import app.olauncher.folders.FolderDrawerController
import app.olauncher.folders.isFolderMarker
import app.olauncher.folders.itemIdOf
import app.olauncher.helper.calculate
import app.olauncher.helper.copyToClipboard
import app.olauncher.helper.deletePinnedShortcut
import app.olauncher.helper.hideKeyboard
import app.olauncher.helper.isCalculationInput
import app.olauncher.helper.isEinkDisplay
import app.olauncher.helper.isSystemAnimationsDisabled
import app.olauncher.helper.isSystemApp
import app.olauncher.helper.openAppInfo
import app.olauncher.helper.openSearch
import app.olauncher.helper.openUrl
import app.olauncher.helper.showKeyboard
import app.olauncher.helper.showToast
import app.olauncher.helper.uninstall

class AppDrawerFragment : BaseFragment() {

    private lateinit var prefs: Prefs
    private lateinit var adapter: AppDrawerAdapter
    private lateinit var linearLayoutManager: LinearLayoutManager
    private lateinit var folderController: FolderDrawerController
    private var defaultQueryHint: CharSequence? = ""
    private var folderBackCallback: OnBackPressedCallback? = null
    private var suppressQueryFilter = false
    private var searchTextView: TextView? = null
    private var cachedIsCjkKeyboard: Boolean? = null

    private var flag = Constants.FLAG_LAUNCH_APP
    private val includeHiddenApps get() = flag in Constants.FLAG_SET_HOME_APP_1..Constants.FLAG_SET_SWIPE_RIGHT_APP
    private var canRename = false
    private var currentAppList: List<AppModel>? = null
    private var currentHiddenApps: List<AppModel> = emptyList()
    private var hiddenAppsRequested = false

    private val viewModel: MainViewModel by activityViewModels()
    private var _binding: FragmentAppDrawerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentAppDrawerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = Prefs(requireContext())
        arguments?.let {
            flag = it.getInt(Constants.Key.FLAG, Constants.FLAG_LAUNCH_APP)
            canRename = it.getBoolean(Constants.Key.RENAME, false)
        }

        folderController = FolderDrawerController(requireContext())
        arguments?.getString(ARG_FOLDER_ID)?.let { folderId ->
            folderController.open(
                folderId,
                external = arguments?.getBoolean(ARG_FOLDER_EXTERNAL, false) ?: false,
            )
        }
        restorePickerFolder()

        initViews()
        defaultQueryHint = binding.search.queryHint
        updateSearchHint()
        initAdapter()
        initSearch()
        initObservers()
        initClickListeners()
        registerFolderBackCallback()
    }

    private fun initViews() {
        if (flag == Constants.FLAG_HIDDEN_APPS)
            binding.search.queryHint = getString(R.string.hidden_apps)
        else if (flag in Constants.FLAG_SET_HOME_APP_1..Constants.FLAG_SET_SCREEN_TIME_APP)
            binding.search.queryHint = getString(R.string.select_an_app)
        binding.calculationResult.gravity = drawerGravity
        try {
            searchTextView = binding.search.findViewById(R.id.search_src_text)
            searchTextView?.apply {
                gravity = drawerGravity
                // AppCompat fixes the editor at 36dp, which clips larger text.
                val metrics = paint.fontMetricsInt
                val required = metrics.bottom - metrics.top + paddingTop + paddingBottom
                if (required > layoutParams.height) {
                    updateLayoutParams { height = required }
                    binding.search.updateLayoutParams {
                        height = maxOf(required, (48 * resources.displayMetrics.density).toInt())
                    }
                }
            }
            if (flag == Constants.FLAG_LAUNCH_APP) searchTextView?.contentDescription = getString(R.string.all_apps)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun initSearch() {
        if (flag == Constants.FLAG_LAUNCH_APP) binding.search.isSaveFromParentEnabled = false
        binding.search.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!isResumed || findNavController().currentDestination?.id != R.id.appListFragment) return true
                adapter.cancelAutoLaunch()
                if (binding.calculationResult.isVisible)
                    binding.calculationResult.performClick()
                else if (query?.startsWith("!") == true)
                    requireContext().openUrl(Constants.URL_DUCK_SEARCH + query.replace(" ", "%20"))
                else if (!adapter.launchFirstMatch(query.orEmpty()))
                    requireContext().openSearch(query?.trim())
                return true
            }

            override fun onQueryTextChange(newText: String): Boolean {
                try {
                    if (suppressQueryFilter) {
                        showCalculation(null)
                        binding.appRename.visibility =
                            if (canRename && newText.isNotBlank()) View.VISIBLE else View.GONE
                        return true
                    }
                    val math = flag == Constants.FLAG_LAUNCH_APP && isCalculationInput(newText)
                    showCalculation(if (math) calculate(newText) else null)
                    adapter.onQueryChanged(newText, !math && isResumed && !isSearchComposing())
                    // La búsqueda en la raíz puede incluir apps ocultas dentro de carpetas
                    if (newText.isNotBlank() && flag == Constants.FLAG_LAUNCH_APP)
                        ensureHiddenAppsLoaded()
                    binding.appRename.visibility =
                        if (canRename && newText.isNotBlank()) View.VISIBLE else View.GONE
                    return true
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                return false
            }
        })
    }

    private fun showCalculation(result: String?) {
        val view = binding.calculationResult
        searchTextView?.textDirection = if (result == null) View.TEXT_DIRECTION_FIRST_STRONG else View.TEXT_DIRECTION_LTR
        view.isVisible = result != null
        if (result == null) return
        view.text = getString(R.string.calculation_result, result)
        view.contentDescription = getString(R.string.accessibility_label_value, getString(R.string.copy), result)
        view.setOnClickListener {
            requireContext().copyToClipboard(result)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU)
                requireContext().showToast(R.string.copied)
        }
    }

    private fun isSearchComposing(): Boolean {
        val text = searchTextView?.text
        if (text !is Spannable) return false
        val start = BaseInputConnection.getComposingSpanStart(text)
        val end = BaseInputConnection.getComposingSpanEnd(text)
        if (start !in 0 until end) return false
        return isCjkKeyboard()
    }

    private fun isCjkKeyboard(): Boolean {
        cachedIsCjkKeyboard?.let { return it }
        val result = try {
            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            val subtype = imm.currentInputMethodSubtype
            val language = when {
                subtype == null -> ""
                subtype.languageTag.isNotEmpty() -> subtype.languageTag // e.g. "zh-CN", "ja-JP", "en-US"
                else -> subtype.locale // deprecated fallback, e.g. "zh_CN"
            }
            language.startsWith("zh") || language.startsWith("ja") || language.startsWith("ko")
        } catch (e: Exception) {
            false
        }
        cachedIsCjkKeyboard = result
        return result
    }

    private val drawerGravity get() =
        Gravity.getAbsoluteGravity(prefs.appLabelAlignment, resources.configuration.layoutDirection)

    private fun initAdapter() {
        adapter = AppDrawerAdapter(
            flag,
            drawerGravity,
            appClickListener = { appModel ->
                if (!isResumed || findNavController().currentDestination?.id != R.id.appListFragment)
                    return@AppDrawerAdapter
                if (flag == Constants.FLAG_LAUNCH_APP && folderController.openFolderRow(appModel)) {
                    ensureHiddenAppsLoaded()
                    onFolderChanged(resetScroll = true)
                } else if (flag == Constants.FLAG_LAUNCH_APP || flag == Constants.FLAG_HIDDEN_APPS) {
                    binding.search.setQuery("", false)
                    findNavController().popBackStack(R.id.mainFragment, false)
                    viewModel.selectedApp(appModel, flag)
                } else {
                    viewModel.selectedApp(appModel, flag)
                    closeDrawer()
                }
            },
            appInfoListener = {
                openAppInfo(
                    requireContext(),
                    it.user,
                    it.appPackage
                )
                findNavController().popBackStack(R.id.mainFragment, false)
            },
            appDeleteListener = { appModel ->
                // Las carpetas no se desinstalan ni tienen información de app
                if (isFolderMarker(appModel.appPackage)) return@AppDrawerAdapter
                when (appModel) {
                    is AppModel.PrivateSpaceHeader -> {}
                    is AppModel.PinnedShortcut ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
                            requireContext().deletePinnedShortcut(
                                packageName = appModel.appPackage,
                                shortcutIdToDelete = appModel.shortcutId,
                                user = appModel.user,
                            )
                        }

                    is AppModel.App -> {
                        if (appModel.user != Process.myUserHandle()) {
                            openAppInfo(requireContext(), appModel.user, appModel.appPackage)
                        } else if (requireContext().isSystemApp(appModel.appPackage, appModel.user)) {
                            requireContext().showToast(getString(R.string.system_app_cannot_delete))
                            openAppInfo(requireContext(), appModel.user, appModel.appPackage)
                        } else {
                            requireContext().uninstall(appModel.appPackage)
                        }
                    }
                }
                viewModel.getAppList(includeHiddenApps)
            },
            appHideListener = { appModel ->
                if (folderController.isInsideFolder) {
                    folderController.removeFromCurrentFolder(appModel)
                    onFolderChanged()
                    return@AppDrawerAdapter
                }
                if (isFolderMarker(appModel.appPackage)) {
                    folderController.removeFolderFromDrawer(appModel)
                    onFolderChanged()
                    return@AppDrawerAdapter
                }
                if (appModel is AppModel.PinnedShortcut) {
                    requireContext().showToast(getString(R.string.cannot_hide_pinned_shortcuts))
                    return@AppDrawerAdapter
                }
                val newSet = mutableSetOf<String>()
                newSet.addAll(prefs.hiddenApps)
                if (flag == Constants.FLAG_HIDDEN_APPS)
                    newSet.remove(appModel.appPackage + "|" + appModel.user.toString())
                else
                    newSet.add(appModel.appPackage + "|" + appModel.user.toString())

                prefs.hiddenApps = newSet
                if (newSet.isEmpty())
                    closeDrawer()
                if (prefs.firstHide) {
                    binding.search.hideKeyboard()
                    prefs.firstHide = false
                    viewModel.showDialog.postValue(Constants.Dialog.HIDDEN)
                    findNavController().navigate(R.id.action_appListFragment_to_settingsFragment2)
                }
                viewModel.getAppList(includeHiddenApps)
                // Necesario también en FLAG_LAUNCH_APP: las apps ocultas pueden vivir en carpetas
                viewModel.getHiddenApps()
            },
            appRenameListener = { appModel, renameLabel ->
                if (isFolderMarker(appModel.appPackage)) {
                    if (!folderController.renameFolder(appModel.appPackage, renameLabel)) {
                        requireContext().showToast(getString(R.string.folder_name_exists))
                    }
                    onFolderChanged()
                    return@AppDrawerAdapter
                }
                val identifier = when (appModel) {
                    is AppModel.PinnedShortcut -> appModel.identity
                    is AppModel.App -> appModel.appPackage
                    else -> return@AppDrawerAdapter
                }
                prefs.setAppRenameLabel(identifier, renameLabel)
                viewModel.getAppList(includeHiddenApps)
                // Mantiene actualizados los renombrados de apps ocultas dentro de carpetas
                if (folderController.isInsideFolder) viewModel.getHiddenApps()
            },
            privateSpaceLabel = getString(R.string.private_space),
            privateSpaceToggleListener = { locked ->
                if (!isResumed) return@AppDrawerAdapter
                binding.search.hideKeyboard()
                viewModel.setPrivateSpaceLocked(locked)
            },
            privateSpaceSettingsListener = {
                viewModel.openPrivateSpaceSettings()
                findNavController().popBackStack(R.id.mainFragment, false)
            }
        )
        adapter.folderContext = folderController.isInsideFolder
        adapter.onFolderAction = { openFolderPicker(it) }
        adapter.folderRemoveLabel = { appModel ->
            if (folderController.folderWillBeDeleted(appModel.appPackage))
                R.string.folder_delete
            else
                R.string.remove_from_folder
        }

        linearLayoutManager = object : LinearLayoutManager(requireContext()) {
            override fun scrollVerticallyBy(
                dx: Int,
                recycler: Recycler,
                state: RecyclerView.State,
            ): Int {
                val scrollRange = super.scrollVerticallyBy(dx, recycler, state)
                val overScroll = dx - scrollRange
                if (overScroll < -10 && binding.recyclerView.scrollState == RecyclerView.SCROLL_STATE_DRAGGING)
                    checkMessageAndExit()
                return scrollRange
            }
        }

        binding.recyclerView.layoutManager = linearLayoutManager
        binding.recyclerView.adapter = adapter
        binding.recyclerView.addOnScrollListener(getRecyclerViewOnScrollListener())
        binding.recyclerView.itemAnimator = null
        keepRenameVisible(binding.recyclerView)
        if (requireContext().isEinkDisplay()) {
            increaseFlingFriction(binding.recyclerView)
            binding.recyclerView.overScrollMode = View.OVER_SCROLL_NEVER
            binding.recyclerView.isVerticalFadingEdgeEnabled = false
            binding.root.background = null
        } else if (requireContext().isSystemAnimationsDisabled().not())
            binding.recyclerView.layoutAnimation =
                AnimationUtils.loadLayoutAnimation(requireContext(), R.anim.layout_anim_from_bottom)
    }

    private fun increaseFlingFriction(list: RecyclerView) {
        // RecyclerView doesn't expose its scroller's friction. Let Android calculate the
        // trajectory at full release speed, while RecyclerView handles touches and list edges.
        val scroller = Scroller(list.context, null, false).apply {
            setFriction(2f * ViewConfiguration.getScrollFriction())
        }
        // Control points of Android's standard fling spline.
        val spline = PathInterpolator(0.175f, 0.5f, 0.35f, 1f)
        list.onFlingListener = object : RecyclerView.OnFlingListener() {
            override fun onFling(velocityX: Int, velocityY: Int): Boolean {
                val limit = list.maxFlingVelocity
                val velocity = velocityY.coerceIn(-limit, limit)
                scroller.fling(0, 0, 0, velocity, 0, 0, Int.MIN_VALUE, Int.MAX_VALUE)
                if (scroller.finalY == 0) return false
                list.smoothScrollBy(0, scroller.finalY, spline, scroller.duration)
                return true
            }
        }
    }

    private fun keepRenameVisible(list: RecyclerView) {
        ViewCompat.setOnApplyWindowInsetsListener(list) { _, insets ->
            val editor = list.findFocus()?.takeIf { it.id == R.id.etAppRename }
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            // Only reserve the part of the keyboard that actually overlaps the list.
            val overlap = if (editor != null && ime > 0) {
                val location = IntArray(2)
                list.getLocationInWindow(location)
                (location[1] + list.height + ime - list.rootView.height).coerceAtLeast(0)
            } else 0
            if (list.paddingBottom != overlap) list.updatePadding(bottom = overlap)
            if (editor != null && ime > 0) {
                list.doOnLayout {
                    val row = list.findContainingItemView(editor) ?: return@doOnLayout
                    val dy = row.bottom - (list.height - list.paddingBottom)
                    if (editor.hasFocus() && dy > 0) list.scrollBy(0, dy)
                }
            }
            insets
        }
    }

    private fun initObservers() {
        viewModel.firstOpen.observe(viewLifecycleOwner) {
        }
        if (flag == Constants.FLAG_HIDDEN_APPS) {
            viewModel.getHiddenApps()
            viewModel.hiddenApps.observe(viewLifecycleOwner) { apps ->
                if (apps == null) return@observe
                if (apps.isEmpty()) {
                    if (closeDrawer()) requireContext().showToast(getString(R.string.no_hidden_apps))
                } else {
                    adapter.setAppList(apps)
                }
            }
        } else {
            val source = if (includeHiddenApps) viewModel.pickerApps else viewModel.appList
            source.observe(viewLifecycleOwner) {
                currentAppList = it
                updateCombinedAppList()
            }
            if (flag == Constants.FLAG_LAUNCH_APP) {
                viewModel.hiddenApps.observe(viewLifecycleOwner) {
                    // getHiddenApps() publica null al recargar: se conserva la lista previa para
                    // que las apps ocultas dentro de carpetas no parpadeen.
                    if (it == null) return@observe
                    currentHiddenApps = it
                    // También en la raíz: el corpus de búsqueda resuelve apps ocultas en carpetas
                    updateCombinedAppList()
                }
                viewModel.privateSpaceRows.observe(viewLifecycleOwner) {
                    updateCombinedAppList()
                }
            }
        }
    }

    private fun updateCombinedAppList(resetScroll: Boolean = false) {
        val apps = currentAppList ?: return
        val psRows = if (flag == Constants.FLAG_LAUNCH_APP)
            viewModel.privateSpaceRows.value.orEmpty() else emptyList()
        val extraApps = psRows.filter { it !is AppModel.PrivateSpaceHeader }
        // Dentro de una carpeta se resuelven también las apps ocultas en la vista principal
        val resolveApps = if (folderController.isInsideFolder) apps + currentHiddenApps else apps
        val combined = folderController.visibleItems(resolveApps, extraApps, flag)
        // La búsqueda abarca las carpetas del nivel actual y todas sus subcarpetas
        adapter.searchCorpus = folderController.searchItems(
            visible = combined,
            resolveApps = apps + currentHiddenApps,
            extraApps = extraApps,
            flag = flag,
        )

        // El espacio privado solo se muestra en la raíz, no dentro de una carpeta
        if (flag == Constants.FLAG_LAUNCH_APP && !folderController.isInsideFolder && psRows.isNotEmpty()) {
            combined.addAll(psRows)
        }

        if (resetScroll) {
            // La navegación entre carpetas limpia la búsqueda: basta con una entrega y se
            // desplaza cuando la nueva lista ya está comprometida.
            adapter.setAppList(combined, Runnable { scrollListToTop() })
        } else {
            adapter.setAppList(combined)
        }
    }

    private fun registerFolderBackCallback() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (folderController.goUp()) {
                    onFolderChanged(resetScroll = true)
                } else {
                    isEnabled = false
                    closeDrawer()
                }
            }
        }
        callback.isEnabled = folderController.canHandleBack()
        folderBackCallback = callback
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
    }

    private fun onFolderChanged(resetScroll: Boolean = false) {
        val insideFolder = folderController.isInsideFolder
        adapter.folderContext = insideFolder
        adapter.cancelAutoLaunch()
        // Evita filtrar con la lista anterior mientras se limpia la búsqueda
        if (binding.search.query.isNotEmpty()) {
            suppressQueryFilter = true
            binding.search.setQuery("", false)
            suppressQueryFilter = false
        }
        showCalculation(null)
        // Sincroniza DrawerSearch.query y cancela cualquier auto-launch pendiente
        adapter.onQueryChanged("", false)
        if (insideFolder) ensureHiddenAppsLoaded()
        updateSearchHint()
        folderBackCallback?.isEnabled = folderController.canHandleBack()
        updateCombinedAppList(resetScroll)
        if (resetScroll) {
            binding.search.showKeyboard(shouldAutoShowKeyboard())
        } else if (insideFolder) {
            binding.search.hideKeyboard()
        }
    }

    /** El teclado automático dentro de carpetas requiere además la preferencia específica. */
    private fun shouldAutoShowKeyboard(): Boolean =
        prefs.autoShowKeyboard &&
                (!folderController.isInsideFolder || folderController.showKeyboardInFolders)

    private fun scrollListToTop() {
        if (_binding == null) return
        binding.recyclerView.stopScroll()
        linearLayoutManager.scrollToPositionWithOffset(0, 0)
        // La lista se actualiza de forma asíncrona: se repite en el siguiente frame
        binding.recyclerView.post {
            if (_binding != null) linearLayoutManager.scrollToPositionWithOffset(0, 0)
        }
    }

    /** Carga las apps ocultas una sola vez, para resolver el contenido de las carpetas. */
    private fun ensureHiddenAppsLoaded() {
        if (hiddenAppsRequested) return
        hiddenAppsRequested = true
        if (viewModel.hiddenApps.value == null) viewModel.getHiddenApps()
    }

    private fun restorePickerFolder() {
        val entry = findNavController().currentBackStackEntry ?: return
        val folderId = entry.savedStateHandle.get<String>(FOLDER_PICKER_RESULT) ?: return
        entry.savedStateHandle.remove<String>(FOLDER_PICKER_RESULT)
        folderController.openPathTo(folderId)
    }

    private fun openFolderPicker(appModel: AppModel) {
        val itemId = itemIdOf(appModel) ?: return
        val args = bundleOf(ARG_PICKER_ITEM_ID to itemId)
        folderController.currentFolderId?.let { args.putString(ARG_PICKER_CURRENT_FOLDER, it) }
        findNavController().navigate(
            R.id.action_appListFragment_to_folderPickerFragment,
            args,
        )
    }

    private fun updateSearchHint() {
        binding.searchRow.visibility = View.VISIBLE
        val folderName = folderController.currentFolderName()
        if (folderName.isNullOrBlank()) {
            binding.folderPath.visibility = View.GONE
        } else {
            binding.folderPath.text = folderName
            binding.folderPath.visibility = View.VISIBLE
        }
        binding.search.queryHint = defaultQueryHint ?: ""
    }

    private fun initClickListeners() {
        binding.appRename.setOnClickListener {
            val name = binding.search.query.toString().trim()
            if (name.isEmpty()) {
                requireContext().showToast(getString(R.string.type_a_new_app_name_first))
                binding.search.showKeyboard()
                return@setOnClickListener
            }

            // Un hueco con una carpeta muestra el nombre de esta: se renombra la propia carpeta
            val folderId = if (flag in Constants.FLAG_SET_HOME_APP_1..Constants.FLAG_SET_HOME_APP_8)
                prefs.getAppPackage(flag) else ""
            if (isFolderMarker(folderId) && !folderController.renameFolder(folderId, name)) {
                requireContext().showToast(getString(R.string.folder_name_exists))
                return@setOnClickListener
            }

            when (flag) {
                Constants.FLAG_SET_HOME_APP_1 -> prefs.appName1 = name
                Constants.FLAG_SET_HOME_APP_2 -> prefs.appName2 = name
                Constants.FLAG_SET_HOME_APP_3 -> prefs.appName3 = name
                Constants.FLAG_SET_HOME_APP_4 -> prefs.appName4 = name
                Constants.FLAG_SET_HOME_APP_5 -> prefs.appName5 = name
                Constants.FLAG_SET_HOME_APP_6 -> prefs.appName6 = name
                Constants.FLAG_SET_HOME_APP_7 -> prefs.appName7 = name
                Constants.FLAG_SET_HOME_APP_8 -> prefs.appName8 = name
            }
            closeDrawer()
        }
    }

    private fun getRecyclerViewOnScrollListener(): RecyclerView.OnScrollListener {
        return object : RecyclerView.OnScrollListener() {

            var onTop = false

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (recyclerView.findFocus()?.id == R.id.etAppRename) return
                when (newState) {

                    RecyclerView.SCROLL_STATE_DRAGGING -> {
                        onTop = !recyclerView.canScrollVertically(-1)
                        if (onTop)
                            binding.search.hideKeyboard()
                    }

                    RecyclerView.SCROLL_STATE_IDLE -> {
                        if (!recyclerView.canScrollVertically(1))
                            binding.search.hideKeyboard()
                        else if (!recyclerView.canScrollVertically(-1))
                            if (!onTop && isRemoving.not())
                                binding.search.showKeyboard(shouldAutoShowKeyboard())
                    }
                }
            }
        }
    }

    private fun checkMessageAndExit() {
        if (!closeDrawer()) return
        if (flag == Constants.FLAG_LAUNCH_APP)
            viewModel.checkForMessages.call()
    }

    // Pops only the drawer. A plain popBackStack() from a late overscroll frame could pop the
    // home screen too, leaving a drawer that auto-launch and back can't close (#766)
    private fun closeDrawer() = findNavController().popBackStack(R.id.appListFragment, true)

    override fun onStart() {
        super.onStart()
        cachedIsCjkKeyboard = null
        restorePickerFolder()
        folderController.reload()
        adapter.folderContext = folderController.isInsideFolder
        updateSearchHint()
        folderBackCallback?.isEnabled = folderController.canHandleBack()
        updateCombinedAppList()
        if (folderController.isInsideFolder) ensureHiddenAppsLoaded()
        if (includeHiddenApps) viewModel.getAppList(includeHiddenApps = true)
        binding.search.showKeyboard(shouldAutoShowKeyboard())
    }

    override fun onPause() {
        adapter.cancelAutoLaunch()
        super.onPause()
    }

    override fun onStop() {
        binding.search.hideKeyboard()
        super.onStop()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        folderBackCallback?.isEnabled = false
        folderBackCallback = null
        searchTextView = null
        _binding = null
    }
}
