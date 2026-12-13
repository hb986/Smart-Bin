package com.hb986.quranjourney

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF0B0F1A)
private val Navy = Color(0xFF101935)
private val Gold = Color(0xFFD4AF37)
private val Ivory = Color(0xFFF7F3E8)
private val Soft = Color(0xFFAAA694)
private val Green = Color(0xFF1FA67A)
private val ChildBlue = Color(0xFF42BDEB)
private val ChildGreen = Color(0xFF76C893)
private val ChildYellow = Color(0xFFFFD166)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { QuranJourneyApp() }
    }
}

@Composable
private fun QuranJourneyApp() {
    var mode by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf("الرئيسية") }
    var dailyGoal by remember { mutableIntStateOf(4) }
    var completed by remember { mutableIntStateOf(0) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Navy, primary = Gold,
        onPrimary = Night, onBackground = Ivory, onSurface = Ivory
    )) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(Modifier.fillMaxSize(), color = if (mode == "child") Color(0xFFF0FAFF) else Night) {
                if (mode.isEmpty()) {
                    WelcomeScreen(
                        onChild = { mode = "child" },
                        onAdult = { mode = "adult" }
                    )
                } else if (mode == "child") {
                    ChildHome(
                        goal = dailyGoal,
                        completed = completed,
                        onGoal = { dailyGoal = it },
                        onComplete = { completed = (completed + 1).coerceAtMost(dailyGoal) },
                        onAdultMode = { mode = "adult" },
                        selectedTab = selectedTab,
                        onTab = { selectedTab = it }
                    )
                } else {
                    AdultHome(
                        onChildMode = { mode = "child" },
                        selectedTab = selectedTab,
                        onTab = { selectedTab = it }
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeScreen(onChild: () -> Unit, onAdult: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Night).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(104.dp).background(Color(0xFF1C2945), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.MenuBook, null, tint = Gold, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text("رحلة القرآن", color = Ivory, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("خطوة صغيرة كل يوم… وأثر يبقى العمر كله", color = Soft, fontSize = 14.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(42.dp))
        ModeCard("أنا طفل", "ابدأ مغامرة الحفظ واجمع نجوم الإنجاز", ChildBlue, Icons.Rounded.EmojiEvents, onChild)
        Spacer(Modifier.height(16.dp))
        ModeCard("أنا شخص بالغ", "خطة هادئة للحفظ والمراجعة والمتابعة", Gold, Icons.Rounded.School, onAdult)
        Spacer(Modifier.height(28.dp))
        Text("يمكن تغيير الوضع لاحقًا دون تغيير فكرة تقدمك.", color = Soft, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ModeCard(title: String, subtitle: String, accent: Color, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Navy),
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(38.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ivory, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Soft, fontSize = 12.sp)
            }
            Icon(Icons.Rounded.ChevronLeft, null, tint = accent)
        }
    }
}

@Composable
private fun ChildHome(
    goal: Int, completed: Int, onGoal: (Int) -> Unit, onComplete: () -> Unit,
    onAdultMode: () -> Unit, selectedTab: String, onTab: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().background(Color(0xFFF0FAFF))) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("أهلًا يا بطل! ⭐", color = Color(0xFF17415A), fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                    Text("جاهز نكمل رحلة القرآن؟", color = Color(0xFF557080), fontSize = 14.sp)
                }
                Surface(color = Color.White, shape = CircleShape, modifier = Modifier.clickable { onAdultMode() }) {
                    Icon(Icons.Rounded.Person, null, tint = ChildBlue, modifier = Modifier.padding(12.dp).size(24.dp))
                }
            }
            Spacer(Modifier.height(18.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF174C70)), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("رحلتك مستمرة", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("كل آية تحفظها تقرّبك من هدفك", color = Color(0xFFD8F3FF), fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$completed", color = ChildYellow, fontSize = 38.sp, fontWeight = FontWeight.ExtraBold)
                        Text(" / $goal آيات اليوم", color = Color.White, modifier = Modifier.padding(bottom = 7.dp))
                    }
                    LinearProgressIndicator(
                        progress = { if (goal == 0) 0f else completed.toFloat() / goal },
                        modifier = Modifier.fillMaxWidth().height(9.dp),
                        color = ChildYellow,
                        trackColor = Color(0xFF47718A)
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            SectionTitle("هدف الحفظ اليومي", Color(0xFF17415A))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 4, 5).forEach { n ->
                    FilterChip(selected = goal == n, onClick = { onGoal(n) }, label = { Text("$n آية") })
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onComplete,
                enabled = completed < goal,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF168A70)),
                shape = RoundedCornerShape(16.dp)
            ) { Text(if (completed < goal) "سجّل إنجاز آية ✓" else "أحسنت! أتممت هدف اليوم 🎉", fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(22.dp))
            SectionTitle("عوالم رحلتك", Color(0xFF17415A))
            StageCard("🌱", "بداية الرحلة", "ابدأ بخطوات سهلة", ChildGreen, "مفتوحة")
            StageCard("🌈", "قصار السور", "تدرّب على الحفظ والمراجعة", ChildBlue, "قريبًا")
            StageCard("🏰", "جزء عمّ", "واصل التقدم بثبات", Color(0xFFE6B84A), "مقفولة")
            Spacer(Modifier.height(16.dp))
            Text("ملاحظة: تسجيل الإنجاز هنا تجريبي ومحلي أثناء فتح التطبيق.", color = Color(0xFF647987), fontSize = 11.sp)
        }
        ChildBottomBar(selectedTab, onTab)
    }
}

