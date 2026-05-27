package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChatRepository
    private val settingsManager = SettingsManager(application)

    // List of all conversational threads
    val sessions: StateFlow<List<ChatSessionEntity>>

    // Selected thread ID
    private val _selectedSessionId = MutableStateFlow<Long?>(null)
    val selectedSessionId: StateFlow<Long?> = _selectedSessionId.asStateFlow()

    // Loading status for AI completions
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Error message if an API or DB call fails
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Key settings and state selectors (Gemini or OpenAI)
    private val _selectedProvider = MutableStateFlow(settingsManager.selectedProvider)
    val selectedProvider: StateFlow<String> = _selectedProvider.asStateFlow()

    private val _selectedModel = MutableStateFlow(settingsManager.selectedModel)
    val selectedModel: StateFlow<String> = _selectedModel.asStateFlow()

    // Language preferences and resolved codes
    private val _selectedLanguage = MutableStateFlow(settingsManager.selectedLanguage)
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    val resolvedLanguageCode: StateFlow<String> = _selectedLanguage
        .map { pref ->
            LanguageManager.resolveLanguage(pref).code
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LanguageManager.resolveLanguage(settingsManager.selectedLanguage).code
        )

    // Active messages list flow linked dynamically to the selected session
    val activeMessages: StateFlow<List<ChatMessageEntity>> = _selectedSessionId
        .flatMapLatest { sessionId ->
            if (sessionId != null) {
                repository.getMessagesForSession(sessionId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        val database = ChatDatabase.getDatabase(application)
        repository = ChatRepository(database.chatDao())
        
        sessions = repository.allSessions
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Automatically select the first session if available
        viewModelScope.launch {
            sessions.collectFirstAvailableSession()
        }
    }

    private suspend fun Flow<List<ChatSessionEntity>>.collectFirstAvailableSession() {
        this.collect { sessionList ->
            if (_selectedSessionId.value == null && sessionList.isNotEmpty()) {
                _selectedSessionId.value = sessionList.first().id
            }
        }
    }

    fun selectProvider(provider: String) {
        settingsManager.selectProviderAndAutoModel(provider)
        _selectedProvider.value = provider
        _selectedModel.value = settingsManager.selectedModel
        _errorMessage.value = null
    }

    fun selectModel(model: String) {
        settingsManager.selectedModel = model
        _selectedModel.value = model
    }

    fun selectLanguage(langCode: String) {
        settingsManager.selectedLanguage = langCode
        _selectedLanguage.value = langCode
    }

    fun selectSession(sessionId: Long) {
        _selectedSessionId.value = sessionId
        _errorMessage.value = null
    }

    fun createNewSession() {
        viewModelScope.launch {
            val title = "محادثة جديدة"
            val newId = repository.createNewSession(title)
            _selectedSessionId.value = newId
            _errorMessage.value = null
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            if (_selectedSessionId.value == sessionId) {
                _selectedSessionId.value = null
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
            _selectedSessionId.value = null
        }
    }

    fun sendMessage(userPrompt: String) {
        if (userPrompt.isBlank()) return
        
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                // Ensure a session exists
                var sessionId = _selectedSessionId.value
                if (sessionId == null) {
                    val defaultTitle = if (userPrompt.length > 30) {
                        userPrompt.take(27) + "..."
                    } else {
                        userPrompt
                    }
                    sessionId = repository.createNewSession(defaultTitle)
                    _selectedSessionId.value = sessionId
                }

                val currentProvider = _selectedProvider.value
                val currentModel = _selectedModel.value

                val result = repository.getAiResponse(
                    sessionId = sessionId,
                    userPrompt = userPrompt,
                    provider = currentProvider,
                    model = currentModel,
                    appLanguage = resolvedLanguageCode.value
                )
                
                if (result.isFailure) {
                    _errorMessage.value = result.exceptionOrNull()?.message ?: "حدث خطأ غير معروف."
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "فشل في إرسال الرسالة."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
