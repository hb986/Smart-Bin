package com.hb986.quranjourney

import android.media.MediaPlayer
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Night = Color(0xFF0B0F1A)
private val Navy = Color(0xFF101935)
private val Gold = Color(0xFFD4AF37)
private val Ivory = Color(0xFFF7F3E8)
private val Soft = Color(0xFFAAA694)
private val ChildBlue = Color(0xFF5BA99A)
private val ChildGreen = Color(0xFF76C893)
private val ChildYellow = Color(0xFFFFD166)

data class Surah(val number:Int,val name:String,val english:String,val ayahs:Int)
data class Ayah(val number:Int,val text:String,val numberInSurah:Int)
data class JourneyStage(val id:Int,val title:String,val subtitle:String,val surah:Int,val ayah:Int,val emoji:String,val color:Color)
private val JourneyStages = listOf(
    JourneyStage(1,"بداية النور","سورة الفاتحة • الآية 1",1,1,"🌟",Color(0xFFFFC857)),JourneyStage(2,"الحمد لله","سورة الفاتحة • الآية 2",1,2,"🌼",Color(0xFF72C9A3)),JourneyStage(3,"الرحمن الرحيم","سورة الفاتحة • الآية 3",1,3,"🌈",Color(0xFF67B7E8)),JourneyStage(4,"مالك يوم الدين","سورة الفاتحة • الآية 4",1,4,"🌙",Color(0xFFB39DDB)),JourneyStage(5,"إياك نعبد","سورة الفاتحة • الآية 5",1,5,"🕌",Color(0xFFFFA86B)),JourneyStage(6,"اهدنا الصراط","سورة الفاتحة • الآية 6",1,6,"🧭",Color(0xFF7BC8D6)),JourneyStage(7,"طريق الهداية","سورة الفاتحة • الآية 7",1,7,"🏆",Color(0xFFFFC857)),JourneyStage(8,"قل هو الله أحد","سورة الإخلاص • الآية 1",112,1,"💎",Color(0xFF67B7E8)),JourneyStage(9,"الله الصمد","سورة الإخلاص • الآية 2",112,2,"🌻",Color(0xFF72C9A3)),JourneyStage(10,"لم يلد ولم يولد","سورة الإخلاص • الآية 3",112,3,"⭐",Color(0xFFB39DDB)),JourneyStage(11,"ولم يكن له كفوًا أحد","سورة الإخلاص • الآية 4",112,4,"🎉",Color(0xFFFFA86B)),JourneyStage(12,"قل أعوذ برب الفلق","سورة الفلق • الآية 1",113,1,"🌅",Color(0xFFFFC857)),JourneyStage(13,"من شر ما خلق","سورة الفلق • الآية 2",113,2,"🛡️",Color(0xFF72C9A3)),JourneyStage(14,"ومن شر غاسق","سورة الفلق • الآية 3",113,3,"🌙",Color(0xFF67B7E8)),JourneyStage(15,"ومن شر النفاثات","سورة الفلق • الآية 4",113,4,"🌷",Color(0xFFB39DDB))
)

private suspend fun getJson(path:String): JSONObject = withContext(Dispatchers.IO) {
    val connection = (URL("https://api.alquran.cloud/v1/$path").openConnection() as HttpURLConnection)
    connection.connectTimeout = 15000
    connection.readTimeout = 20000
    connection.requestMethod = "GET"
    try {
        val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        JSONObject(body)
    } finally { connection.disconnect() }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { QuranJourneyApp() }
    }
}

@Composable
private fun QuranJourneyApp() {
    var mode by remember { mutableStateOf("") }
    var page by remember { mutableStateOf("home") }
    var dailyGoal by remember { mutableIntStateOf(4) }
    var completed by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("quran_journey", Context.MODE_PRIVATE) }
    var completedStages by remember { mutableStateOf(prefs.getStringSet("completed_stages", emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()) }
    var selectedStage by remember { mutableStateOf(JourneyStages.first()) }
    MaterialTheme(colorScheme = darkColorScheme(background=Night,surface=Navy,primary=Gold,onPrimary=Night,onBackground=Ivory,onSurface=Ivory)) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(Modifier.fillMaxSize(),color=if(mode=="child") Color(0xFFF5F1E6) else Night) {
                when {
                    mode.isEmpty() -> WelcomeScreen({mode="child"},{mode="adult"})
                    page=="quran" -> QuranScreen(onBack={page="home"})
                    page=="tasmee" -> RecitationScreen(onBack={page=if(mode=="child") "lesson" else "home"}, initialSurah=selectedStage.surah, initialAyah=if(page=="tasmee") selectedStage.ayah else null, onPassed={completedStages=completedStages+selectedStage.id;prefs.edit().putStringSet("completed_stages",completedStages.map{it.toString()}.toSet()).apply();page="stageMap"})
                    page=="stageMap" -> StageMapScreen(completedStages,{page="home"},{selectedStage=it;page="lesson"})
                    page=="lesson" -> StageLessonScreen(selectedStage,completedStages.contains(selectedStage.id),{page="stageMap"},{page="tasmee"},{completedStages=completedStages+selectedStage.id;prefs.edit().putStringSet("completed_stages",completedStages.map{it.toString()}.toSet()).apply();page="stageMap"})
                    mode=="child" -> ChildHome(dailyGoal,completed,completedStages.size,{dailyGoal=it},{completed=(completed+1).coerceAtMost(dailyGoal)},{mode="adult"},{page="quran"},{page="stageMap"})
                    else -> AdultHome(completedStages.size,{mode="child"},{page="quran"},{page="tasmee"},{page="stageMap"})
                }
            }
        }
    }
}

