package com.hb986.smartbin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Page = Color(0xFF07111F)
private val Panel = Color(0xFF111F32)
private val Accent = Color(0xFF35B8F4)
private val Muted = Color(0xFF9AAFC4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartBinScreen() }
    }
}

@Composable
private fun SmartBinScreen() {
    val sensorEnabled = remember { mutableStateOf(true) }
    val phoneAutoEnabled = remember { mutableStateOf(false) }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Page) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("SMART BIN", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("السلة الذكية", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    }
                    Surface(shape = RoundedCornerShape(16.dp), color = Panel) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Smart Bin",
                            tint = Accent,
                            modifier = Modifier.padding(13.dp)
                        )
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("حالة السلة", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(5.dp))
                            Text("لم يتم الاتصال بـ ESP32", color = Muted, fontSize = 13.sp)
                        }
                        Text("غير متصلة", color = Color(0xFFFFC46B), fontWeight = FontWeight.Bold)
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("حالة الغطاء", color = Muted, fontSize = 14.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("—", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                        Text("بانتظار اتصال السلة", color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {},
                                enabled = false,
                                colors = ButtonDefaults.buttonColors(containerColor = Accent)
                            ) { Text("فتح الغطاء") }
                            Button(
                                onClick = {},
                                enabled = false,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF263A50))
                            ) { Text("إغلاق الغطاء") }
                        }
                    }
                }

                Text("التحكم الذكي", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)

                SettingRow(
                    icon = { androidx.compose.material3.Icon(Icons.Rounded.Sensors, null, tint = Accent) },
                    title = "حساس Ultrasonic",
                    subtitle = "الفتح التلقائي عند اكتشاف اقتراب",
                    checked = sensorEnabled.value,
                    onCheckedChange = { sensorEnabled.value = it }
                )
                SettingRow(
                    icon = { androidx.compose.material3.Icon(Icons.Rounded.Bluetooth, null, tint = Accent) },
                    title = "الفتح عند اقتراب الهاتف",
                    subtitle = "يحتاج إلى إعداد BLE وربط ESP32",
                    checked = phoneAutoEnabled.value,
                    onCheckedChange = { phoneAutoEnabled.value = it }
                )

                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Icon(Icons.Rounded.Settings, null, tint = Muted)
                    Text("  الإعدادات والاتصال ستُفعّل بعد ربط الجهاز", color = Muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.background(Color(0xFF1B3048), RoundedCornerShape(12.dp)).padding(10.dp)) {
                icon()
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(3.dp))
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
