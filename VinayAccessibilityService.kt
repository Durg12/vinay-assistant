package com.vinay.assistant

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.accessibility.AccessibilityEvent

// HINT: यह सर्विस यूज़र के आदेश पर ऐप्स खोलने, YouTube पर गाना चलाने, स्क्रीन पढ़ने और फोन लॉक करने का काम करती है
class VinayAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // HINT: Google AI Studio यहाँ YouTube सर्च बॉक्स पर क्लिक और स्क्रीन टेक्स्ट पढ़ने का नियम-आधारित लॉजिक जोड़ेगा
    }

    override fun onInterrupt() {
        // HINT: सर्विस रुकने पर कोई सुरक्षित सफाई यहाँ होती है
    }

    // HINT: "मोबाइल लॉक कर दो" बोलने पर फोन लॉक करने का फ़ंक्शन (अनलॉक Android OS में प्रतिबंधित है)
    fun lockPhoneNow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
        }
    }

    // HINT: YouTube में गाना सर्च करने और प्ले करने का फ़ंक्शन
    fun searchAndPlayYouTube(songName: String) {
        val query = Uri.encode(songName)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$query"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        // HINT: गाना प्ले होने के बाद Sherpa-ONNX TTS बोलेगा: "Boss, मैंने यह गाना open कर दिया हूँ।"
    }
}