@Composable
private fun WelcomeScreen(onChild:()->Unit,onAdult:()->Unit) {
    Column(Modifier.fillMaxSize().background(Night).padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
        Box(Modifier.size(104.dp).background(Color(0xFF1C2945),CircleShape),contentAlignment=Alignment.Center) { Icon(Icons.Rounded.MenuBook,null,tint=Gold,modifier=Modifier.size(56.dp)) }
        Spacer(Modifier.height(22.dp))
        Text("رحلة القرآن",color=Ivory,fontSize=32.sp,fontWeight=FontWeight.Bold)
        Text("خطوة صغيرة كل يوم… وأثر يبقى العمر كله",color=Soft,fontSize=14.sp,textAlign=TextAlign.Center)
        Spacer(Modifier.height(42.dp))
        ModeCard("أنا طفل","ابدأ مغامرة الحفظ واجمع نجوم الإنجاز",ChildBlue,Icons.Rounded.EmojiEvents,onChild)
        Spacer(Modifier.height(16.dp))
        ModeCard("أنا شخص بالغ","خطة هادئة للحفظ والمراجعة والمتابعة",Gold,Icons.Rounded.School,onAdult)
    }
}

@Composable
private fun ModeCard(title:String,subtitle:String,accent:Color,icon:androidx.compose.ui.graphics.vector.ImageVector,onClick:()->Unit) {
    Card(Modifier.fillMaxWidth().clickable{onClick()},colors=CardDefaults.cardColors(containerColor=Navy),shape=RoundedCornerShape(22.dp)) {
        Row(Modifier.fillMaxWidth().padding(20.dp),verticalAlignment=Alignment.CenterVertically) {
            Icon(icon,null,tint=accent,modifier=Modifier.size(38.dp)); Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)){Text(title,color=Ivory,fontSize=20.sp,fontWeight=FontWeight.Bold);Text(subtitle,color=Soft,fontSize=12.sp)}
            Icon(Icons.Rounded.ChevronLeft,null,tint=accent)
        }
    }
}

@Composable
private fun ChildHome(goal:Int,completed:Int,stageCount:Int,onGoal:(Int)->Unit,onComplete:()->Unit,onAdult:()->Unit,onQuran:()->Unit,onTasmee:()->Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFFF0FAFF)).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            Column { Text("أهلًا يا بطل! ⭐",color=Color(0xFF173B32),fontSize=25.sp,fontWeight=FontWeight.ExtraBold);Text("جاهز نكمل رحلة القرآن؟",color=Color(0xFF70877C)) }
            IconButton(onClick=onAdult){Icon(Icons.Rounded.Person,null,tint=ChildBlue)}
        }
        Spacer(Modifier.height(18.dp))
        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF2C8176)),shape=RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text("رحلتك مستمرة",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold)
                Text("$completed / $goal آيات اليوم",color=ChildYellow,fontSize=24.sp,fontWeight=FontWeight.Bold)
                LinearProgressIndicator(progress={completed.toFloat()/goal},modifier=Modifier.fillMaxWidth().height(9.dp),color=ChildYellow)
            }
        }
        Spacer(Modifier.height(18.dp)); SectionTitle("هدف الحفظ اليومي",Color(0xFF17415A))
        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(1,2,4,5).forEach{FilterChip(selected=goal==it,onClick={onGoal(it)},label={Text("$it آية")})}}
        Button(onClick=onComplete,enabled=completed<goal,modifier=Modifier.fillMaxWidth().padding(top=10.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF2D8877))){Text("سجّل إنجاز آية")}
        Spacer(Modifier.height(20.dp)); SectionTitle("المصحف",Color(0xFF17415A))
        Card(Modifier.fillMaxWidth().clickable{onQuran()},colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){
            Row(Modifier.padding(18.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Rounded.MenuBook,null,tint=ChildBlue,modifier=Modifier.size(32.dp));Spacer(Modifier.width(12.dp));Column{Text("افتح المصحف الشريف",color=Color(0xFF17384A),fontWeight=FontWeight.Bold);Text("114 سورة مع التلاوة",color=Color(0xFF6D8490),fontSize=12.sp)}}
        }
        Spacer(Modifier.height(20.dp))
        Card(Modifier.fillMaxWidth().clickable{onTasmee()},colors=CardDefaults.cardColors(containerColor=Color(0xFF168A70)),shape=RoundedCornerShape(22.dp)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Rounded.Mic,null,tint=Color.White,modifier=Modifier.size(30.dp));Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text("جرّب التسميع",color=Color.White,fontWeight=FontWeight.Bold);Text("اسمع الآية وكررها بصوتك",color=Color.White.copy(alpha=.85f),fontSize=12.sp)}}}
        Spacer(Modifier.height(20.dp));Card(Modifier.fillMaxWidth().clickable{onTasmee()},colors=CardDefaults.cardColors(containerColor=Color(0xFFFFF0D4)),shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(17.dp)){Text("🏅 إنجازك في رحلة الحفظ",color=Color(0xFF81551D),fontWeight=FontWeight.Bold);Text("$stageCount من ${JourneyStages.size} مرحلة مكتملة",color=Color(0xFF81551D),fontSize=13.sp)}}
        Button(onClick=onTasmee,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF168A70))){Text("ابدأ التسميع الصوتي")}
        Text("الإنجاز اليومي في هذه النسخة يُحفظ أثناء الجلسة فقط.",color=Color(0xFF647987),fontSize=11.sp)
    }
}

