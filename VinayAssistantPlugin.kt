package com.vinay.assistant

import android.content.Intent
import android.net.ConnectivityManager
import android.provider.Settings
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin

// HINT: यह मुख्य Kotlin ब्रिज है जो HTML/JS को Android के असली फीचर्स (फिंगरप्रिंट, नेट जांच, कॉल, फोल्डर) से जोड़ता है
@CapacitorPlugin(name = "VinayAssistant")
class VinayAssistantPlugin : Plugin() {

    // HINT: वॉइस प्रोफ़ाइल बदलने से पहले फोन का फिंगरप्रिंट मांगने का फ़ंक्शन
    @PluginMethod
    fun verifyFingerprint(call: PluginCall) {
        val activity = activity ?: return call.reject("Activity unavailable")
        val executor = ContextCompat.getMainExecutor(activity)

        activity.runOnUiThread {
            val prompt = BiometricPrompt(activity, executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        val ret = JSObject()
                        ret.put("verified", true)
                        call.resolve(ret)
                    }
                    override fun onAuthenticationError(code: Int, errString: CharSequence) {
                        call.reject(errString.toString())
                    }
                })

            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle("बॉस सुरक्षा सत्यापन")
                .setSubtitle("वॉइस सेटिंग्स बदलने के लिए फिंगरप्रिंट लगाएं")
                .setNegativeButtonText("रद्द करें")
                .build()

            prompt.authenticate(info)
        }
    }

    // HINT: मोबाइल डेटा और Wi-Fi चालू है या बंद, यह जांचने और Settings Panel खोलने का फ़ंक्शन
    @PluginMethod
    fun checkAndOpenInternetPanel(call: PluginCall) {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val isOnline = cm?.activeNetwork != null

        // HINT: Android 10+ में सीधे Wi-Fi ऑन/ऑफ की जगह आधिकारिक Settings.Panel खोलना सुरक्षित है
        val panelIntent = Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        panelIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(panelIntent)

        val ret = JSObject()
        ret.put("isOnline", isOnline)
        call.resolve(ret)
    }

    // HINT: वेब रिसर्च सेव करने के लिए यूज़र से सुरक्षित SAF फोल्डर चुनवाने का फ़ंक्शन
    @PluginMethod
    fun pickResearchFolder(call: PluginCall) {
        // Google AI Studio: यहाँ ActivityResultLauncher से ACTION_OPEN_DOCUMENT_TREE जोड़ें
        val ret = JSObject()
        ret.put("uri", "content://com.android.externalstorage.documents/tree/primary%3AVinayResearch")
        call.resolve(ret)
    }

    // HINT: वॉइस सुनने के लिए ForegroundService को सिग्नल भेजना
    @PluginMethod
    fun startListening(call: PluginCall) {
        val intent = Intent(context, VinayForegroundService::class.java)
        intent.action = "ACTION_START_LISTENING"
        ContextCompat.startForegroundService(context, intent)
        call.resolve()
    }
}
