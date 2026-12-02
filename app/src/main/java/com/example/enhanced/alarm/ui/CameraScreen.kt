package com.example.enhanced.alarm.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.enhanced.alarm.exercise.PushupCounter
import com.example.enhanced.alarm.exercise.PushupState
import com.example.enhanced.alarm.pose.PoseCameraView
import kotlin.math.roundToInt

@Composable
fun CameraScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted = it }

    if (granted) {
        val counter = remember { PushupCounter() }
        var pushups by remember { mutableStateOf(PushupState()) }

        Box(modifier.fillMaxSize()) {
            PoseCameraView(
                modifier = Modifier.fillMaxSize(),
                onPose = { pushups = counter.update(it) },
            )
            Column(
                modifier = Modifier.align(Alignment.TopCenter).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "${pushups.reps}",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "faza: ${pushups.phase}  łokieć: ${pushups.elbowAngle?.roundToInt() ?: "-"}°",
                    color = Color.White,
                )
                Button(onClick = { counter.reset(); pushups = counter.state }) { Text("Reset") }
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Do wykrywania pompek potrzebny jest dostęp do kamery.")
            Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                Text("Zezwól na kamerę")
            }
        }
    }
}