@Composable
private fun AdultHome(stageCount:Int,onChild:()->Unit,onQuran:()->Unit,onTasmee:()->Unit,onStages:()->Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFF071A17)).verticalScroll(rememberScrollState()).padding(horizontal=18.dp, vertical=16.dp)) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).background(Color(0xFF173B35),CircleShape),contentAlignment=Alignment.Center) {
                    Icon(Icons.Rounded.MenuBook,null,tint=Color(0xFFE2C47A),modifier=Modifier.size(25.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text("رِحلة القرآن",color=Color(0xFFE2C47A),fontSize=19.sp,fontWeight=FontWeight.Bold)
                    Text("رفيقك في التلاوة والحفظ",color=Color(0xFF9BAFA6),fontSize=11.sp)
                }
            }
            IconButton(onClick=onChild){Icon(Icons.Rounded.ChildCare,null,tint=Color(0xFFE2C47A))}
        }
        Spacer(Modifier.height(24.dp))
        Text("السلام عليك 🌿",color=Color(0xFFF4F0E5),fontSize=27.sp,fontWeight=FontWeight.Bold)
        Text("اجعل القرآن نور يومك، ولو بآية.",color=Color(0xFF9BAFA6),fontSize=14.sp)
        Spacer(Modifier.height(20.dp))
        Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Color(0xFF153B32)),shape=RoundedCornerShape(26.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                    Column {
                        Text("وِردك اليومي",color=Color(0xFFE2C47A),fontSize=13.sp,fontWeight=FontWeight.SemiBold)
                        Text("ابدأ من حيث وصلت",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
                    }
                    Box(Modifier.size(52.dp).background(Color(0xFF285447),CircleShape),contentAlignment=Alignment.Center) {
                        Icon(Icons.Rounded.AutoStories,null,tint=Color(0xFFE2C47A),modifier=Modifier.size(29.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("افتح المصحف وتابع آخر موضع وصلت إليه.",color=Color(0xFFC0D0C8),fontSize=13.sp)
                Spacer(Modifier.height(14.dp))
                Button(onClick=onQuran,modifier=Modifier.fillMaxWidth().height(52.dp),shape=RoundedCornerShape(15.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFE2C47A),contentColor=Color(0xFF14251F))) {
                    Icon(Icons.Rounded.MenuBook,null);Spacer(Modifier.width(9.dp));Text("متابعة القراءة",fontWeight=FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Card(Modifier.weight(1f).clickable{onStages()},colors=CardDefaults.cardColors(containerColor=Color(0xFF102B26)),shape=RoundedCornerShape(19.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Icon(Icons.Rounded.Timeline,null,tint=Color(0xFFE2C47A),modifier=Modifier.size(25.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("مسار الحفظ",color=Color.White,fontWeight=FontWeight.Bold,fontSize=14.sp)
                    Text("$stageCount مرحلة مكتملة",color=Color(0xFF9BAFA6),fontSize=11.sp)
                }
            }
            Card(Modifier.weight(1f).clickable{onTasmee()},colors=CardDefaults.cardColors(containerColor=Color(0xFF102B26)),shape=RoundedCornerShape(19.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Icon(Icons.Rounded.Mic,null,tint=Color(0xFFE2C47A),modifier=Modifier.size(25.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("التسميع",color=Color.White,fontWeight=FontWeight.Bold,fontSize=14.sp)
                    Text("اختبر حفظك بصوتك",color=Color(0xFF9BAFA6),fontSize=11.sp)
                }
            }
        }
        Spacer(Modifier.height(23.dp))
        Text("مساحتك مع القرآن",color=Color(0xFFF4F0E5),fontSize=18.sp,fontWeight=FontWeight.Bold)
        Text("كل ما تحتاجه في مكان واحد",color=Color(0xFF9BAFA6),fontSize=12.sp)
        Spacer(Modifier.height(12.dp))
        HomeActionRow(Icons.Rounded.MenuBook,"المصحف الشريف","تصفح السور والآيات بالرسم العثماني",onQuran)
        HomeActionRow(Icons.Rounded.Headphones,"استمع للتلاوة","استمع إلى تلاوة السورة من داخل المصحف",onQuran)
        HomeActionRow(Icons.Rounded.Mic,"ابدأ جلسة تسميع","اقرأ بصوتك وشاهد مقارنة نصية تقريبية",onTasmee)
        HomeActionRow(Icons.Rounded.Timeline,"خطة الحفظ والمراحل","تابع تقدمك وافتح المرحلة التالية",onStages)
        Spacer(Modifier.height(16.dp))
        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF102B26)),shape=RoundedCornerShape(17.dp)) {
            Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lightbulb,null,tint=Color(0xFFE2C47A))
                Spacer(Modifier.width(10.dp))
                Text("القليل الدائم خير من الكثير المنقطع. اجعل لك وقتًا ثابتًا مع كتاب الله.",color=Color(0xFFC0D0C8),fontSize=12.sp,lineHeight=19.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("تنبيه: نتيجة التسميع آلية تقريبية ولا تُعد تصحيحًا للتجويد أو المخارج.",color=Color(0xFF84988F),fontSize=10.sp)
    }
}

@Composable
private fun HomeActionRow(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,subtitle:String,onClick:()->Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom=9.dp).clickable{onClick()},colors=CardDefaults.cardColors(containerColor=Color(0xFF102B26)),shape=RoundedCornerShape(17.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(43.dp).background(Color(0xFF1A4037),CircleShape),contentAlignment=Alignment.Center) {
                Icon(icon,null,tint=Color(0xFFE2C47A),modifier=Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title,color=Color(0xFFF4F0E5),fontWeight=FontWeight.SemiBold,fontSize=14.sp)
                Text(subtitle,color=Color(0xFF9BAFA6),fontSize=11.sp)
            }
            Icon(Icons.Rounded.ChevronLeft,null,tint=Color(0xFFE2C47A))
        }
    }
}
@Composable
private fun QuranScreen(onBack:()->Unit) {
    val context= LocalContext.current
    val prefs=context.getSharedPreferences("quran_journey",Context.MODE_PRIVATE)
    val scope = rememberCoroutineScope()
    var surahs by remember { mutableStateOf<List<Surah>>(emptyList()) }
    var verses by remember { mutableStateOf<List<Ayah>>(emptyList()) }
    var selected by remember { mutableStateOf<Surah?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var playing by remember { mutableStateOf(false) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var savedSurah by remember { mutableIntStateOf(prefs.getInt("last_surah",1)) }
    var savedAyah by remember { mutableIntStateOf(prefs.getInt("last_ayah",1)) }
    var searchQuery by remember { mutableStateOf("") }
    DisposableEffect(Unit){onDispose{player?.release();player=null}}
    LaunchedEffect(Unit) {
        try {
            val root=getJson("surah")
            val data=root.getJSONArray("data")
            surahs=(0 until data.length()).map{val o=data.getJSONObject(it);Surah(o.getInt("number"),o.getString("name"),o.getString("englishName"),o.getInt("numberOfAyahs"))}
            loading=false
            surahs.firstOrNull{it.number==savedSurah}?.let{selected=it}
        } catch(e:Exception){loading=false;error="تعذر تحميل قائمة السور. تحقق من اتصال الإنترنت."}
    }
    LaunchedEffect(selected?.number) {
        val s=selected ?: return@LaunchedEffect
        loading=true;error=""
        try {
            val data=getJson("surah/${s.number}/quran-uthmani").getJSONObject("data").getJSONArray("ayahs")
            verses=(0 until data.length()).map{val o=data.getJSONObject(it);Ayah(o.getInt("number"),o.getString("text"),o.getInt("numberInSurah"))}
            savedSurah=s.number
            prefs.edit().putInt("last_surah",s.number).apply()
            loading=false
        } catch(e:Exception){loading=false;error="تعذر تحميل السورة. حاول مرة أخرى."}
    }
    Column(Modifier.fillMaxSize().background(Night).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            IconButton(onClick=onBack){Icon(Icons.Rounded.ArrowForward,null,tint=Gold)}
            Column(Modifier.weight(1f)){Text("المصحف الشريف",color=Gold,fontSize=21.sp,fontWeight=FontWeight.Bold);Text("النص بالرسم العثماني • مصدر AlQuran Cloud",color=Soft,fontSize=10.sp)}
        }
        if(selected==null) {
            if(loading) Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){CircularProgressIndicator(color=Gold)}
            else if(error.isNotEmpty()) Text(error,color=Color(0xFFFF9B9B))
            else {
                OutlinedTextField(value=searchQuery,onValueChange={searchQuery=it},modifier=Modifier.fillMaxWidth().padding(bottom=10.dp),singleLine=true,placeholder={Text("ابحث باسم السورة أو رقمها",color=Soft)},leadingIcon={Icon(Icons.Rounded.Search,null,tint=Gold)},colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Ivory,unfocusedTextColor=Ivory,focusedBorderColor=Gold,unfocusedBorderColor=Soft))
                LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp)) {
                items(surahs.filter { it.name.contains(searchQuery,true) || it.english.contains(searchQuery,true) || it.number.toString()==searchQuery.trim() }){s->Card(Modifier.fillMaxWidth().clickable{selected=s},colors=CardDefaults.cardColors(containerColor=Navy),shape=RoundedCornerShape(14.dp)){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){Text(s.number.toString(),color=Gold,fontWeight=FontWeight.Bold);Spacer(Modifier.width(14.dp));Column(Modifier.weight(1f)){Text(s.name,color=Ivory,fontWeight=FontWeight.Bold,fontSize=18.sp);Text(s.english+" • "+s.ayahs+" آية",color=Soft,fontSize=11.sp)};Icon(Icons.Rounded.ChevronLeft,null,tint=Gold)}}}
            }
            }
        } else {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                TextButton(onClick={player?.release();player=null;playing=false;selected=null;verses=emptyList()}){Text("قائمة السور",color=Gold)}
                Spacer(Modifier.weight(1f))
                Text(selected!!.name,color=Ivory,fontSize=18.sp,fontWeight=FontWeight.Bold)
            }
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Button(onClick={
                    val s=selected!!
                    scope.launch {
                        try {
                            player?.release()
                            playing = false
                            val audio = getJson("surah/${s.number}/ar.alafasy")
                                .getJSONObject("data").getString("audio")
                            player = MediaPlayer().apply {
                                setDataSource(audio)
                                setOnPreparedListener { it.start(); playing = true }
                                setOnCompletionListener { playing = false }
                                setOnErrorListener { _, _, _ ->
                                    playing = false
                                    error = "تعذر تشغيل التلاوة. حاول مرة أخرى."
                                    true
                                }
                                prepareAsync()
                            }
                        } catch(e:Exception) {
                            error = "تعذر تشغيل التلاوة. تحقق من الإنترنت."
                        }
                    }
                },colors=ButtonDefaults.buttonColors(containerColor=Gold)){Icon(Icons.Rounded.PlayArrow,null);Text("استمع للسورة",color=Night)}
                OutlinedButton(onClick={player?.let{if(it.isPlaying){it.pause();playing=false}else{it.start();playing=true}}},enabled=player!=null){Text(if(playing)"إيقاف مؤقت" else "استكمال")}
            }
            if(error.isNotEmpty())Text(error,color=Color(0xFFFF9B9B),fontSize=12.sp)
            if(loading)Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){CircularProgressIndicator(color=Gold)}
            else LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(vertical=12.dp)) {
                items(verses){v->
                    Card(colors=CardDefaults.cardColors(containerColor=Navy),shape=RoundedCornerShape(16.dp)){
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(v.text,color=Ivory,fontSize=25.sp,lineHeight=46.sp,textAlign=TextAlign.Justify,modifier=Modifier.fillMaxWidth())
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
                                Text("﴿ ${v.numberInSurah} ﴾",color=Gold,fontSize=14.sp)
                                TextButton(onClick={savedAyah=v.numberInSurah;prefs.edit().putInt("last_ayah",savedAyah).putInt("last_surah",selected!!.number).apply()}){Icon(Icons.Rounded.Bookmark,null,tint=Gold);Text("حفظ موضع القراءة",color=Gold,fontSize=11.sp)}
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun StageCard(emoji:String,title:String,subtitle:String,accent:Color,status:String){
    Card(Modifier.fillMaxWidth().padding(bottom=10.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){
        Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Text(emoji,fontSize=29.sp);Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(title,color=Color(0xFF17384A),fontWeight=FontWeight.Bold);Text(subtitle,color=Color(0xFF6D8490),fontSize=12.sp)};Text(status,color=accent,fontSize=12.sp)}
    }
}
@Composable private fun SectionTitle(text:String,color:Color){Text(text,color=color,fontSize=18.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(bottom=10.dp))}
@Composable private fun ToolCard(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,subtitle:String){
    Card(Modifier.fillMaxWidth().padding(bottom=9.dp),colors=CardDefaults.cardColors(containerColor=Navy),shape=RoundedCornerShape(16.dp)){
        Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Icon(icon,null,tint=Gold,modifier=Modifier.size(27.dp));Spacer(Modifier.width(13.dp));Column{Text(title,color=Ivory,fontWeight=FontWeight.SemiBold);Text(subtitle,color=Soft,fontSize=11.sp)}}
    }
}


@Composable
private fun RecitationScreen(onBack:()->Unit,initialSurah:Int?=null,initialAyah:Int?=null,onPassed:()->Unit={}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var surahNumber by remember { mutableStateOf((initialSurah ?: 1).toString()) }
    var surahName by remember { mutableStateOf("") }
    var expected by remember { mutableStateOf("") }
    var transcript by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("اكتب رقم السورة وحمّل نصها قبل بدء التسميع.") }
    var loading by remember { mutableStateOf(false) }
    var listening by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf<Double?>(null) }
    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
    }
    fun normalizeArabic(value:String):String = value
        .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
        .replace("ـ", "")
        .replace(Regex("[إأآ]"), "ا")
        .replace("ى", "ي")
        .replace(Regex("[^\\u0621-\\u064A\\s]"), " ")
        .trim().replace(Regex("\\s+"), " ")
    fun similarity(a:String,b:String):Double {
        val x=normalizeArabic(a).split(" ").filter{it.isNotBlank()}
        val y=normalizeArabic(b).split(" ").filter{it.isNotBlank()}
        if(x.isEmpty()) return 0.0
        val prev=IntArray(y.size+1){it}
        for(i in 1..x.size) {
            var diagonal=prev[0]
            prev[0]=i
            for(j in 1..y.size) {
                val old=prev[j]
                prev[j]=minOf(prev[j]+1,prev[j-1]+1,diagonal+(if(x[i-1]==y[j-1]) 0 else 1))
                diagonal=old
            }
        }
        return (100.0*(maxOf(x.size,y.size)-prev[y.size]).coerceAtLeast(0)/maxOf(x.size,y.size)).coerceIn(0.0,100.0)
    }
    val permissionLauncher=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if(granted) {
            val intent=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ar-EG")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1)
            }
            try { recognizer?.startListening(intent); listening=true; status="استمع إليك الآن… اقرأ بوضوح." }
            catch(e:Exception){status="تعذر بدء التعرف على الصوت على هذا الجهاز."}
        } else status="لازم تسمح باستخدام الميكروفون علشان تبدأ التسميع."
    }
    DisposableEffect(recognizer) {
        if(recognizer!=null) recognizer.setRecognitionListener(object:RecognitionListener {
            override fun onReadyForSpeech(params:android.os.Bundle?) { listening=true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB:Float) {}
            override fun onBufferReceived(buffer:ByteArray?) {}
            override fun onEndOfSpeech() { listening=false; status="جاري تحليل القراءة…" }
            override fun onError(errorCode:Int) {
                listening=false
                status=when(errorCode) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "لم أتعرف على الكلام. جرّب مرة أخرى."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "خدمة التعرف على الصوت تحتاج اتصال إنترنت."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "إذن الميكروفون غير متاح."
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "خدمة الصوت مشغولة؛ انتظر لحظة."
                    else -> "حصلت مشكلة في التعرف على الصوت. حاول مرة أخرى."
                }
            }
            override fun onResults(results:android.os.Bundle?) {
                listening=false
                val heard=results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                transcript=heard
                score=if(expected.isNotBlank() && heard.isNotBlank()) similarity(expected,heard) else null
                status=if(heard.isBlank()) "لم يتم التقاط قراءة؛ حاول مرة أخرى." else "انتهى التسميع. النتيجة تقريبية وليست حكمًا على التجويد."
            }
            override fun onPartialResults(partialResults:android.os.Bundle?) {}
            override fun onEvent(eventType:Int,params:android.os.Bundle?) {}
        })
        onDispose { try { recognizer?.destroy() } catch(_:Exception){} }
    }
    Column(Modifier.fillMaxSize().background(Night).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            IconButton(onClick=onBack){Icon(Icons.Rounded.ArrowForward,null,tint=Gold)}
            Text("التسميع الصوتي",color=Gold,fontSize=22.sp,fontWeight=FontWeight.Bold)
        }
        Text(if(initialAyah!=null) "هذه مرحلة حفظ آية واحدة. حمّل الآية ثم سمّعها." else "اختر رقم السورة من 1 إلى 114، وحمّل نصها، ثم اقرأها بصوتك.",color=Soft,fontSize=13.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(value=surahNumber,onValueChange={surahNumber=it.filter{ch->ch.isDigit()}.take(3)},label={Text("رقم السورة (1–114)")},singleLine=true,modifier=Modifier.fillMaxWidth())
        Button(onClick={
            val n=surahNumber.toIntOrNull()
            if(n==null || n !in 1..114) status="اكتب رقم سورة صحيحًا من 1 إلى 114."
            else {
                loading=true; expected=""; transcript=""; score=null
                scope.launch {
                    try {
                        val data=getJson("surah/$n/quran-uthmani").getJSONObject("data")
                        surahName=data.getString("name")
                        val ayahs=data.getJSONArray("ayahs")
                        expected=if(initialAyah!=null && initialAyah in 1..ayahs.length()) ayahs.getJSONObject(initialAyah-1).getString("text") else (0 until ayahs.length()).joinToString(" "){ayahs.getJSONObject(it).getString("text")}
                        status="تم تحميل $surahName. ابدأ القراءة عند الاستعداد."
                    } catch(e:Exception){status="تعذر تحميل السورة. تحقق من الإنترنت."}
                    loading=false
                }
            }
        },enabled=!loading,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Gold)) {
            if(loading) CircularProgressIndicator(modifier=Modifier.size(18.dp),strokeWidth=2.dp,color=Night) else Icon(Icons.Rounded.Download,null,tint=Night)
            Spacer(Modifier.width(8.dp));Text("تحميل نص السورة",color=Night)
        }
        if(surahName.isNotBlank() && expected.isNotBlank()) Text("السورة المحددة: $surahName",color=Ivory,fontWeight=FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Button(onClick={
            if(expected.isBlank()) status="حمّل نص السورة أولًا."
            else if(recognizer==null) status="ميزة التعرف على الصوت غير متاحة على جهازك. فعّل خدمة التعرف على الكلام من إعدادات الجهاز."
            else if(ContextCompat.checkSelfPermission(context,Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED) {
                val intent=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ar-EG")
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1)
                }
                try { recognizer.startListening(intent); listening=true; status="استمع إليك الآن… اقرأ السورة." } catch(e:Exception){status="تعذر بدء الميكروفون."}
            } else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        },enabled=!listening,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF168A70))) {
            Icon(Icons.Rounded.Mic,null);Spacer(Modifier.width(8.dp));Text(if(listening)"جاري الاستماع…" else "ابدأ التسميع")
        }
        if(listening) OutlinedButton(onClick={try{recognizer?.stopListening()}catch(_:Exception){};listening=false},modifier=Modifier.fillMaxWidth()){Text("إنهاء القراءة")}
        Text(status,color=if(status.contains("تعذر")||status.contains("مشكلة")) Color(0xFFFF9B9B) else Soft,fontSize=13.sp,modifier=Modifier.padding(vertical=12.dp))
        if(transcript.isNotBlank()) {
            Text("النص الذي تعرّف عليه الجهاز",color=Gold,fontWeight=FontWeight.Bold)
            Text(transcript,color=Ivory,fontSize=18.sp,modifier=Modifier.padding(vertical=8.dp))
            score?.let { Text("مدى التشابه التقريبي: "+String.format("%.0f",it)+"%",color=if(it>=85) ChildGreen else ChildYellow,fontSize=20.sp,fontWeight=FontWeight.Bold) }
            Text("راجع النص بنفسك مع المصحف؛ قد يخطئ التعرف الصوتي في الكلمات، ولا يتم تقييم أحكام التجويد أو المخارج.",color=Soft,fontSize=12.sp)
            if(initialAyah!=null) Button(onClick=onPassed,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF168A70))){Icon(Icons.Rounded.Star,null);Spacer(Modifier.width(8.dp));Text("اعتماد المرحلة وإكمالها")}
        }
        Spacer(Modifier.height(18.dp))
        Text("الخصوصية: خدمة التعرف على الكلام في جهازك قد تعالج الصوت عبر الإنترنت وفق إعداداتها.",color=Soft,fontSize=11.sp)
    }
}


