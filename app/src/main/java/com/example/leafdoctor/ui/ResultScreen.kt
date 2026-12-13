package com.example.leafdoctor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.leafdoctor.data.DiseaseRepository
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(vm: ScanViewModel, id: Long, onBack: () -> Unit) {
    var scan by remember { mutableStateOf<com.example.leafdoctor.data.ScanEntity?>(null) }
    var loaded by remember { mutableStateOf(false) }
    LaunchedEffect(id) {
        scan = vm.getScan(id)
        loaded = true
    }

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Text("Scan Result") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenMain,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { pad ->
        val s = scan
        if (s == null) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) {
                if (!loaded) CircularProgressIndicator() else Text("Scan not found")
            }
        } else {
            val info = DiseaseRepository.find(s.label)
            val percent = (s.confidence * 100).toInt()
            Column(
                Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AsyncImage(
                    model = File(s.imagePath),
                    contentDescription = "Scanned leaf",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(22.dp))
                )

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val statusColor = if (info.healthy) GreenMain else Warn
                        Box(
                            Modifier.clip(RoundedCornerShape(50)).background(statusColor.copy(alpha = 0.12f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                if (info.healthy) "✅ Healthy" else "⚠️ Possible disease",
                                color = statusColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp
                            )
                        }
                        Text(info.name, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = GreenDark)
                        Text("Plant: ${info.plant}", color = Color.DarkGray)
                        Spacer(Modifier.height(4.dp))
                        Text("Confidence: $percent%", fontWeight = FontWeight.Medium)
                        LinearProgressIndicator(
                            progress = { s.confidence.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
                            color = statusColor
                        )
                        if (s.confidence < 0.6f) {
                            Text(
                                "Low confidence - try another photo in better light.",
                                color = Warn, fontSize = 13.sp
                            )
                        }
                    }
                }

                InfoCard("About", listOf(info.about), bullets = false)
                InfoCard("Symptoms", info.symptoms)
                InfoCard("Prevention & Care 🛡️", info.prevention)

                if (s.isDemo) {
                    Text(
                        "This result came from demo mode (colour-based estimate), not a trained AI model.",
                        fontSize = 12.sp, color = Warn
                    )
                }
                Text(
                    "This app gives a possible result only. For a confirmed diagnosis and treatment, " +
                        "please consult an agriculture expert.",
                    fontSize = 12.sp, color = Color.Gray
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, lines: List<String>, bullets: Boolean = true) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GreenDark)
            lines.forEach { Text(if (bullets) "•  $it" else it, fontSize = 15.sp) }
        }
    }
}
