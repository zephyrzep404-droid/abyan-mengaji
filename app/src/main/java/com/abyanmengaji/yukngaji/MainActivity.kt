package com.abyanmengaji.yukngaji

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val NightTop = Color(0xFF10294F)
private val NightBottom = Color(0xFF155E75)
private val Gold = Color(0xFFFFE08A)
private val Cream = Color(0xFFFFF8DC)
private val DarkText = Color(0xFF173333)
private val CardGreen = Color(0xFF57CC6B)
private val CardYellow = Color(0xFFFFD166)
private val CardBlue = Color(0xFF4CC9F0)
private val CardPink = Color(0xFFFF8FAB)
private val Orange = Color(0xFFF59E0B)

private enum class Screen { Home, Hijaiyah, Doa, Suara, Bermain }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = NightTop) {
                    YukNgajiApp()
                }
            }
        }
    }
}

@Composable
private fun YukNgajiApp() {
    val context = LocalContext.current
    val player = remember { SoundPlayer(context.applicationContext) }
    DisposableEffect(Unit) { onDispose { player.stop() } }
    val prefs = remember { context.getSharedPreferences("yuk_ngaji", Context.MODE_PRIVATE) }
    var voice by remember { mutableStateOf(prefs.getString("voice", "wanita") ?: "wanita") }
    var screen by remember { mutableStateOf(Screen.Home) }
    val prefix = if (voice == "laki") "l" else "w"

    val goHome: () -> Unit = {
        player.stop()
        screen = Screen.Home
    }
    BackHandler(enabled = screen != Screen.Home) { goHome() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NightTop, NightBottom)))
    ) {
        Stars()
        when (screen) {
            Screen.Home -> HomeScreen(
                onMenu = { screen = it },
                onLetter = { player.play("${prefix}_${it.slug}") },
                onListen = {
                    player.playSequence(
                        listOf("alif", "ba", "ta", "tsa").map { "${prefix}_$it" }
                    )
                }
            )
            Screen.Hijaiyah -> HijaiyahScreen(
                onBack = goHome,
                onLetter = { player.play("${prefix}_${it.slug}") }
            )
            Screen.Doa -> DoaScreen(
                onBack = goHome,
                onPlay = { player.play("${prefix}_${it.slug}") }
            )
            Screen.Suara -> SuaraScreen(
                voice = voice,
                onBack = goHome,
                onSelect = {
                    voice = it
                    prefs.edit().putString("voice", it).apply()
                },
                onPreview = { player.play("${if (it == "laki") "l" else "w"}_contoh") }
            )
            Screen.Bermain -> BermainScreen(
                onBack = goHome,
                onHear = { player.play("${prefix}_${it.slug}") }
            )
        }
    }
}

@Composable
private fun Stars() {
    val transition = rememberInfiniteTransition(label = "stars")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "starAlpha"
    )
    // Bintang di tepi saja, jauh dari judul dan teks petunjuk.
    val spots = listOf(
        6.dp to 210.dp, 378.dp to 260.dp, 6.dp to 470.dp,
        378.dp to 540.dp, 6.dp to 700.dp, 378.dp to 760.dp
    )
    spots.forEach { (x, y) ->
        Text(
            "★",
            color = Gold.copy(alpha = alpha),
            fontSize = 14.sp,
            modifier = Modifier.offset(x = x, y = y)
        )
    }
}

