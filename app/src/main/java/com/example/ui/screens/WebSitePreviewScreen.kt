package com.example.ui.screens

import android.content.Intent
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.components.GoldOutlineButton
import com.example.ui.theme.HeritageGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmCream

@Composable
fun WebSitePreviewScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val htmlSource = remember {
        runCatching {
            context.assets.open("african_one_101_site.html").bufferedReader().use { it.readText() }
        }.getOrDefault("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = HeritageGold)
            }
            Text(
                "African One 101 — Web Site Preview",
                style = MaterialTheme.typography.titleMedium,
                color = WarmCream,
                modifier = Modifier.weight(1f)
            )
            GoldOutlineButton(
                text = "Export HTML",
                onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/html"
                        putExtra(Intent.EXTRA_SUBJECT, "african_one_101_site.html")
                        putExtra(Intent.EXTRA_TEXT, htmlSource)
                    }
                    context.startActivity(Intent.createChooser(share, "Export African One 101 Site HTML"))
                },
                leadingIcon = Icons.Filled.Share
            )
        }
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    webViewClient = WebViewClient()
                    loadUrl("file:///android_asset/african_one_101_site.html")
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
