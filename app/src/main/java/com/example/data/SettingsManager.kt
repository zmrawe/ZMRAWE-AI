package com.example.data

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("zmrawe_settings", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PROVIDER = "selected_provider"
        private const val KEY_MODEL = "selected_model"
        private const val KEY_LANGUAGE = "selected_language"
        
        const val PROVIDER_GEMINI = "Gemini"
        const val PROVIDER_OPENAI = "OpenAI"

        // Keeping old constants for back-compatibility
        const val MODEL_GEMINI_FLASH = "gemini-3.5-flash"
        const val MODEL_GEMINI_PRO = "gemini-3.1-pro-preview"
        const val MODEL_GPT_4O_MINI = "gpt-4o-mini"
        const val MODEL_GPT_4O = "gpt-4o"
        const val MODEL_GPT_3_5 = "gpt-3.5-turbo"

        // New defaults
        const val MODEL_GEMINI_DEFAULT = "gemini-2.5-flash"
        const val MODEL_GPT_DEFAULT = "gpt-4o-mini"

        val geminiModels = listOf(
            ModelDefinition("gemini-2.5-flash", "Gemini 2.5 Flash ✨", "الجيل الأحدث فائق السرعة والأداء للإنتاجية", "Next-gen ultra-fast high performance model for general tasks", "bolt"),
            ModelDefinition("gemini-2.5-pro", "Gemini 2.5 Pro 🧠", "الأقوى للذكاء المعقد والتحليل البرمجي والعميق", "The most powerful model for complex logic, math, and coding", "brain"),
            ModelDefinition("gemini-2.0-flash", "Gemini 2.0 Flash ⚡", "سريع وممتاز للمحادثات السريعة والاستجابة", "Fast and excellent for real-time natural conversations", "star"),
            ModelDefinition("gemini-2.0-flash-lite", "Gemini 2.0 Flash Lite ☁️", "خفيف ومثالي للمهام البسيطة والسريعة جداً", "Lightweight, perfect for quick simple tasks with low latency", "sparkle"),
            ModelDefinition("gemini-1.5-flash", "Gemini 1.5 Flash 🌌", "الأكثر استقراراً للأحجام الضخمة والملفات", "Most stable model with massive context window size", "stable"),
            ModelDefinition("gemini-1.5-pro", "Gemini 1.5 Pro 🎭", "ممتاز جداً للفهم السياقي المتقدم والمطول", "Highly capable in advanced long-context reasoning", "premium"),
            ModelDefinition("gemini-3.5-flash", "Gemini 3.5 Flash (Experimental) 🚀", "النموذج التجريبي المستقبلي فائق الدقة المحدث", "Future experimental highly precise preview model", "experimental"),
            ModelDefinition("gemini-3.1-pro-preview", "Gemini 3.1 Pro (Preview) 🧪", "نسخة المعاينة البرمجية المتقدمة لـ Pro", "Advanced developer preview version of Pro", "preview")
        )

        val openAiModels = listOf(
            ModelDefinition("gpt-4o-mini", "GPT-4o Mini 🌟", "الأسرع والأوفر والأعلى كفاءة لرسائل المحادثة", "The fastest, most cost-effective and efficient model", "sparkle"),
            ModelDefinition("gpt-4o", "GPT-4o 🏆", "النموذج الرائد المتميز في التحليل والفهم والمخرجات", "The flagship omni intelligence model, extremely capable", "premium"),
            ModelDefinition("o3-mini", "o3-mini ⚡", "أحدث نموذج استدلال سريع ومطور للمنطق والبرمجة", "The latest reasoning model optimized for speed, math and coding", "bolt"),
            ModelDefinition("o1-mini", "o1-mini 🧠", "نموذج الاستدلال المتخصص في البرمجة والمنطق الهندسي", "Reasoning model specializing in technical and math queries", "brain"),
            ModelDefinition("o1-preview", "o1-preview 🔍", "نموذج تفكير واستدلال عميق ومدروس للمسائل المعقدة", "Deep reasoning model for reasoning on very hard cognitive queries", "microscope"),
            ModelDefinition("gpt-4-turbo", "GPT-4 Turbo 🛡️", "دعم متميز وقوي وحلول برمجية فائقة الاستقرار", "Highly capable stable version of GPT-4 with large knowledge", "shield"),
            ModelDefinition("gpt-3.5-turbo", "GPT-3.5 Turbo ⚙️", "النموذج الكلاسيكي السريع والأكثر استقراراً وتجربة", "The fast, classic, and highly stable standard model", "settings")
        )
    }

    var selectedProvider: String
        get() = prefs.getString(KEY_PROVIDER, PROVIDER_GEMINI) ?: PROVIDER_GEMINI
        set(value) = prefs.edit().putString(KEY_PROVIDER, value).apply()

    var selectedModel: String
        get() = prefs.getString(KEY_MODEL, MODEL_GEMINI_DEFAULT) ?: MODEL_GEMINI_DEFAULT
        set(value) = prefs.edit().putString(KEY_MODEL, value).apply()

    var selectedLanguage: String
        get() = prefs.getString(KEY_LANGUAGE, LanguageManager.AppLanguage.AUTO.code) ?: LanguageManager.AppLanguage.AUTO.code
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    /**
     * Resets to default models if the provider changes
     */
    fun selectProviderAndAutoModel(provider: String) {
        selectedProvider = provider
        if (provider == PROVIDER_GEMINI) {
            selectedModel = MODEL_GEMINI_DEFAULT
        } else {
            selectedModel = MODEL_GPT_DEFAULT
        }
    }
}

data class ModelDefinition(
    val id: String,
    val name: String,
    val descAr: String,
    val descEn: String,
    val iconType: String
)