@Composable
private fun HomeScreen(
    onMenu: (Screen) -> Unit,
    onLetter: (Letter) -> Unit,
    onListen: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(Cream),
            contentAlignment = Alignment.Center
        ) {
            Text("☾", fontSize = 54.sp, color = NightTop)
        }
        Spacer(Modifier.height(9.dp))
        Text("Yuk! Ngaji", fontSize = 40.sp, fontWeight = FontWeight.Black, color = Gold)
        Text(
            "Assalamualaikum, Ayo Belajar!",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(15.dp), modifier = Modifier.fillMaxWidth()) {
            MenuCard("ا ب", "Hijaiyah", CardGreen, Modifier.weight(1f)) { onMenu(Screen.Hijaiyah) }
            MenuCard("✦", "Doa Pendek", CardYellow, Modifier.weight(1f)) { onMenu(Screen.Doa) }
        }
        Spacer(Modifier.height(15.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(15.dp), modifier = Modifier.fillMaxWidth()) {
            MenuCard("♪", "Suara", CardBlue, Modifier.weight(1f)) { onMenu(Screen.Suara) }
            MenuCard("★", "Bermain", CardPink, Modifier.weight(1f)) { onMenu(Screen.Bermain) }
        }
        Spacer(Modifier.height(19.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Letters.take(4).forEach { letter ->
                LetterCard(letter, selected = false, modifier = Modifier.weight(1f)) {
                    onLetter(letter)
                }
            }
        }
        Spacer(Modifier.height(17.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(999.dp))
                .background(Orange)
                .clickable { onListen() }
                .padding(vertical = 18.dp)
                .semantics { contentDescription = "Dengarkan Huruf" },
            contentAlignment = Alignment.Center
        ) {
            Text("▶ Dengarkan Huruf", fontSize = 21.sp, fontWeight = FontWeight.Black, color = Color(0xFF231100))
        }
        Spacer(Modifier.height(11.dp))
        Text(
            "Tombol besar • suara jelas • tanpa iklan",
            fontSize = 15.sp,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MenuCard(symbol: String, label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .height(118.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(color)
            .clickable { onClick() }
            .padding(8.dp)
            .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(symbol, fontSize = 40.sp, fontWeight = FontWeight.Black, color = DarkText)
        Text(label, fontSize = 21.sp, fontWeight = FontWeight.Black, color = DarkText)
    }
}

@Composable
private fun LetterCard(letter: Letter, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    // Kartu tidak membesar: terpilih ditandai warna + garis tepi, tidak menimpa tetangga.
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(23.dp))
            .background(if (selected) Gold else Cream)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) Orange else Color(0xFFB8C9C9),
                shape = RoundedCornerShape(23.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 2.dp)
            .semantics { contentDescription = "Huruf ${letter.name}" },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(letter.arab, fontSize = 42.sp, fontWeight = FontWeight.Black, color = Color(0xFF0B4D2A), maxLines = 1)
        Text(
            letter.name,
            fontSize = if (letter.name.length > 5) 12.sp else 15.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF10294F),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun ScreenHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "‹",
            fontSize = 40.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            modifier = Modifier
                .clip(CircleShape)
                .clickable { onBack() }
                .padding(horizontal = 14.dp)
                .semantics { contentDescription = "Kembali" }
        )
        Text(
            title,
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            color = Gold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(52.dp))
    }
}

@Composable
private fun HijaiyahScreen(onBack: () -> Unit, onLetter: (Letter) -> Unit) {
    var selected by remember { mutableStateOf<Letter?>(null) }
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader("Huruf Hijaiyah", onBack)
        Text(
            selected?.let { "${it.name} — ${it.hint}" } ?: "Ketuk huruf untuk mendengar namanya",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(Letters) { letter ->
                LetterCard(letter, selected = selected?.slug == letter.slug) {
                    selected = letter
                    onLetter(letter)
                }
            }
        }
    }
}

@Composable
private fun DoaScreen(onBack: () -> Unit, onPlay: (Doa) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader("Doa Pendek", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(DoaList) { doa ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(2.dp, Gold.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                        .padding(18.dp)
                ) {
                    Text(doa.title, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Gold)
                    Spacer(Modifier.height(8.dp))
                    Text(doa.arab, fontSize = 26.sp, color = Color.White, lineHeight = 40.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(doa.latin, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(doa.arti, fontSize = 15.sp, color = Color.White.copy(alpha = 0.88f), lineHeight = 21.sp)
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Orange)
                            .clickable { onPlay(doa) }
                            .padding(horizontal = 22.dp, vertical = 13.dp)
                            .semantics { contentDescription = "Dengarkan ${doa.title}" }
                    ) {
                        Text("▶ Dengarkan Doa", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF231100))
                    }
                }
            }
            item { Spacer(Modifier.height(18.dp)) }
        }
    }
}

