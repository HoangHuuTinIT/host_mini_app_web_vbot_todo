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
class MiniAppActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var webAppInterface: WebAppInterface

    private var currentLang = "vi"
    private var currentTheme = "light"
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

        webAppInterface = WebAppInterface(this)
        webAppInterface.setAuthData(
            uid = "77b7675d29d74cafa23771e46881db7c",
            sessionId = "20260104171630846779cff1945699d50bb87443bfe77",
            projectCode = "PR202511170947436134",
            accessToken="YhX3m-xef8mfsk0if0zD9HHPA7xJjaA9lxT2n-hyHneD7hMNhc2ERL10JoKZdvxL7ps6sTpz-fK0LPyqmt7ofGp2bVOf3cS8_sEtU4aVkmQ_xVH1XGyYdWOfrQ5o28LylvqHlT_0ov0fsgz02y2N9f5SUqNEpg4_b4olfa6EzJVc5cH7fvnfxmhEATFVU8Yh_f6AB_waI4LM_1nbgjWsdwqbL4ZGzRa0ipK8DVmN8ugiOSIvIiS5_Pw4hAey6ijM8ErFBouSBwWw30LPhQ93H-ZYCVORAq_kBFr3XYLebIwEjgb_kUxLE8plbY4zW04BliRBVyPUjw_17673b5b3KmaxNlz4wJ3rfqPFidMxn0H2KWgOlLbi1mHx7E91htVLhK-CXzbYOXC7ncpv-M8QXzH7GQKAinXC27Z2bmtYpecuko_yniTdcsMcAELR-jtT1yXQnEaR1BGizvKYEXQYN2c35q75kXhFlbBYwHvi5O0qC6tBDryiON1qXT1bJCMyYxeaGyRRIEwOUy1hd0mQqeRjpC1XxCIzIKppUaaJzF4"
        )
        webView.addJavascriptInterface(webAppInterface, "Android")

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: android.webkit.WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString() ?: return false

                // Cho phép load URL nội bộ (file:///)
                if (url.startsWith("file:///android_asset/")) {
                    return false // Để WebView xử lý
                }

                // Mở link bên ngoài bằng browser mặc định
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    startActivity(intent)
                    return true // Đã xử lý, WebView không cần load
                }

                return false
            }
        }

        loadMiniApp()
    }

    private fun loadMiniApp() {
        val baseUrl = "file:///android_asset/dist/index.html"
        val urlWithParams = "$baseUrl?lang=$currentLang&theme=$currentTheme"
        webView.loadUrl(urlWithParams)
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
            webView.evaluateJavascript(
                "window.onSystemThemeChange && window.onSystemThemeChange('$newTheme')",
                null
            )
        }
    }
}