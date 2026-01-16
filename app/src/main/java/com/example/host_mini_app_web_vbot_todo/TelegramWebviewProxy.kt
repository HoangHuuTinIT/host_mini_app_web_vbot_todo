package com.example.host_mini_app_web_vbot_todo

import android.webkit.JavascriptInterface
import androidx.core.view.WindowInsetsCompat.Type
import org.json.JSONObject

class TelegramWebviewProxy (private val context: android.content.Context ){
    @JavascriptInterface
    fun postEvent(eventType: String,eventData:String){
        val data = JSONObject(eventData)
        when(eventType){
            "web_app_close"->{
                (context as? MiniAppActivity)?.runOnUiThread {
                    (context as? MiniAppActivity)?.finish()
                }
            }
        }
    }
}