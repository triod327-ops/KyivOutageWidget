package com.example.kyivoutagewidget

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import com.example.kyivoutagewidget.widget.OutageWidget
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("outage_prefs", Context.MODE_PRIVATE)

        setContent {
            MaterialTheme {
                var address by remember { mutableStateOf(prefs.getString("address", "вул. Спаська, 1") ?: "") }
                var status by remember { mutableStateOf(prefs.getString("status", "Свет есть") ?: "") }
                var saved by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Настройка виджета (Киев)", style = MaterialTheme.typography.headlineSmall)
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it; saved = false },
                        label = { Text("Адрес") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = status,
                        onValueChange = { status = it; saved = false },
                        label = { Text("Статус (тест)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            prefs.edit().putString("address", address).putString("status", status).apply()
                            lifecycleScope.launch { OutageWidget().updateAll(this@MainActivity) }
                            saved = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Сохранить и обновить виджет")
                    }
                    if (saved) Text("Сохранено")
                }
            }
        }
    }
}
