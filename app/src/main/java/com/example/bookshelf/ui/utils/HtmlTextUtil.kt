package com.example.bookshelf.ui.utils

import android.os.Build
import android.text.Html
import androidx.compose.runtime.Composable

@Composable
fun htmlToAnnotatedString(htmlString: String): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        Html.fromHtml(htmlString, Html.FROM_HTML_MODE_COMPACT).toString()
    } else {
        @Suppress("DEPRECATION")
        Html.fromHtml(htmlString).toString()
    }
}