@Composable
private fun StageCard(emoji: String, title: String, subtitle: String, accent: Color, status: String) {
    Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 29.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color(0xFF17384A), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(subtitle, color = Color(0xFF6D8490), fontSize = 12.sp)
            }
            Text(status, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdultHome(onChildMode: () -> Unit, selectedTab: String, onTab: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Night)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("رحلة القرآن", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("السلام عليكم 🌙", color = Ivory, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Text("اجعل لك وردًا لا ينقطع", color = Soft, fontSize = 13.sp)
                }
                Surface(color = Navy, shape = CircleShape, modifier = Modifier.clickable { onChildMode() }) {
                    Icon(Icons.Rounded.ChildCare, null, tint = Gold, modifier = Modifier.padding(12.dp).size(25.dp))
                }
            }
            Spacer(Modifier.height(22.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("إنجاز الحفظ", color = Soft, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("٠", color = Gold, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                        Text(" آية مسجلة في هذه النسخة", color = Ivory, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
                    }
                    LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Gold, trackColor = Color(0xFF34405B))
                    Spacer(Modifier.height(8.dp))
                    Text("اربط حسابك لاحقًا لحفظ تقدمك ومزامنته.", color = Soft, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            SectionTitle("خطة اليوم", Ivory)
            Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Today, null, tint = Gold)
                        Spacer(Modifier.width(10.dp))
                        Text("ورد حفظ ومراجعة", color = Ivory, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("• حدّد مقدار الحفظ الذي يناسب وقتك.", color = Soft, fontSize = 13.sp)
                    Text("• راجع ما حفظته سابقًا بانتظام.", color = Soft, fontSize = 13.sp)
                    Text("• سجّل تقدمك بعد إتمام المراجعة.", color = Soft, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            SectionTitle("أدوات رحلتك", Ivory)
            ToolCard(Icons.Rounded.MenuBook, "المصحف والتفسير", "سيتم ربط نص موثوق ومراجع")
            ToolCard(Icons.Rounded.Headphones, "استمع للقرآن", "إضافة مصادر تلاوة مرخّصة")
            ToolCard(Icons.Rounded.RecordVoiceOver, "التسميع الذكي", "ميزة صوتية قيد التطوير")
            ToolCard(Icons.Rounded.Insights, "إحصائيات التقدم", "تظهر بعد تفعيل حفظ البيانات")
            Spacer(Modifier.height(14.dp))
            Text("هذه نسخة أولية للواجهة؛ لم يتم تفعيل الصوت أو الذكاء الاصطناعي أو قاعدة البيانات بعد.", color = Soft, fontSize = 11.sp)
        }
        AdultBottomBar(selectedTab, onTab)
    }
}

@Composable
private fun SectionTitle(text: String, color: Color) {
    Text(text, color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 10.dp))
}

@Composable
private fun ToolCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Card(Modifier.fillMaxWidth().padding(bottom = 9.dp), colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Gold, modifier = Modifier.size(27.dp))
            Spacer(Modifier.width(13.dp))
            Column {
                Text(title, color = Ivory, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Soft, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun ChildBottomBar(selected: String, onSelect: (String) -> Unit) {
    NavigationBar(containerColor = Color.White) {
        listOf("الرئيسية", "المراحل", "إنجازاتي").forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selected == item,
                onClick = { onSelect(item) },
                icon = { Icon(when (index) { 0 -> Icons.Rounded.Home; 1 -> Icons.Rounded.Explore; else -> Icons.Rounded.EmojiEvents }, null) },
                label = { Text(item, fontSize = 10.sp) }
            )
        }
    }
}

@Composable
private fun AdultBottomBar(selected: String, onSelect: (String) -> Unit) {
    NavigationBar(containerColor = Navy) {
        listOf("الرئيسية", "الحفظ", "المراجعة", "حسابي").forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selected == item,
                onClick = { onSelect(item) },
                icon = { Icon(when (index) { 0 -> Icons.Rounded.Home; 1 -> Icons.Rounded.MenuBook; 2 -> Icons.Rounded.Replay; else -> Icons.Rounded.Person }, null) },
                label = { Text(item, fontSize = 10.sp, color = Ivory) },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, unselectedIconColor = Soft, selectedTextColor = Gold, unselectedTextColor = Soft, indicatorColor = Color(0xFF293451))
            )
        }
    }
}
