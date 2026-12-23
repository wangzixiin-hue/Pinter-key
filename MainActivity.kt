package com.pintarkey.ime.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pintarkey.ime.ui.theme.PintarKeyTheme

class MainActivity : ComponentActivity() {

    private var isEnabled by mutableStateOf(false)
    private var isSelected by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshImeStatus()
        setContent {
            PintarKeyTheme {
                SetupScreen(
                    isEnabled = isEnabled,
                    isSelected = isSelected,
                    onOpenImeSettings = {
                        startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                    },
                    onShowPicker = {
                        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                        imm.showInputMethodPicker()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshImeStatus()
    }

    private fun refreshImeStatus() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val imeId = "$packageName/.ime.PintarKeyService"
        isEnabled = imm.enabledInputMethodList.any { it.id == imeId }
        val defaultIme = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        )
        isSelected = defaultIme == imeId
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetupScreen(
    isEnabled: Boolean,
    isSelected: Boolean,
    onOpenImeSettings: () -> Unit,
    onShowPicker: () -> Unit
) {
    val context = LocalContext.current
    var testText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("PintarKey") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Aktivasi Keyboard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            StepCard(
                title = "1. Aktifkan PintarKey",
                description = "Izinkan PintarKey di pengaturan Metode Input Android.",
                status = if (isEnabled) "Aktif" else "Belum Aktif",
                buttonLabel = "Buka Pengaturan",
                onClick = onOpenImeSettings
            )

            StepCard(
                title = "2. Pilih sebagai Default",
                description = "Jadikan PintarKey sebagai keyboard utama perangkat.",
                status = if (isSelected) "Terpilih" else "Belum Dipilih",
                buttonLabel = "Pilih Keyboard",
                enabled = isEnabled,
                onClick = onShowPicker
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Coba Mengetik",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = testText,
                onValueChange = { testText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Uji coba ${context.packageName}") },
                placeholder = { Text("Ketuk di sini untuk mencoba PintarKey") },
                minLines = 2
            )
        }
    }
}

@Composable
private fun StepCard(
    title: String,
    description: String,
    status: String,
    buttonLabel: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(text = status, style = MaterialTheme.typography.labelMedium)
            }
            Text(text = description, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(buttonLabel)
            }
        }
    }
}
