package com.example.xuexiapp

import android.graphics.Bitmap
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.xuexiapp.feature.chat.ChatMessage
import com.example.xuexiapp.feature.chat.ChatViewModel
import com.example.xuexiapp.feature.ocr.ImageUtil
import com.example.xuexiapp.feature.subject.SubjectSelectionBar
import com.example.xuexiapp.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XuexiappTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: ChatViewModel = hiltViewModel()) {
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let { viewModel.analyzeImage(ImageUtil.bitmapToBase64(it)) }
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let { text ->
                viewModel.sendMessage(text)
            }
        }
    }

    val messages by viewModel.messages.collectAsState()
    val subjectState by viewModel.subjectState.collectAsState()
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) { listState.animateScrollToItem(messages.size - 1) }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("🎒 罗贝贝学习助手", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary, titleContentColor = TextOnPrimary)
                )
                SubjectSelectionBar(
                    currentSubject = subjectState.subject,
                    currentGrade = subjectState.grade,
                    currentVersion = subjectState.textbookVersion,
                    onSubjectSelected = { viewModel.setSubject(it) },
                    onGradeSelected = { viewModel.setGrade(it) },
                    onVersionSelected = { version ->
                        viewModel.setTextbookVersion(version)
                        viewModel.confirmSelection()
                    }
                )
            }
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = Surface) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val context = LocalContext.current
                    IconButton(onClick = {
                        val recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                        val activities = context.packageManager.queryIntentActivities(recognizerIntent, 0)
                        if (activities.isNotEmpty()) {
                            recognizerIntent.apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "请说话...")
                            }
                            try { voiceLauncher.launch(recognizerIntent) } catch (_: Exception) {}
                        } else {
                            Toast.makeText(context, "您的手机不支持语音识别", Toast.LENGTH_SHORT).show()
                        }
                    }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Mic, contentDescription = "语音输入", tint = TextSecondary, modifier = Modifier.size(28.dp))
                    }
                    OutlinedTextField(
                        value = inputText, onValueChange = { inputText = it },
                        placeholder = { Text("想问什么？") },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Primary, unfocusedBorderColor = SecondaryLight),
                        maxLines = 3
                    )
                    IconButton(onClick = { cameraLauncher.launch(null) }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "拍照传题", tint = TextSecondary, modifier = Modifier.size(28.dp))
                    }
                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) { viewModel.sendMessage(inputText.trim()); inputText = "" }
                        },
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(if (inputText.isNotBlank()) Primary else SecondaryLight)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "发送", tint = TextOnPrimary, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { message -> ChatBubble(message = message) }
            if (!subjectState.isComplete) { item { SetupPromptCard() } }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val bubbleColor = if (message.isUser) Primary else Surface
    val textColor = if (message.isUser) TextOnPrimary else TextPrimary
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val shape = RoundedCornerShape(
        topStart = 20.dp, topEnd = 20.dp,
        bottomStart = if (message.isUser) 20.dp else 4.dp,
        bottomEnd = if (message.isUser) 4.dp else 20.dp
    )
    Column(horizontalAlignment = alignment, modifier = Modifier.fillMaxWidth()) {
        Text(text = if (message.isUser) "👦 我" else "🤖 AI 助手", fontSize = 12.sp, color = TextSecondary,
             modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
        Surface(shape = shape, color = bubbleColor, shadowElevation = if (message.isUser) 0.dp else 2.dp) {
            Text(text = message.content, color = textColor, fontSize = 17.sp, lineHeight = 26.sp,
                 modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
        }
    }
}

@Composable
private fun SetupPromptCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
               verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "📚 开始学习", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(text = "请先点击上方「选择年级」选择你的年级，\n然后选择教材版本（人教版/苏教版）。",
                 fontSize = 16.sp, color = TextSecondary, lineHeight = 24.sp)
        }
    }
}