package com.example.host_mini_app_web_vbot_todo
import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.postDelayed
import org.json.JSONObject

class MiniAppActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var telegramWebviewProxy: TelegramWebviewProxy
    private var currentLang = "vi"
    private var currentTheme = "auto"
    private var uid ="77b7675d29d74cafa23771e46881db7c"
    private var sessionId="20260104171630846779cff1945699d50bb87443bfe77"
    private var projectCode= "PR202511170947436134"
    private var accessToken="QidrCQFz9QG5voOjuFz_7H_Ncsi8039Vi61dHOQmYM36ObF5nbaBtRyBIwIsDdwQ4pC37giki15KjssiysDExYhCVvCxyWxk2w6H0vLaEOhNJWM_S_JV0isdRCQEaqgGb3a9_WVqFpKaV6_OvkrmeB8Tf9DrEAYbT3qf3OUeEL6e_REL6g8k9tOLBXe6rH7W4EeHE3bgQbDBgktKXUjmBAfk-qss-hlf6wPmbOZI1onpM2KbPTo2VZrIcDGwNK7lzzChyj8Le0paJhFx9sxODA19jJB96AotDwwxArf-XWY3jdgKIcYX5rhEeQLv0q2TmvNlRa1sAEW2U5B3N-7WuxBnJBhau4X2S0QSGI7m-UL-QXtBcP-uiHyBpQelayjyNzxBQbdgr4pyRGeyhCEYI_oVBTcLuuIJxw1HjLpqU5mUMoZKOkjJk8B0Z6ZJ5rnltMFZ1AP_-76uBTBbS1HGErwvx7W0rRkTjJDMGht5cfpUg-zy3UPWHs9ycMKNDGjpUN_StO0sLRSol0qcdzJ_9QuKdrcxRB8-tjHa4A08Uw0"
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mini_app)


        webView = findViewById(R.id.webView)
        setupWebView()
    }
    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowFileAccessFromFileURLs = true
            allowUniversalAccessFromFileURLs = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }
        telegramWebviewProxy = TelegramWebviewProxy(this)

        webView.addJavascriptInterface(telegramWebviewProxy, "TelegramWebviewProxy")

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: android.webkit.WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString() ?: return false
                if (url.startsWith("file:///android_asset/")) {
                    return false
                }

                if (url.startsWith("http://") || url.startsWith("https://")) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    startActivity(intent)
                    return true
                }

                return false
            }
        }

        loadMiniApp()
    }

    private fun loadMiniApp() {
        val baseUrl = "file:///android_asset/dist/index.html"
        webView.loadUrl(baseUrl)
        webView.postDelayed({
            sendInitDataToMiniApp()
        },1000)
    }
    private fun sendInitDataToMiniApp(){
        val authData = JSONObject().apply {
            put("uid", uid)
            put("session_id",sessionId)
            put("projectCode",projectCode)
            put("access_token",accessToken)
        }
        val jsCode = """
        window.Telegram.WebView.receiveEvent('init_data', {
            auth: ${authData},
            language: '$currentLang',
            theme: '$currentTheme'
        });
    """
        webView.evaluateJavascript(jsCode,null)
    }


    fun onLanguageChanged(newLang: String) {
        currentLang = newLang
        loadMiniApp()
    }


    fun onThemeChanged(newTheme: String) {
        currentTheme = newTheme
        loadMiniApp()
    }
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)

        val currentNightMode = newConfig.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val isDark = currentNightMode == Configuration.UI_MODE_NIGHT_YES

        if (currentTheme == "auto") {
            val newTheme = if (isDark) "dark" else "light"
            val jsCode="""window.Telegram.WebView.receiveEvent('theme_changed', {theme: '$newTheme'});"""
            webView.evaluateJavascript(jsCode,null)
        }
    }
}