@Composable
private fun StageMapScreen(completed:Set<Int>,onBack:()->Unit,onSelect:(JourneyStage)->Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFF071A17)).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            IconButton(onClick=onBack){Icon(Icons.Rounded.ArrowForward,null,tint=Color(0xFFE2C47A))}
            Column(Modifier.weight(1f)) {
                Text("خريطة رحلة الحفظ",color=Color(0xFFF4F0E5),fontSize=24.sp,fontWeight=FontWeight.Bold)
                Text("خطوة ثابتة كل يوم تقرّبك من هدفك",color=Color(0xFF9BAFA6),fontSize=12.sp)
            }
            Text("✦ ${completed.size}",color=Color(0xFFE2C47A),fontWeight=FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF153B32)),shape=RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("رحلتك مع القرآن",color=Color(0xFFE2C47A),fontSize=19.sp,fontWeight=FontWeight.Bold)
                Text("كل محطة آية تتعلمها وتراجعها وتثبتها.",color=Color(0xFFF4F0E5),fontSize=13.sp)
                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(progress={completed.size.toFloat()/JourneyStages.size},modifier=Modifier.fillMaxWidth().height(8.dp),color=Color(0xFFE2C47A),trackColor=Color(0xFF31574D))
                Spacer(Modifier.height(7.dp))
                Text("${completed.size} من ${JourneyStages.size} مرحلة مكتملة",color=Color(0xFFB9C9C1),fontSize=11.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        JourneyStages.forEachIndexed { index, stage ->
            val unlocked=index==0 || completed.contains(JourneyStages[index-1].id)
            val done=completed.contains(stage.id)
            Row(Modifier.fillMaxWidth().padding(vertical=4.dp).padding(start=if(index%2==0) 4.dp else 52.dp,end=if(index%2==0) 52.dp else 4.dp),verticalAlignment=Alignment.CenterVertically) {
                Card(Modifier.size(66.dp).clickable(enabled=unlocked){onSelect(stage)},colors=CardDefaults.cardColors(containerColor=if(done) Color(0xFFE2C47A) else if(unlocked) Color(0xFF1D4B40) else Color(0xFF183029)),shape=CircleShape,border=androidx.compose.foundation.BorderStroke(1.dp,if(unlocked) Color(0xFFE2C47A) else Color(0xFF426258))) {
                    Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {
                        Text(if(done) "✓" else if(unlocked) stage.emoji else "🔒",color=if(done) Color(0xFF10251F) else Color(0xFFE2C47A),fontSize=if(done) 27.sp else 23.sp,fontWeight=FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stage.title,color=Color(0xFFF4F0E5),fontWeight=FontWeight.Bold,fontSize=14.sp)
                    Text(stage.subtitle,color=Color(0xFF9BAFA6),fontSize=11.sp)
                    Text(if(done) "تم إكمال المرحلة" else if(unlocked) "اضغط لبدء الدرس" else "أكمل المحطة السابقة",color=if(done) Color(0xFFE2C47A) else Color(0xFF82988E),fontSize=10.sp)
                }
            }
            if(index<JourneyStages.lastIndex) Box(Modifier.padding(start=if(index%2==0) 34.dp else 82.dp).width(2.dp).height(15.dp).background(Color(0xFF527A6D),RoundedCornerShape(2.dp)))
        }
        Spacer(Modifier.height(12.dp))
        Text("المراحل الحالية نموذج أولي يبدأ بالفاتحة والإخلاص والفلق. ستُضاف مراحل بقية القرآن تدريجيًا.",color=Color(0xFF9BAFA6),fontSize=11.sp,lineHeight=18.sp)
    }
}

