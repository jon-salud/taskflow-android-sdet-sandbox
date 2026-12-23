package com.taskflow.mobile.ui

import android.annotation.SuppressLint
import android.text.TextUtils
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ReportWebViewScreen(
    sessionId: String,
    slowWebView: Boolean
) {
    val delayMs = if (slowWebView) 2000 else 50
    val safeSession = TextUtils.htmlEncode(sessionId)
    val html = """
        <!doctype html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width,initial-scale=1">
          <style>
            body { font-family: system-ui, -apple-system, sans-serif; background: #F4F4F0; color: #141412; margin: 0; padding: 16px; }
            .card { background: #FFFFFF; border: 1px solid #E2E2DA; border-radius: 14px; padding: 18px; }
            h3 { margin: 0 0 8px 0; font-size: 18px; }
            p { margin: 6px 0; color: #64645C; font-size: 14px; }
            #report-status { color: #141412; font-weight: 600; margin: 12px 0 16px 0; }
            button { background: #006A0D; color: #FFFFFF; border: 0; border-radius: 10px; padding: 12px 16px; font-size: 14px; font-weight: 600; width: 100%; }
          </style>
        </head>
        <body>
          <div class="card">
            <h3>TaskFlow Billing &amp; Sync Report</h3>
            <p id="tenant-id">Session: $safeSession</p>
            <p id="report-status">Loading report...</p>
            <button id="export-csv-btn" onclick="document.getElementById('report-status').textContent='Exported CSV'">Export Report</button>
          </div>
          <script>
            setTimeout(function() {
              document.getElementById('report-status').textContent = 'Ready: 3 active tasks';
            }, $delayMs);
          </script>
        </body>
        </html>
    """.trimIndent()

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                contentDescription = "hybrid-webview"
                settings.javaScriptEnabled = true
                webViewClient = WebViewClient()
                loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            webView.contentDescription = "hybrid-webview"
        },
        modifier = Modifier
            .fillMaxSize()
            .testTag("hybrid-webview")
    )
}
