package app.olauncher.folders

import android.content.Context
import android.content.DialogInterface.BUTTON_POSITIVE
import android.view.inputmethod.EditorInfo
import app.olauncher.R
import app.olauncher.databinding.DialogFolderNameBinding
import app.olauncher.helper.OlDialog
import app.olauncher.helper.createDialog
import app.olauncher.helper.showKeyboard
import app.olauncher.helper.showToast

/**
 * Diálogo para pedir el nombre de una carpeta. No se cierra con un nombre vacío. Quien lo muestra
 * debe cerrarlo al destruir su vista.
 */
fun showFolderNameDialog(
    context: Context,
    initialName: String = "",
    onConfirm: (name: String) -> Unit,
): OlDialog {
    val dialog = context.createDialog(R.string.new_folder, R.string.create)
    val editText = DialogFolderNameBinding.inflate(dialog.layoutInflater).root
    editText.setText(initialName)
    editText.setSelectAllOnFocus(true)
    dialog.setView(editText)
    dialog.showRespectingStatusBar()

    // Los botones nativos cierran siempre el diálogo: se sustituye el listener tras mostrarlo para
    // que un nombre vacío no lo cierre.
    val create = dialog.getButton(BUTTON_POSITIVE)
    create.setOnClickListener {
        val name = editText.text.toString().trim()
        if (name.isEmpty()) {
            context.showToast(context.getString(R.string.folder_name_required))
            return@setOnClickListener
        }
        onConfirm(name)
        dialog.dismiss()
    }
    editText.setOnEditorActionListener { _, actionId, _ ->
        if (actionId == EditorInfo.IME_ACTION_DONE) {
            create.performClick()
            true
        } else false
    }
    editText.showKeyboard()
    return dialog
}
