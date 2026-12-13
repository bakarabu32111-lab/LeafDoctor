package com.example.leafdoctor.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File

private fun newCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "images").apply { mkdirs() }
    val file = File.createTempFile("leaf_", ".jpg", dir)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

@Composable
fun HomeScreen(vm: ScanViewModel, onResult: (Long) -> Unit, onHistory: () -> Unit) {
    val context = LocalContext.current
    var cameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = cameraUri
        if (ok && uri != null) vm.analyze(uri, onResult)
    }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.analyze(uri, onResult)
    }

    Box(Modifier.fillMaxSize().background(Bg)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

            // Header
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(GreenDark, GreenMain, GreenLight)),
                        RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                Column {
                    Text("🌿 Leaf Doctor", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Scan a plant leaf to find possible diseases and how to protect your crop.",
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 15.sp
                    )
                }
            }

            Column(
                Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Button(
                    onClick = {
                        val uri = newCameraUri(context)
                        cameraUri = uri
                        takePicture.launch(uri)
                    },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("📷  Take a Photo", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }

                FilledTonalButton(
                    onClick = {
                        pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("🖼️  Choose from Gallery", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onHistory,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("🕘  Scan History", fontSize = 16.sp)
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Tips for a good scan", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = GreenDark)
                        Text("• Use daylight, avoid heavy shadows")
                        Text("• Fill the frame with one leaf")
                        Text("• Keep the leaf flat and the camera steady")
                        Text("• A plain background gives better results")
                    }
                }

                if (!vm.usingModel) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                    ) {
                        Text(
                            "Demo mode: no AI model file found in the app, so a simple colour-based estimate is used. " +
                                "Add plant_model.tflite and labels.txt to app/src/main/assets for real disease detection." +
    (vm.loadError?.let { "\n\nReason: $it" } ?: ""),
                            Modifier.padding(14.dp),
                            fontSize = 13.sp,
                            color = Warn
                        )
                    }
                }
            }
        }

        if (vm.isAnalyzing.value) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(
                        Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Analyzing leaf...", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    vm.error.value?.let { msg ->
        AlertDialog(
            onDismissRequest = { vm.error.value = null },
            confirmButton = { TextButton(onClick = { vm.error.value = null }) { Text("OK") } },
            title = { Text("Oops") },
            text = { Text(msg) }
        )
    }
}
