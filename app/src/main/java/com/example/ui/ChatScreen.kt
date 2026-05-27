package com.example.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.ChatMessageEntity
import com.example.data.ChatSessionEntity
import com.example.data.SettingsManager
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel = viewModel()
) {
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val resolvedLanguageCode by viewModel.resolvedLanguageCode.collectAsState()
    val currentAppLanguage = remember(selectedLanguage) {
        com.example.data.LanguageManager.resolveLanguage(selectedLanguage)
    }
    val layoutDirection = if (currentAppLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Dynamically adjust LayoutDirection based on the resolved/selected language (RTL/LTR support automatically)
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val coroutineScope = rememberCoroutineScope()
        
        val sessions by viewModel.sessions.collectAsState()
        val selectedSessionId by viewModel.selectedSessionId.collectAsState()
        val activeMessages by viewModel.activeMessages.collectAsState()
        val isLoading by viewModel.isLoading.collectAsState()
        val errorMessage by viewModel.errorMessage.collectAsState()

        val selectedProvider by viewModel.selectedProvider.collectAsState()
        val selectedModel by viewModel.selectedModel.collectAsState()

        val context = LocalContext.current

        // Showing error message toasts automatically
        LaunchedEffect(errorMessage) {
            errorMessage?.let {
                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(300.dp),
                    drawerContainerColor = SlateSurface,
                    drawerContentColor = TextLight
                ) {
                    SidebarContent(
                        sessions = sessions,
                        selectedSessionId = selectedSessionId,
                        selectedLanguage = selectedLanguage,
                        resolvedLanguageCode = resolvedLanguageCode,
                        onLanguageSelected = { viewModel.selectLanguage(it) },
                        onSessionSelected = {
                            viewModel.selectSession(it)
                            coroutineScope.launch { drawerState.close() }
                        },
                        onNewSession = {
                            viewModel.createNewSession()
                            coroutineScope.launch { drawerState.close() }
                        },
                        onDeleteSession = { viewModel.deleteSession(it) },
                        onClearHistory = {
                            viewModel.clearHistory()
                            coroutineScope.launch { drawerState.close() }
                        }
                    )
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(EmeraldLight, EmeraldPrimary)
                                            ),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Logo",
                                        tint = SlateDarkBg,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "ZMRAWE Ai",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = TextLight
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { coroutineScope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Menu",
                                    tint = TextLight
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.createNewSession() },
                                modifier = Modifier.testTag("new_chat_top_bar")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = com.example.data.LanguageManager.getString("new_chat", resolvedLanguageCode),
                                    tint = EmeraldLight
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = SlateDarkBg,
                            titleContentColor = TextLight,
                            navigationIconContentColor = TextLight
                        )
                    )
                },
                containerColor = SlateDarkBg
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    // Modern Header switcher/selector for provider and model
                    ModelSelectorHeader(
                        selectedProvider = selectedProvider,
                        selectedModel = selectedModel,
                        resolvedLanguageCode = resolvedLanguageCode,
                        onProviderSelected = { viewModel.selectProvider(it) },
                        onModelSelected = { viewModel.selectModel(it) }
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        if (selectedSessionId == null || activeMessages.isEmpty()) {
                            // Empty Chat Screen - Welcome Dashboard with selected info
                            WelcomeDashboard(
                                selectedProvider = selectedProvider,
                                selectedModel = selectedModel,
                                resolvedLanguageCode = resolvedLanguageCode,
                                onPromptSelected = { prompt ->
                                    viewModel.sendMessage(prompt)
                                }
                            )
                        } else {
                            // Messaging List Console
                            MessageListConsole(
                                messages = activeMessages,
                                isLoading = isLoading,
                                resolvedLanguageCode = resolvedLanguageCode,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 80.dp)
                            )
                        }

                        // Floating input panel at the bottom center
                        InputConsolePanel(
                            isLoading = isLoading,
                            resolvedLanguageCode = resolvedLanguageCode,
                            onMessageSent = { prompt ->
                                viewModel.sendMessage(prompt)
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun getModelIcon(iconType: String) = when (iconType) {
    "bolt" -> Icons.Default.Bolt
    "brain" -> Icons.Default.Psychology
    "star" -> Icons.Default.Star
    "sparkle" -> Icons.Default.Star
    "stable" -> Icons.Default.Done
    "premium" -> Icons.Default.WorkspacePremium
    "experimental" -> Icons.Default.Build
    "preview" -> Icons.Default.Info
    "microscope" -> Icons.Default.Search
    "shield" -> Icons.Default.Lock
    "settings" -> Icons.Default.Settings
    else -> Icons.Default.Star
}

@Composable
fun ModelSelectorHeader(
    selectedProvider: String,
    selectedModel: String,
    resolvedLanguageCode: String,
    onProviderSelected: (String) -> Unit,
    onModelSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(listOf(SlateBorder, Color.Transparent))
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Segmented pills for Providers (Gemini vs OpenAI)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gemini Pill
                ProviderPill(
                    label = "Gemini ✨",
                    isSelected = selectedProvider == SettingsManager.PROVIDER_GEMINI,
                    onClick = { onProviderSelected(SettingsManager.PROVIDER_GEMINI) },
                    modifier = Modifier.testTag("provider_gemini")
                )

                // OpenAI GPT Pill
                ProviderPill(
                    label = "GPT ⚡",
                    isSelected = selectedProvider == SettingsManager.PROVIDER_OPENAI,
                    onClick = { onProviderSelected(SettingsManager.PROVIDER_OPENAI) },
                    modifier = Modifier.testTag("provider_openai")
                )
            }

            // Dropdown Selector for Models
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SlateCard)
                        .clickable { expanded = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("model_dropdown"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val activeList = if (selectedProvider == SettingsManager.PROVIDER_GEMINI) {
                        SettingsManager.geminiModels
                    } else {
                        SettingsManager.openAiModels
                    }
                    val currentModelDef = activeList.firstOrNull { it.id == selectedModel }
                    val friendlyModelName = currentModelDef?.name ?: selectedModel

                    Text(
                        text = friendlyModelName,
                        color = EmeraldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Show Options",
                        tint = EmeraldLight,
                        modifier = Modifier.size(16.dp)
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .background(SlateCard)
                        .width(280.dp)
                ) {
                    val modelsToDisplay = if (selectedProvider == SettingsManager.PROVIDER_GEMINI) {
                        SettingsManager.geminiModels
                    } else {
                        SettingsManager.openAiModels
                    }

                    modelsToDisplay.forEach { modelDef ->
                        val descriptionStr = if (resolvedLanguageCode == "ar") modelDef.descAr else modelDef.descEn
                        val modelIcon = getModelIcon(modelDef.iconType)

                        DropdownMenuItem(
                            text = {
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text(
                                        text = modelDef.name,
                                        color = if (selectedModel == modelDef.id) EmeraldLight else TextLight,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = descriptionStr,
                                        color = TextMuted,
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp
                                    )
                                }
                            },
                            onClick = {
                                onModelSelected(modelDef.id)
                                expanded = false
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = modelIcon,
                                    contentDescription = null,
                                    tint = if (selectedModel == modelDef.id) EmeraldLight else TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProviderPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) EmeraldPrimary else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else TextMuted,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SidebarContent(
    sessions: List<ChatSessionEntity>,
    selectedSessionId: Long?,
    selectedLanguage: String,
    resolvedLanguageCode: String,
    onLanguageSelected: (String) -> Unit,
    onSessionSelected: (Long) -> Unit,
    onNewSession: () -> Unit,
    onDeleteSession: (Long) -> Unit,
    onClearHistory: () -> Unit
) {
    var langDropdownExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Lateral Navigation Title branding
        Text(
            text = "ZMRAWE Ai ✨",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = EmeraldLight,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        HorizontalDivider(color = SlateBorder, thickness = 1.dp)

        Spacer(modifier = Modifier.height(16.dp))

        // Create New Conversation Button
        Button(
            onClick = onNewSession,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("new_chat_sidebar"),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldPrimary,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = com.example.data.LanguageManager.getString("new_chat", resolvedLanguageCode),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = com.example.data.LanguageManager.getString("recent_chats", resolvedLanguageCode),
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Sessions Lazy List
        if (sessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = com.example.data.LanguageManager.getString("no_history", resolvedLanguageCode),
                    color = TextMuted,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sessions, key = { it.id }) { session ->
                    val isSelected = session.id == selectedSessionId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) SlateCard else Color.Transparent)
                            .combinedClickable(
                                onClick = { onSessionSelected(session.id) }
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = null,
                            tint = if (isSelected) EmeraldLight else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = session.title,
                            color = if (isSelected) TextLight else TextMuted,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            IconButton(
                                onClick = { onDeleteSession(session.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color.Red.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Premium Language Selector dropdown in the sidebar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SlateCard)
                .padding(12.dp)
        ) {
            Text(
                text = com.example.data.LanguageManager.getString("lang_selector", resolvedLanguageCode),
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                val currentLangName = com.example.data.LanguageManager.AppLanguage.values()
                    .firstOrNull { it.code == selectedLanguage }?.displayName ?: selectedLanguage

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SlateSurface)
                        .clickable { langDropdownExpanded = true }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = currentLangName,
                        color = EmeraldLight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = EmeraldLight,
                        modifier = Modifier.size(16.dp)
                    )
                }

                DropdownMenu(
                    expanded = langDropdownExpanded,
                    onDismissRequest = { langDropdownExpanded = false },
                    modifier = Modifier
                        .background(SlateCard)
                        .width(220.dp)
                ) {
                    com.example.data.LanguageManager.AppLanguage.values().forEach { lang ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = lang.displayName,
                                    color = if (selectedLanguage == lang.code) EmeraldLight else TextLight,
                                    fontWeight = if (selectedLanguage == lang.code) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 14.sp
                                )
                            },
                            onClick = {
                                onLanguageSelected(lang.code)
                                langDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = SlateBorder, thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        // Clear History & Settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onClearHistory() }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.DeleteForever,
                contentDescription = null,
                tint = Color.Red.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = com.example.data.LanguageManager.getString("clear_chat", resolvedLanguageCode),
                color = Color.Red.copy(alpha = 0.8f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = com.example.data.LanguageManager.getString("dev_credits", resolvedLanguageCode),
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        )
    }
}

@Composable
fun WelcomeDashboard(
    selectedProvider: String,
    selectedModel: String,
    resolvedLanguageCode: String,
    onPromptSelected: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Radiant Animated Aura Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(EmeraldLight.copy(alpha = 0.4f), Color.Transparent)
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = EmeraldLight,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Current Model Informative Chip
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(EmeraldDark.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${com.example.data.LanguageManager.getString("active_model", resolvedLanguageCode)} $selectedProvider ($selectedModel)",
                    color = EmeraldLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = com.example.data.LanguageManager.getString("welcome_title", resolvedLanguageCode),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = TextLight,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = com.example.data.LanguageManager.getString("welcome_subtitle", resolvedLanguageCode),
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.85f),
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = com.example.data.LanguageManager.getString("try_prompts", resolvedLanguageCode),
                color = EmeraldLight.copy(alpha = 0.8f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Dynamic recommendation prompts based on language selection
            val suggestionChips = if (resolvedLanguageCode == "ar") {
                listOf(
                    "اكتب قصيدة قصيرة عن الذكاء الاصطناعي 📝",
                    "اشرح لي النظرية النسبية ببساطة 🌌",
                    "ساعدني في كتابة كود بلغة Kotlin 💻",
                    "كيف تحافظ على نمط حياة صحي؟ 🍎"
                )
            } else {
                listOf(
                    "Write a short, engaging poem about AI 📝",
                    "Explain the theory of relativity simply 🌌",
                    "Help me write a fast Kotlin function 💻",
                    "How do I maintain a healthy creative lifestyle? 🍎"
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                suggestionChips.forEach { prompt ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPromptSelected(prompt) },
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.linearGradient(listOf(SlateBorder, Color.Transparent))
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = prompt,
                            color = TextLight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(14.dp),
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessageListConsole(
    messages: List<ChatMessageEntity>,
    isLoading: Boolean,
    resolvedLanguageCode: String,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    // Automatically scroll to the last message when history grows
    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(messages) { message ->
            MessageBubbleItem(message = message, resolvedLanguageCode = resolvedLanguageCode)
        }

        if (isLoading) {
            item {
                ThinkingBubbleIndicator(resolvedLanguageCode = resolvedLanguageCode)
            }
        }
    }
}

@Composable
fun MessageBubbleItem(message: ChatMessageEntity, resolvedLanguageCode: String) {
    val isUser = message.role == "user"
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(EmeraldDark, shape = CircleShape)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clickable {
                    clipboardManager.setText(AnnotatedString(message.content))
                    val copiedText = com.example.data.LanguageManager.getString("copied", resolvedLanguageCode)
                    Toast
                        .makeText(context, copiedText, Toast.LENGTH_SHORT)
                        .show()
                },
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) UserBubbleColor else ModelBubbleColor
            ),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = message.content,
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Start
                )
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(SlateBorder, shape = CircleShape)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ThinkingBubbleIndicator(resolvedLanguageCode: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(EmeraldDark, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))

        Card(
            modifier = Modifier.widthIn(max = 200.dp),
            colors = CardDefaults.cardColors(containerColor = ModelBubbleColor),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = com.example.data.LanguageManager.getString("loading", resolvedLanguageCode),
                    color = EmeraldLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    color = EmeraldLight,
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@Composable
fun InputConsolePanel(
    isLoading: Boolean,
    resolvedLanguageCode: String,
    onMessageSent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var textInput by remember { mutableStateOf("") }
    
    Card(
        modifier = modifier
            .fillMaxWidth(0.92f)
            .height(64.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(20.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(listOf(SlateBorder, Color.Transparent))
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = {
                    Text(
                        text = com.example.data.LanguageManager.getString("chat_hint", resolvedLanguageCode),
                        color = TextMuted.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_text_input"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = EmeraldLight,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                ),
                maxLines = 2,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (textInput.isNotBlank() && !isLoading) {
                            onMessageSent(textInput)
                            textInput = ""
                        }
                    }
                )
            )

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (textInput.isNotBlank() && !isLoading) EmeraldPrimary else SlateCard
                    )
                    .clickable(enabled = textInput.isNotBlank() && !isLoading) {
                        onMessageSent(textInput)
                        textInput = ""
                    }
                    .testTag("send_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = com.example.data.LanguageManager.getString("send", resolvedLanguageCode),
                    tint = if (textInput.isNotBlank() && !isLoading) Color.White else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
