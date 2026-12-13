package com.hb986.quranjourney

import android.media.MediaPlayer
import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
private val ChildBlue = Color(0xFF42BDEB)
private val ChildGreen = Color(0xFF76C893)
private val ChildYellow = Color(0xFFFFD166)

data class Surah(val number:Int,val name:String,val english:String,val ayahs:Int)
data class Ayah(val number:Int,val text:String,val numberInSurah:Int)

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
    MaterialTheme(colorScheme = darkColorScheme(background=Night,surface=Navy,primary=Gold,onPrimary=Night,onBackground=Ivory,onSurface=Ivory)) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(Modifier.fillMaxSize(),color=if(mode=="child") Color(0xFFF0FAFF) else Night) {
                when {
                    mode.isEmpty() -> WelcomeScreen({mode="child"},{mode="adult"})
                    page=="quran" -> QuranScreen(onBack={page="home"})
                    mode=="child" -> ChildHome(dailyGoal,completed,{dailyGoal=it},{completed=(completed+1).coerceAtMost(dailyGoal)},{mode="adult"},{page="quran"})
                    else -> AdultHome({mode="child"},{page="quran"})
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
private fun ChildHome(goal:Int,completed:Int,onGoal:(Int)->Unit,onComplete:()->Unit,onAdult:()->Unit,onQuran:()->Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFFF0FAFF)).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            Column { Text("أهلًا يا بطل! ⭐",color=Color(0xFF17415A),fontSize=25.sp,fontWeight=FontWeight.ExtraBold);Text("جاهز نكمل رحلة القرآن؟",color=Color(0xFF557080)) }
            IconButton(onClick=onAdult){Icon(Icons.Rounded.Person,null,tint=ChildBlue)}
        }
        Spacer(Modifier.height(18.dp))
        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF174C70)),shape=RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text("رحلتك مستمرة",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold)
                Text("$completed / $goal آيات اليوم",color=ChildYellow,fontSize=24.sp,fontWeight=FontWeight.Bold)
                LinearProgressIndicator(progress={completed.toFloat()/goal},modifier=Modifier.fillMaxWidth().height(9.dp),color=ChildYellow)
            }
        }
        Spacer(Modifier.height(18.dp)); SectionTitle("هدف الحفظ اليومي",Color(0xFF17415A))
        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(1,2,4,5).forEach{FilterChip(selected=goal==it,onClick={onGoal(it)},label={Text("$it آية")})}}
        Button(onClick=onComplete,enabled=completed<goal,modifier=Modifier.fillMaxWidth().padding(top=10.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF168A70))){Text("سجّل إنجاز آية")}
        Spacer(Modifier.height(20.dp)); SectionTitle("المصحف",Color(0xFF17415A))
        Card(Modifier.fillMaxWidth().clickable{onQuran()},colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){
            Row(Modifier.padding(18.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Rounded.MenuBook,null,tint=ChildBlue,modifier=Modifier.size(32.dp));Spacer(Modifier.width(12.dp));Column{Text("افتح المصحف الشريف",color=Color(0xFF17384A),fontWeight=FontWeight.Bold);Text("114 سورة مع التلاوة",color=Color(0xFF6D8490),fontSize=12.sp)}}
        }
        Spacer(Modifier.height(18.dp)); SectionTitle("عوالم رحلتك",Color(0xFF17415A))
        StageCard("🌱","بداية الرحلة","ابدأ بخطوات سهلة",ChildGreen,"مفتوحة")
        StageCard("🌈","قصار السور","تدرّب على الحفظ والمراجعة",ChildBlue,"قريبًا")
        StageCard("🏰","جزء عمّ","واصل التقدم بثبات",Color(0xFFE6B84A),"مقفولة")
        Text("الإنجاز اليومي في هذه النسخة يُحفظ أثناء الجلسة فقط.",color=Color(0xFF647987),fontSize=11.sp)
    }
}

@Composable
private fun AdultHome(onChild:()->Unit,onQuran:()->Unit) {
    Column(Modifier.fillMaxSize().background(Night).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            Column { Text("رحلة القرآن",color=Gold,fontSize=13.sp,fontWeight=FontWeight.Bold);Text("السلام عليكم 🌙",color=Ivory,fontSize=26.sp,fontWeight=FontWeight.Bold);Text("اجعل لك وردًا لا ينقطع",color=Soft,fontSize=13.sp) }
            IconButton(onClick=onChild){Icon(Icons.Rounded.ChildCare,null,tint=Gold)}
        }
        Spacer(Modifier.height(22.dp))
        Card(colors=CardDefaults.cardColors(containerColor=Navy),shape=RoundedCornerShape(22.dp)){
            Column(Modifier.padding(20.dp)){Text("ابدأ وردك اليوم",color=Ivory,fontSize=20.sp,fontWeight=FontWeight.Bold);Text("اقرأ، استمع، ثم تابع حفظك ومراجعتك.",color=Soft,fontSize=13.sp);Button(onClick=onQuran,modifier=Modifier.fillMaxWidth().padding(top=12.dp)){Icon(Icons.Rounded.MenuBook,null);Spacer(Modifier.width(8.dp));Text("فتح المصحف")}}
        }
        Spacer(Modifier.height(20.dp));SectionTitle("أدوات رحلتك",Ivory)
        ToolCard(Icons.Rounded.MenuBook,"المصحف الشريف","قراءة نص القرآن بالرسم العثماني")
        ToolCard(Icons.Rounded.Headphones,"التلاوة","استمع لتلاوة سورة كاملة")
        ToolCard(Icons.Rounded.Replay,"المراجعة","راجع ما قرأته بنفسك")
        ToolCard(Icons.Rounded.Insights,"متابعة التقدم","سجل القراءة على هذا الجهاز")
        Spacer(Modifier.height(12.dp));Text("المحفظ الصوتي الذكي والتجويد والمزامنة السحابية غير مفعّلة في هذه النسخة.",color=Soft,fontSize=11.sp)
    }
}

@Composable
private fun QuranScreen(onBack:()->Unit) {
    val context= LocalContext.current
    val prefs=context.getSharedPreferences("quran_journey",Context.MODE_PRIVATE)
    var surahs by remember { mutableStateOf<List<Surah>>(emptyList()) }
    var verses by remember { mutableStateOf<List<Ayah>>(emptyList()) }
    var selected by remember { mutableStateOf<Surah?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var playing by remember { mutableStateOf(false) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var savedSurah by remember { mutableIntStateOf(prefs.getInt("last_surah",1)) }
    var savedAyah by remember { mutableIntStateOf(prefs.getInt("last_ayah",1)) }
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
            else LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp)) {
                items(surahs){s->Card(Modifier.fillMaxWidth().clickable{selected=s},colors=CardDefaults.cardColors(containerColor=Navy),shape=RoundedCornerShape(14.dp)){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){Text(s.number.toString(),color=Gold,fontWeight=FontWeight.Bold);Spacer(Modifier.width(14.dp));Column(Modifier.weight(1f)){Text(s.name,color=Ivory,fontWeight=FontWeight.Bold,fontSize=18.sp);Text(s.english+" • "+s.ayahs+" آية",color=Soft,fontSize=11.sp)};Icon(Icons.Rounded.ChevronLeft,null,tint=Gold)}}}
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
                    val scope = rememberCoroutineScope()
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
