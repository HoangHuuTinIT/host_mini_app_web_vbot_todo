package com.example.host_mini_app_web_vbot_todo
import android.webkit.JavascriptInterface
import org.json.JSONObject
class WebAppInterface(private val context: android.content.Context) {
    private var uid = "87d90802634146e29721476337bce64b"
    private var sessionId = ""
    private var projectCode = "PR202511211001129372"
    private var accessToken ="-a2MlExh3X108fGsoiKjUU_TPhMZskUVrToKz958DfmVnkqyfP1PmWW_c1Rsy90__-EqJ5_pz6F2NYKQogTUwM4cMAsE86GxkdpnqzSRqaB7N2V4xs-FOeWDloruGTzwFwar0a26WdddMWGWTTxc2pgjRhNad54KID7eElsaUEKfb43uke0r31y1IiRXK_jfwliUjmjLQ4qWK6ZsIlRX1N5wl8HIS5jCfmsCUu8ZJEyQUKrFk6Rz8sIJHS7fFcbYIqrTIorMxYhOpgR7o9yC8wT3WopzESdgbwTsajQNHUI-kXeuO2-muJKDN81yN3FRaHpTG65UoAot5IDEpEa576ULdgiL0UoLiH3btjdPQHI530s9AyLJMptAA4bdJAK4gqBqlQHWJvuN8RgHOgHsyrBdiei0cpZbFnnkeKFRYroDtZ63tnGmImcEEzgoSqnlI4DvffNkoDj3X3kBxMlSGyx6MrwTY9Jq_fONB3LWfFEHUb4EJjykNnc0lefdIv33ICo"
    fun setAuthData(uid: String, sessionId: String, projectCode: String, accessToken: String) {
        this.uid = uid
        this.sessionId = sessionId
        this.projectCode = projectCode
        this.accessToken = accessToken
    }

    @JavascriptInterface
    fun getAuthInfo(): String {
        android.util.Log.d("WebAppInterface", "getAuthInfo() called!")
        return JSONObject().apply {
            put("uid", uid)
            put("session_id", sessionId)
            put("projectCode", projectCode)
            put("access_token", accessToken)
        }.toString()
    }
    @JavascriptInterface
    fun closeMiniApp() {
        android.util.Log.d("WebAppInterface", "closeMiniApp() called!")
        // Post to main thread to finish activity
        (context as? MiniAppActivity)?.runOnUiThread {
            (context as? MiniAppActivity)?.finish()
        }
    }
}