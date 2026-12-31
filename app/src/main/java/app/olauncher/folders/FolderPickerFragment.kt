package app.olauncher.folders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.widget.SearchView
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import app.olauncher.R
import app.olauncher.databinding.FragmentAppDrawerBinding
import app.olauncher.helper.OlDialog
import app.olauncher.helper.appLabelMatches
import app.olauncher.helper.hideKeyboard
import app.olauncher.helper.showToast
import app.olauncher.ui.BaseFragment

/**
 * Pantalla de selección de carpeta, con la misma presentación que el App Drawer.
 * Muestra las rutas completas (p. ej. `Trabajo/Proyectos`) y «New folder» al final.
 */
class FolderPickerFragment : BaseFragment() {

    private var _binding: FragmentAppDrawerBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: FolderRepository
    private lateinit var adapter: FolderPickerAdapter
    private lateinit var itemId: String
    private var currentFolderId: String? = null
    private var showMoveToRoot = false
    private var destinations: List<FolderDestination> = emptyList()
    private var dialog: OlDialog? = null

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
        repository = FolderRepository(requireContext())

        itemId = arguments?.getString(ARG_PICKER_ITEM_ID) ?: run {
            findNavController().popBackStack()
            return
        }
        currentFolderId = arguments?.getString(ARG_PICKER_CURRENT_FOLDER)
        showMoveToRoot = repository.isNestedFolder(itemId)
        addKeepCheckBox()

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() = finishAndRestore()
            },
        )

        adapter = FolderPickerAdapter(
            onFolderClick = { addToFolder(it.id) },
            onMoveToRootClick = { moveToRoot() },
            onNewFolderClick = { showNewFolderDialog() },
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        binding.recyclerView.itemAnimator = null
        binding.search.queryHint = getString(R.string.add_to_folder)
        binding.search.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                binding.search.hideKeyboard()
                return true
            }

            override fun onQueryTextChange(newText: String): Boolean {
                applyFilter(newText)
                return true
            }
        })

        loadDestinations()
    }

    /**
     * «Conservar también en esta carpeta», solo para apps y pinned-shortcuts que son hijos directos
     * de la carpeta abierta: las carpetas siempre se mueven.
     */
    private fun addKeepCheckBox() {
        val folderId = currentFolderId ?: return
        if (isFolderMarker(itemId) || folderId !in repository.containingFolders(itemId)) return
        val root = binding.root as ViewGroup
        val checkBox = layoutInflater.inflate(R.layout.folder_picker_keep, root, false)
        root.addView(checkBox, root.indexOfChild(binding.folderPath) + 1)
    }

    /** Carpeta de la que quitar el elemento: `null` si no hay casilla o está marcada. */
    private fun folderToLeave(): String? {
        val keep = binding.root.findViewById<CheckBox>(R.id.keepInCurrentFolder)
        return currentFolderId.takeIf { keep?.isChecked == false }
    }

    private fun loadDestinations() {
        destinations = repository.destinationsFor(itemId)
        applyFilter(binding.search.query.toString())
    }

    private fun applyFilter(query: String) {
        val filtered = if (query.isBlank()) destinations
        else destinations.filter { appLabelMatches(it.path, query) }
        adapter.submitDestinations(filtered, showMoveToRoot)
    }

    private fun addToFolder(folderId: String) {
        handleResult(repository.addItemToFolder(folderId, itemId, folderToLeave()))
    }

    private fun moveToRoot() {
        when (repository.moveFolderToRoot(itemId)) {
            FolderStore.MoveResult.NAME_CONFLICT -> {
                requireContext().showToast(getString(R.string.folder_name_exists))
                loadDestinations()
            }

            FolderStore.MoveResult.FOLDER_NOT_FOUND -> {
                requireContext().showToast(getString(R.string.folder_move_failed))
                loadDestinations()
            }

            else -> finishAndRestore()
        }
    }

    private fun showNewFolderDialog() {
        val fromFolderId = folderToLeave()
        dialog = showFolderNameDialog(requireContext()) { name ->
            handleResult(repository.createRootFolderAndAddItem(name, itemId, fromFolderId))
        }
    }

    private fun handleResult(result: FolderStore.AddResult) {
        when (result) {
            FolderStore.AddResult.NAME_CONFLICT -> {
                requireContext().showToast(getString(R.string.folder_name_exists))
                loadDestinations()
            }

            FolderStore.AddResult.WOULD_CREATE_CYCLE,
            FolderStore.AddResult.FOLDER_NOT_FOUND -> {
                requireContext().showToast(getString(R.string.folder_move_failed))
                loadDestinations()
            }

            else -> finishAndRestore()
        }
    }

    private fun finishAndRestore() {
        val previous = findNavController().previousBackStackEntry
        val folderId = currentFolderId
        if (folderId != null) previous?.savedStateHandle?.set(FOLDER_PICKER_RESULT, folderId)
        else previous?.savedStateHandle?.remove<String>(FOLDER_PICKER_RESULT)
        findNavController().popBackStack()
    }

    override fun onStop() {
        binding.search.hideKeyboard()
        super.onStop()
    }

    override fun onDestroyView() {
        dialog?.dismiss()
        dialog = null
        super.onDestroyView()
        _binding = null
    }
}
