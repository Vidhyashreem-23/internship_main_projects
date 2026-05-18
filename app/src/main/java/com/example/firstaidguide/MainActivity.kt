package com.example.firstaidguide

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*

// Data model for emergency situations
data class EmergencySituation(
    val id: String,
    val title: String,
    val icon: String,
    val steps: List<String>,
    val ttsText: String
)

// Simulated hospital data
data class Hospital(val name: String, val distance: String, val contact: String)

sealed class Screen {
    object Home : Screen()
    object Detail : Screen()
    object Hospitals : Screen()
}

class MainActivity : ComponentActivity() {

    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Text-to-Speech
        tts = TextToSpeech(this) { status ->
            if (status != TextToSpeech.ERROR) {
                // Try setting to Kannada, fallback to English
                val result = tts.setLanguage(Locale("kn", "IN"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.language = Locale.ENGLISH
                }
            }
        }

        setContent {
            MaterialTheme {
                MainApp(tts)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        tts.stop()
        tts.shutdown()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(tts: TextToSpeech) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var selectedEmergency by remember { mutableStateOf<EmergencySituation?>(null) }
    var isVoiceOn by remember { mutableStateOf(true) }

    val emergencies = remember {
        listOf(
            EmergencySituation(
                "snake", "Snake Bite", "🐍",
                listOf(
                    "Keep the person calm and still.",
                    "Restrict movement of the limb.",
                    "Remove jewelry or tight clothing.",
                    "Get to a hospital immediately."
                ),
                "Snake bite. Keep calm, avoid movement, and go to the hospital immediately."
            ),
            EmergencySituation(
                "burn", "Burn", "🔥",
                listOf(
                    "Cool the burn with cool running water.",
                    "Do not use ice, butter, or ointments.",
                    "Cover with a clean, dry cloth.",
                    "Seek medical help for severe burns."
                ),
                "Burn. Cool with running water for 10 minutes. Do not apply oil or ice."
            ),
            EmergencySituation(
                "heart", "Heart Attack", "🫀",
                listOf(
                    "Call emergency services immediately.",
                    "Help the person sit or lie down.",
                    "Loosen tight clothing.",
                    "If unconscious, start CPR."
                ),
                "Heart attack. Call an ambulance immediately and stay calm."
            ),
            EmergencySituation(
                "choking", "Choking", "🖐️",
                listOf(
                    "Encourage them to cough.",
                    "Give 5 sharp back blows.",
                    "Give 5 abdominal thrusts (Heimlich).",
                    "Call help if object doesn't come out."
                ),
                "Choking. Give five back blows and five abdominal thrusts."
            ),
            EmergencySituation(
                "fracture", "Fracture", "🦴",
                listOf(
                    "Stop any bleeding by applying pressure.",
                    "Do not try to realign the bone.",
                    "Immobilize the injured area.",
                    "Apply ice packs to reduce swelling."
                ),
                "Fracture. Immobilize the area and stop any bleeding."
            )
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pratham-Chikitse", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (currentScreen != Screen.Home) {
                        IconButton(onClick = { currentScreen = Screen.Home }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { isVoiceOn = !isVoiceOn }) {
                        Text(if (isVoiceOn) "🔊" else "🔇", fontSize = 20.sp)
                    }
                }
            )
        },
        floatingActionButton = {
            if (currentScreen == Screen.Home) {
                ExtendedFloatingActionButton(
                    onClick = { currentScreen = Screen.Hospitals },
                    icon = { Icon(Icons.Default.LocationOn, "Hospitals") },
                    text = { Text("Hospitals") }
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (currentScreen) {
                Screen.Home -> EmergencyGrid(emergencies) { emergency ->
                    selectedEmergency = emergency
                    currentScreen = Screen.Detail
                    if (isVoiceOn) {
                        tts.speak(emergency.ttsText, TextToSpeech.QUEUE_FLUSH, null, null)
                    }
                }
                Screen.Detail -> selectedEmergency?.let {
                    StepByStepView(it)
                }
                Screen.Hospitals -> HospitalList()
            }
        }
    }
}

@Composable
fun EmergencyGrid(emergencies: List<EmergencySituation>, onSelect: (EmergencySituation) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(emergencies) { emergency ->
            Card(
                onClick = { onSelect(emergency) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(emergency.icon, fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        emergency.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun StepByStepView(emergency: EmergencySituation) {
    val pagerState = rememberPagerState(pageCount = { emergency.steps.size })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = emergency.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                        modifier = Modifier.size(60.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${page + 1}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        text = emergency.steps[page],
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        lineHeight = 32.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Page Indicator
        Row(
            modifier = Modifier
                .height(48.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(emergency.steps.size) { iteration ->
                val color = if (pagerState.currentPage == iteration) MaterialTheme.colorScheme.primary else Color.LightGray
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(10.dp)
                        .background(color, CircleShape)
                )
            }
        }
    }
}

@Composable
fun HospitalList() {
    val hospitals = listOf(
        Hospital("District Hospital", "1.2 km", "080-1234567"),
        Hospital("Cauvery Medical Center", "2.8 km", "080-7654321"),
        Hospital("LifeCare Clinic", "4.5 km", "080-9998887")
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Nearest Emergency Centers",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        hospitals.forEach { hospital ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(hospital.name, style = MaterialTheme.typography.titleLarge)
                        Text("Distance: ${hospital.distance}", style = MaterialTheme.typography.bodyMedium)
                        Text("Contact: ${hospital.contact}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
