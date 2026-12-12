package com.stark.jarvis

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) tts?.language = Locale("pt", "BR")
        }
        setContent { JarvisScreen(
            onSpeak = { text -> tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis") },
            onWaze = {
                val intent = packageManager.getLaunchIntentForPackage("com.waze")
                if (intent != null) startActivity(intent)
            }
        ) }
    }
    override fun onDestroy() { tts?.shutdown(); super.onDestroy() }
}

@Composable
fun JarvisScreen(onSpeak: (String) -> Unit, onWaze: () -> Unit) {
    var input by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf("JARVIS: Sistemas iniciados. Como posso ajudar?") }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) { input = spoken }
    }
    val bg = Color(0xFF050B12)
    val cyan = Color(0xFF35D9F2)
    MaterialTheme(colorScheme = darkColorScheme(primary = cyan, background = bg, surface = Color(0xFF101D29))) {
        Column(Modifier.fillMaxSize().background(bg).padding(18.dp)) {
            Text("STARK INDUSTRIES", color = cyan, fontSize = 12.sp, letterSpacing = 4.sp)
            Text("J.A.R.V.I.S.", color = Color.White, fontSize = 30.sp)
            Text("PERSONAL ASSISTANT • LOCAL INTERFACE", color = Color.Gray, fontSize = 10.sp)
            Spacer(Modifier.height(20.dp))
            Box(Modifier.fillMaxWidth().height(150.dp).background(Color(0xFF0B1B28), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(82.dp).background(cyan.copy(alpha = .12f), CircleShape), contentAlignment = Alignment.Center) {
                        Text("J", color = cyan, fontSize = 42.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("ONLINE • AGUARDANDO COMANDO", color = cyan, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("CONVERSA", color = cyan, fontSize = 12.sp)
            LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp)) {
                items(messages) { msg -> Text(msg, color = Color.White, modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp)) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f), placeholder = { Text("Comando...") }, singleLine = true)
                IconButton(onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                    }
                    launcher.launch(intent)
                }) { Icon(Icons.Default.Mic, contentDescription = "Falar", tint = cyan) }
                IconButton(onClick = {
                    val command = input.trim()
                    if (command.isNotEmpty()) {
                        messages.add("VOCÊ: $command")
                        val reply = when {
                            command.contains("waze", true) || command.contains("navegar", true) -> "Abrindo o Waze. A navegação continuará sob seu controle."
                            command.contains("olá", true) || command.contains("oi", true) -> "Olá. Sistemas operacionais. Qual é a próxima tarefa?"
                            else -> "Comando recebido. Esta versão é a interface inicial; integração com serviços e execução avançada ainda não está habilitada."
                        }
                        messages.add("JARVIS: $reply")
                        onSpeak(reply)
                        if (command.contains("waze", true) || command.contains("navegar", true)) onWaze()
                        input = ""
                    }
                }) { Icon(Icons.Default.Send, contentDescription = "Enviar", tint = cyan) }
            }
            Text("Protótipo inicial • comandos avançados ainda não conectados", color = Color.Gray, fontSize = 9.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
