package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmOrangeSoft
import com.example.ui.theme.WarmOrange

@Composable
fun AboutScreen(
    epgDiagnostics: String = "",
    onLoadDiagnostics: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val buttonFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(80)
        runCatching { buttonFocusRequester.requestFocus() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
            .verticalScroll(rememberScrollState())
            .focusGroup(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Image(
            painter = painterResource(id = R.drawable.meltivi_icon_fg_1794695673675),
            contentDescription = null,
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(20.dp))
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "MelTiVi",
            style = MaterialTheme.typography.headlineMedium,
            color = WarmOrange,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "IPTV-плеер для Android и Android TV",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        InfoRow(label = "Версия", value = BuildConfig.VERSION_NAME)
        InfoRow(label = "Номер сборки", value = BuildConfig.VERSION_CODE.toString())
        InfoRow(label = "Дата сборки", value = BuildConfig.BUILD_DATE)
        InfoRow(label = "GitHub", value = "github.com/Mel13-79/MelTiVi-")
        InfoRow(label = "Автор", value = "M3L1")

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Сделано с любовью к IPTV",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Диагностика базы EPG",
            style = MaterialTheme.typography.titleMedium,
            color = WarmOrange,
            fontWeight = FontWeight.Bold
        )
        if (epgDiagnostics.isNotBlank()) {
            Text(
                text = epgDiagnostics,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                text = "Данные ещё не собраны",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onLoadDiagnostics,
            modifier = Modifier.focusRequester(buttonFocusRequester),
            colors = ButtonDefaults.buttonColors(
                containerColor = WarmOrangeSoft,
                contentColor = TextPrimary
            )
        ) {
            Text("Проверить EPG")
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )
    }
}
