package com.houseradio.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private val viewModel: RadioPlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.loadSchedule()

        setContent {
            HouseRadioTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF050505)
                ) {
                    HouseRadioApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun HouseRadioApp(viewModel: RadioPlayerViewModel) {
    val schedule by viewModel.schedule.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var volume by remember { mutableFloatStateOf(0.8f) }

    val tabs = listOf("Inicio", "Programación", "Info")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(16.dp)
    ) {
        Text(
            text = "HOUSE RADIO",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFC107)
        )

        Text(
            text = "Our House Is Your House",
            color = Color(0xFFE0E0E0),
            modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
        )

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> {
                HomeScreen(
                    isPlaying = isPlaying,
                    volume = volume,
                    onPlayPause = { viewModel.togglePlay() },
                    onVolumeChange = {
                        volume = it
                        viewModel.setVolume(it)
                    }
                )
            }
            1 -> {
                ScheduleScreen(schedule)
            }
            2 -> {
                InfoScreen()
            }
        }
    }
}

@Composable
fun HomeScreen(
    isPlaying: Boolean,
    volume: Float,
    onPlayPause: () -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = if (isPlaying) "En directo" else "Lista para reproducir",
                color = if (isPlaying) Color(0xFF4CAF50) else Color.Gray,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onPlayPause,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isPlaying) "Pausar" else "Escuchar")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Volumen", color = Color.White)
            Slider(
                value = volume,
                onValueChange = onVolumeChange,
                valueRange = 0f..1f
            )
        }
    }
}

@Composable
fun ScheduleScreen(schedule: List<ScheduleItem>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(schedule) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.day, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("${item.start} - ${item.end}", color = Color(0xFFFFC107))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(item.title, color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Text(item.host, color = Color.LightGray)
                }
            }
        }
    }
}

@Composable
fun InfoScreen() {
    val context = LocalContext.current
    val instagramUrl = "https://www.instagram.com/houseradio.es?igsh=MTB2NGsyNGIwc2o0Yg=="

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Sobre la app", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "App oficial de House Radio para escuchar la emisión en directo y consultar la programación.",
                    color = Color.LightGray
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(instagramUrl))
                    context.startActivity(intent)
                }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Instagram", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("@houseradio.es", color = Color(0xFFFFC107))
            }
        }
    }
}

@Composable
fun HouseRadioTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = Color(0xFFFFC107),
        secondary = Color(0xFFFFD54F),
        background = Color(0xFF050505),
        surface = Color(0xFF111111),
        onPrimary = Color.Black,
        onBackground = Color.White,
        onSurface = Color.White
    )

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
