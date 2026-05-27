package com.example.data

import android.content.Context
import java.util.Locale

object LanguageManager {

    enum class AppLanguage(val code: String, val displayName: String, val isRtl: Boolean) {
        AUTO("auto", "تلقائي / Auto", false),
        AR("ar", "العربية", true),
        EN("en", "English", false),
        ES("es", "Español", false),
        FR("fr", "Français", false),
        DE("de", "Deutsch", false),
        ZH("zh", "中文", false),
        TR("tr", "Türkçe", false),
        RU("ru", "Русский", false)
    }

    /**
     * Translates core UI strings dynamically to keep the app highly responsive across different locales
     */
    fun getString(key: String, targetLanguage: String): String {
        val strings = translationMap[targetLanguage] ?: translationMap["en"] ?: emptyMap()
        return strings[key] ?: translationMap["en"]?.get(key) ?: key
    }

    /**
     * Resolves the actual language to use based on system settings and Locale (System language & country detection)
     */
    fun resolveLanguage(preference: String): AppLanguage {
        if (preference != "auto") {
            return AppLanguage.values().firstOrNull { it.code == preference } ?: AppLanguage.EN
        }

        // Auto-detection based on System Locale & Country Location
        val systemLocale = Locale.getDefault()
        val languageCode = systemLocale.language.lowercase()
        val countryCode = systemLocale.country.uppercase()

        // 1. Match direct languages
        val exactLanguage = AppLanguage.values().firstOrNull { it.code == languageCode && it.code != "auto" }
        if (exactLanguage != null) {
            return exactLanguage
        }

        // 2. Geography routing: If country is Middle Eastern/North African but lang was set differently
        val arabCountries = listOf("SA", "EG", "SD", "AE", "QA", "OM", "BH", "KW", "IQ", "JO", "SY", "LB", "LY", "MA", "DZ", "TN", "YE")
        if (arabCountries.contains(countryCode)) {
            return AppLanguage.AR
        }

        return AppLanguage.EN // Global default standard
    }

