package com.deenislam.app.ui.components

import android.content.Context
import android.content.Intent

/** Opens the Android share sheet with plain text. */
fun shareText(context: Context, text: String, chooserTitle: String = "শেয়ার করুন") {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, chooserTitle))
}