@Composable
private fun StageLessonScreen(stage:JourneyStage,done:Boolean,onBack:()->Unit,onRecite:()->Unit,onComplete:()->Unit) {
    val scope=rememberCoroutineScope()
    var verse by remember(stage.id){mutableStateOf("جاري تحميل الآية…")}
    var status by remember(stage.id){mutableStateOf("")}
    var loading by remember(stage.id){mutableStateOf(true)}
    var player by remember{mutableStateOf<MediaPlayer?>(null)}
    DisposableEffect(Unit){onDispose{try{player?.release()}catch(_:Exception){}}}
    LaunchedEffect(stage.id) {
        try {
            val ayahs=getJson("surah/"+stage.surah+"/quran-uthmani").getJSONObject("data").getJSONArray("ayahs")
            verse=ayahs.getJSONObject(stage.ayah-1).getString("text")
        }
        catch(e:Exception){verse="تعذر تحميل الآية. تحقق من الإنترنت."}
        loading=false
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFEAF7F8)).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            IconButton(onClick=onBack){Icon(Icons.Rounded.ArrowForward,null,tint=Color(0xFF23566B))}
            Text("محطة "+stage.id,color=Color(0xFF17415A),fontSize=22.sp,fontWeight=FontWeight.Bold)
        }
        Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Text(stage.emoji,fontSize=42.sp)
                Text(stage.title,color=Color(0xFF17415A),fontSize=23.sp,fontWeight=FontWeight.ExtraBold)
                Text(stage.subtitle,color=Color(0xFF64818D),fontSize=12.sp)
                Spacer(Modifier.height(20.dp))
                if(loading) CircularProgressIndicator(color=Color(0xFF1E7180))
                else Text(verse,color=Color(0xFF173B35),fontSize=27.sp,lineHeight=49.sp,textAlign=TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                Text("١. استمع للآية وكررها بهدوء\n٢. حاول حفظها دون النظر\n٣. اضغط التسميع واقرأها بصوتك",color=Color(0xFF58727B),fontSize=13.sp,lineHeight=24.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick={
            scope.launch {
                try {
                    status="جاري تجهيز التلاوة…"
                    val all=getJson("surah/"+stage.surah).getJSONObject("data").getJSONArray("ayahs")
                    val globalNumber=all.getJSONObject(stage.ayah-1).getInt("number")
                    val audio=getJson("ayah/"+globalNumber+"/ar.alafasy").getJSONObject("data").getString("audio")
                    player?.release()
                    player=MediaPlayer().apply {
                        setDataSource(audio)
                        setOnPreparedListener{it.start();status="استمع للآية وكررها."}
                        setOnErrorListener{_,_,_->status="تعذر تشغيل الصوت. حاول مرة أخرى.";true}
                        prepareAsync()
                    }
                } catch(e:Exception){status="تعذر تحميل التلاوة. تحقق من الإنترنت."}
            }
        },enabled=!loading,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF1E7180))) {
            Icon(Icons.Rounded.Headphones,null);Spacer(Modifier.width(8.dp));Text("استمع للآية")
        }
        Button(onClick=onRecite,enabled=!loading,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF168A70))) {
            Icon(Icons.Rounded.Mic,null);Spacer(Modifier.width(8.dp));Text("سمّع الآية")
        }
        if(done) Text("⭐ أحسنت! أنهيت هذه المرحلة.",color=Color(0xFF27845D),fontWeight=FontWeight.Bold,modifier=Modifier.padding(10.dp))
        if(status.isNotBlank()) Text(status,color=Color(0xFF64818D),fontSize=12.sp,modifier=Modifier.padding(8.dp))
        OutlinedButton(onClick=onComplete,modifier=Modifier.fillMaxWidth(),enabled=!done){Text("أنهيت حفظ الآية وافتح المرحلة التالية")}
        Text("تأكد من مراجعة الآية من المصحف؛ إكمال المرحلة يعتمد على تأكيدك الشخصي وليس اختبارًا شرعيًا آليًا.",color=Color(0xFF64818D),fontSize=11.sp)
    }
}
