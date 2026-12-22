package com.dan.perspective

import android.content.Context
import androidx.appcompat.app.AlertDialog
import com.dan.perspective.databinding.BusyDialogBinding

class BusyDialog(context: Context, title: String) {
    private val binding = BusyDialogBinding.inflate(android.view.LayoutInflater.from(context))
    private val dialog = AlertDialog.Builder(context)
        .setView(binding.root)
        .setCancelable(false)
        .create()

    init {
        binding.title.text = title
    }

    fun show() = dialog.show()

    fun dismiss() = dialog.dismiss()
}