@Composable
private fun SuaraScreen(
    voice: String,
    onBack: () -> Unit,
    onSelect: (String) -> Unit,
    onPreview: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenHeader("Pilih Suara", onBack)
        Text(
            "Pilih satu suara untuk ejaan huruf hijaiyah.\nKeduanya terpisah, tidak digabung.",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(18.dp))
        VoiceCard(
            title = "Wanita Ceria",
            desc = "Suara wanita nomor 2, cerah dan ramah untuk anak.",
            active = voice == "wanita",
            onSelect = { onSelect("wanita") },
            onPreview = { onPreview("wanita") }
        )
        VoiceCard(
            title = "Laki-laki Hangat",
            desc = "Suara laki-laki nomor 1, tenang dan hangat.",
            active = voice == "laki",
            onSelect = { onSelect("laki") },
            onPreview = { onPreview("laki") }
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .padding(15.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Suara terpilih: ${if (voice == "laki") "Laki-laki Hangat" else "Wanita Ceria"}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
        Text(
            "Pilihan tersimpan di Pengaturan",
            fontSize = 15.sp,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun VoiceCard(
    title: String,
    desc: String,
    active: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(if (active) Gold.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.12f))
            .border(
                width = 4.dp,
                color = if (active) Gold else Color.White.copy(alpha = 0.4f),
                shape = RoundedCornerShape(30.dp)
            )
            .clickable { onSelect() }
            .padding(20.dp)
            .semantics { contentDescription = title }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .border(4.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (active) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Gold)
                    )
                }
            }
            Spacer(Modifier.size(12.dp))
            Text(title, fontSize = 27.sp, fontWeight = FontWeight.Black, color = Color.White)
        }
        Spacer(Modifier.height(8.dp))
        Text(desc, fontSize = 16.sp, color = Color.White.copy(alpha = 0.92f), lineHeight = 22.sp)
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White)
                .clickable { onPreview() }
                .padding(horizontal = 20.dp, vertical = 13.dp)
                .semantics { contentDescription = "Dengar contoh $title" }
        ) {
            Text("▶ Dengar Contoh", fontSize = 18.sp, fontWeight = FontWeight.Black, color = NightTop)
        }
    }
}

@Composable
private fun BermainScreen(onBack: () -> Unit, onHear: (Letter) -> Unit) {
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<String?>(null) }
    val target = remember(round) { Letters[Random.nextInt(Letters.size)] }
    val options = remember(round) {
        (listOf(target) + Letters.filter { it.slug != target.slug }.shuffled().take(3)).shuffled()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenHeader("Bermain", onBack)
        Text(
            "Tebak hurufnya ya!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Mana huruf ${target.name}?",
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            color = Gold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Bintang: ${"★".repeat(score.coerceAtMost(10))} ($score)",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(999.dp))
                .background(CardBlue)
                .clickable { onHear(target) }
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .semantics { contentDescription = "Dengarkan nama huruf" }
        ) {
            Text("♪ Dengarkan", fontSize = 20.sp, fontWeight = FontWeight.Black, color = DarkText)
        }
        Spacer(Modifier.height(18.dp))
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { letter ->
                        val isPicked = picked == letter.slug
                        val isRight = letter.slug == target.slug
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(26.dp))
                                .background(
                                    when {
                                        picked != null && isRight -> CardGreen
                                        isPicked -> CardPink
                                        else -> Color.White
                                    }
                                )
                                .clickable(enabled = picked == null) {
                                    picked = letter.slug
                                    if (isRight) score++
                                }
                                .padding(vertical = 18.dp)
                                .semantics { contentDescription = "Pilihan huruf ${letter.name}" },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(letter.arab, fontSize = 56.sp, fontWeight = FontWeight.Black, color = Color(0xFF17633A))
                        }
                    }
                }
            }
        }
        if (picked != null) {
            Spacer(Modifier.height(16.dp))
            Text(
                if (picked == target.slug) "Hebat! Benar, itu huruf ${target.name} ★"
                else "Belum tepat. Itu huruf ${target.name}, coba lagi ya.",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Orange)
                    .clickable {
                        picked = null
                        round++
                    }
                    .padding(horizontal = 28.dp, vertical = 15.dp)
                    .semantics { contentDescription = "Soal berikutnya" }
            ) {
                Text("Soal Berikutnya ▶", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF231100))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