    private val translationMap = mapOf(
        "ar" to mapOf(
            "chat_hint" to "اكتب رسالتك لـ ZMRAWE Ai...",
            "send" to "إرسال",
            "new_chat" to "محادثة جديدة",
            "clear_chat" to "مسح المحادثة",
            "welcome_title" to "أهلاً بك في ZMRAWE Ai",
            "welcome_subtitle" to "مساعدك الشخصي والمبرمج الذكي فائق الدقة المطور بواسطة ZMRAWE. الآن يمكنك سؤال نماذج Gemini أو OpenAI GPT في أي وقت!",
            "loading" to "جاري التفكير والكتابة...",
            "copied" to "تم نسخ النص إلى الحافظة",
            "recent_chats" to "محادثاتك الأخيرة",
            "no_history" to "لا توجد سجلات بعد.",
            "active_model" to "النموذج النشط حالياً:",
            "try_prompts" to "جرب طرح الأسئلة التالية للتجربة السريعة 👇",
            "lang_selector" to "لغة التطبيق",
            "dev_credits" to "تطوير ZMRAWE © 2026"
        ),
        "en" to mapOf(
            "chat_hint" to "Type your message for ZMRAWE Ai...",
            "send" to "Send",
            "new_chat" to "New Chat",
            "clear_chat" to "Clear History",
            "welcome_title" to "Welcome to ZMRAWE Ai",
            "welcome_subtitle" to "Your personal assistant and highly precise smart programmer developed by ZMRAWE. Ask Gemini or OpenAI GPT models anytime!",
            "loading" to "Thinking and writing...",
            "copied" to "Copied to clipboard",
            "recent_chats" to "Your Recent Conversations",
            "no_history" to "No conversations yet.",
            "active_model" to "Active Model:",
            "try_prompts" to "Try asking one of the following prompts 👇",
            "lang_selector" to "App Language",
            "dev_credits" to "Developed by ZMRAWE © 2026"
        ),
        "es" to mapOf(
            "chat_hint" to "Escribe tu mensaje para ZMRAWE Ai...",
            "send" to "Enviar",
            "new_chat" to "Nuevo Chat",
            "clear_chat" to "Borrar Historial",
            "welcome_title" to "Bienvenido a ZMRAWE Ai",
            "welcome_subtitle" to "Tu asistente personal y programador inteligente hiperpreciso desarrollado por ZMRAWE. ¡Pregúntale a los modelos Gemini o GPT de OpenAI en cualquier momento!",
            "loading" to "Pensando y escribiendo...",
            "copied" to "Copiado al portapapeles",
            "recent_chats" to "Tus Conversaciones Recientes",
            "no_history" to "No hay conversaciones.",
            "active_model" to "Modelo Activo:",
            "try_prompts" to "Intenta preguntar una de las siguientes opciones 👇",
            "lang_selector" to "Idioma de la aplicación",
            "dev_credits" to "Desarrollado por ZMRAWE © 2026"
        ),
        "fr" to mapOf(
            "chat_hint" to "Écrivez votre message pour ZMRAWE Ai...",
            "send" to "Envoyer",
            "new_chat" to "Nouvelle discussion",
            "clear_chat" to "Effacer l'historique",
            "welcome_title" to "Bienvenue sur ZMRAWE Ai",
            "welcome_subtitle" to "Votre assistant personnel et programmeur intelligent ultra-précis développé par ZMRAWE. Interrogez les modèles Gemini ou OpenAI GPT à tout moment !",
            "loading" to "En train de réfléchir...",
            "copied" to "Copié dans le presse-papiers",
            "recent_chats" to "Vos Discussions Récentes",
            "no_history" to "Aucune discussion.",
            "active_model" to "Modèle Actif :",
            "try_prompts" to "Essayez de poser l'une des questions suivantes 👇",
            "lang_selector" to "Langue de l'application",
            "dev_credits" to "Développé par ZMRAWE © 2026"
        ),
        "de" to mapOf(
            "chat_hint" to "Schreibe deine Nachricht an ZMRAWE Ai...",
            "send" to "Senden",
            "new_chat" to "Neuer Chat",
            "clear_chat" to "Verlauf löschen",
            "welcome_title" to "Willkommen bei ZMRAWE Ai",
            "welcome_subtitle" to "Ihr persönlicher Assistent und hochpräziser smarter Programmierer, entwickelt von ZMRAWE. Fragen Sie jederzeit Gemini- oder OpenAI-Modelle!",
            "loading" to "Denkt nach und schreibt...",
            "copied" to "In die Zwischenablage kopiert",
            "recent_chats" to "Letzte Konversationen",
            "no_history" to "Noch keine Chats.",
            "active_model" to "Aktives Modell:",
            "try_prompts" to "Versuchen Sie, eine der folgenden Prompts zu fragen 👇",
            "lang_selector" to "App-Sprache",
            "dev_credits" to "Entwickelt von ZMRAWE © 2026"
        ),
        "zh" to mapOf(
            "chat_hint" to "给 ZMRAWE Ai 发送消息...",
            "send" to "发送",
            "new_chat" to "新建会话",
            "clear_chat" to "清除历史记录",
            "welcome_title" to "欢迎使用 ZMRAWE Ai",
            "welcome_subtitle" to "由 ZMRAWE 开发的个人超级助手和高精度智能编程师。随时体验 Gemini 与 OpenAI 卓越的模型性能！",
            "loading" to "思考并写作中...",
            "copied" to "已复制到剪贴板",
            "recent_chats" to "最近的对话",
            "no_history" to "暂无会话记录。",
            "active_model" to "当前活动模型:",
            "try_prompts" to "试着问一问以下的内容吧 👇",
            "lang_selector" to "应用语言",
            "dev_credits" to "由 ZMRAWE 开发 © 2026"
        ),
        "tr" to mapOf(
            "chat_hint" to "ZMRAWE Ai'a mesaj yazın...",
            "send" to "Gönder",
            "new_chat" to "Yeni Sohbet",
            "clear_chat" to "Geçmişi Temizle",
            "welcome_title" to "ZMRAWE Ai'a Hoş Geldiniz",
            "welcome_subtitle" to "ZMRAWE tarafından geliştirilen kişisel asistanınız ve ultra hassas akıllı programcınız. Gemini veya OpenAI modellerine her an soru sorun!",
            "loading" to "Düşünüyor ve yazıyor...",
            "copied" to "Panoya kopyalandı",
            "recent_chats" to "Son Sohbetler",
            "no_history" to "Henüz sohbet yok.",
            "active_model" to "Aktif Model:",
            "try_prompts" to "Aşağıdaki sorulardan birini sormayı deneyin 👇",
            "lang_selector" to "Uygulama Dili",
            "dev_credits" to "ZMRAWE tarafından geliştirilmiştir © 2026"
        ),
        "ru" to mapOf(
            "chat_hint" to "Напишите сообщение для ZMRAWE Ai...",
            "send" to "Отправить",
            "new_chat" to "Новый чат",
            "clear_chat" to "Очистить историю",
            "welcome_title" to "Добро пожаловать в ZMRAWE Ai",
            "welcome_subtitle" to "Ваш персональный ассистент и высокоточный умный программист, разработанный ZMRAWE. Спрашивайте модели Gemini или OpenAI в любое время!",
            "loading" to "Думает и пишет...",
            "copied" to "Скопировано в буфер обмена",
            "recent_chats" to "Последние разговоры",
            "no_history" to "Диалогов пока нет.",
            "active_model" to "Активная модель:",
            "try_prompts" to "Попробуйте задать один из следующих вопросов 👇",
            "lang_selector" to "Язык приложения",
            "dev_credits" to "Разработано ZMRAWE © 2026"
        )
    )
}
