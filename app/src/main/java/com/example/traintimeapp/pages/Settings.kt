package com.example.traintimeapp.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.traintimeapp.MyViewModel
import com.example.traintimeapp.ui.theme.accentFromHex
import com.example.traintimeapp.ui.theme.accentFromHue
import com.example.traintimeapp.ui.theme.accentToHex
import com.example.traintimeapp.ui.theme.hueOf

private val entryOptions = listOf(10, 20, 50, 100)

@Composable
fun Settings(navController: NavController, viewModel: MyViewModel) {
    val settings by viewModel.settings.collectAsState()

    var hue by remember(settings.accentColour) {
        mutableFloatStateOf(hueOf(accentFromHex(settings.accentColour)))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark mode", modifier = Modifier.weight(1f))
            Switch(checked = settings.isDarkMode, onCheckedChange = viewModel::setDarkMode)
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Entries per page")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                entryOptions.forEach { count ->
                    FilterChip(
                        selected = settings.entriesPerPage == count,
                        onClick = { viewModel.setEntriesPerPage(count) },
                        label = { Text("$count") }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Accent colour", modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(accentFromHue(hue), CircleShape)
                )
            }
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .background(
                            Brush.horizontalGradient((0..360 step 30).map { accentFromHue(it.toFloat()) }),
                            RoundedCornerShape(6.dp)
                        )
                )
                Slider(
                    value = hue,
                    onValueChange = { hue = it },
                    onValueChangeFinished = { viewModel.setAccentColour(accentToHex(accentFromHue(hue))) },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        activeTrackColor = Color.Transparent,
                        inactiveTrackColor = Color.Transparent
                    )
                )
            }
        }
    }
}