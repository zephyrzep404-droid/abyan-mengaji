package com.abyanmengaji.yukngaji

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.random.Random
import kotlinx.coroutines.launch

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
private val BookGreen = Color(0xFF0B4D2A)
private val BookGreenDark = Color(0xFF06351D)
private val BookGold = Color(0xFFC9A227)
private val PageCream = Color(0xFFFFF6D8)
private val PageCream2 = Color(0xFFF7E8B8)

private enum class Screen { Home, Jilid, Hijaiyah, Doa, Suara, Bermain }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = PageCream) {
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
    var selectedJilid by remember { mutableIntStateOf(1) }
    val cover = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val prefix = if (voice == "laki") "l" else "w"

    val goHome: () -> Unit = {
        player.stop()
        screen = Screen.Home
    }
    BackHandler(enabled = screen != Screen.Home) { goHome() }
    BackHandler(enabled = screen == Screen.Home && cover.value > 0.98f) {
        scope.launch { cover.animateTo(0f, tween(650, easing = FastOutSlowInEasing)) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PageCream, PageCream2)))
    ) {
        BookPageFrame()
        when (screen) {
            Screen.Home -> HomeScreen(
                coverProgress = cover.value,
                onJilid = { selectedJilid = it; screen = Screen.Jilid },
                onCloseCover = {
                    scope.launch { cover.animateTo(0f, tween(650, easing = FastOutSlowInEasing)) }
                },
                onMenu = { screen = it },
                onLetter = { player.play("${prefix}_${it.slug}") },
                onListen = {
                    player.playSequence(
                        listOf("alif", "ba", "ta", "tsa").map { "${prefix}_$it" }
                    )
                }
            )
            Screen.Jilid -> JilidScreen(
                selected = selectedJilid,
                onSelect = { selectedJilid = it },
                onBack = goHome,
                onListen = { jilid ->
                    player.playSequence(jilid.slugs.map { "${prefix}_$it" })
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
        if (screen == Screen.Home) {
            CoverScreen(
                progress = cover.value,
                onDragTo = { target -> scope.launch { cover.snapTo(target) } },
                onRelease = { target ->
                    scope.launch { cover.animateTo(target, tween(650, easing = FastOutSlowInEasing)) }
                }
            )
        }
    }
}

@Composable
private fun BookPageFrame() {
    Box(
        modifier = Modifier.fillMaxSize().padding(8.dp)
            .border(2.dp, BookGold.copy(alpha = 0.75f), RoundedCornerShape(18.dp))
    )
    Box(
        modifier = Modifier.fillMaxSize().padding(start = 14.dp, top = 14.dp, end = 14.dp, bottom = 14.dp)
            .border(1.dp, BookGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
    )
    // Bayangan punggung buku di kiri.
    Box(
        modifier = Modifier.fillMaxSize().width(26.dp)
            .background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.22f), Color.Transparent)))
    )
}

@Composable
private fun CoverScreen(progress: Float, onDragTo: (Float) -> Unit, onRelease: (Float) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
        var lastDrag by remember { mutableStateOf(0f) }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // Engsel di kiri: sampul membuka keluar ke kiri dan diam
                    // terbuka sebagai strip bekas buka buku, tidak hilang.
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    rotationY = -82f * progress
                    cameraDistance = 24f * density
                    shadowElevation = 18f * progress
                }
                .background(Brush.verticalGradient(listOf(BookGreen, BookGreenDark)))
                .pointerInput(widthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { lastDrag = 0f },
                        onDragEnd = {
                            val target = when {
                                lastDrag < -6f -> 1f
                                lastDrag > 6f -> 0f
                                progress > 0.35f -> 1f
                                else -> 0f
                            }
                            onRelease(target)
                        },
                        onDragCancel = { onRelease(if (progress > 0.35f) 1f else 0f) }
                    ) { change, dragAmount ->
                        change.consume()
                        lastDrag = dragAmount
                        // Geser ke kiri membuka, geser ke kanan menutup; soft mengikuti jari.
                        onDragTo((progress - dragAmount / (widthPx * 0.72f)).coerceIn(0f, 1f))
                    }
                }
                .semantics { contentDescription = "Sampul Yuk Ngaji, geser ke kiri untuk membuka" }
        ) {
            Box(
                modifier = Modifier.fillMaxSize().padding(18.dp)
                    .border(3.dp, BookGold, RoundedCornerShape(20.dp))
            )
            Box(
                modifier = Modifier.fillMaxSize().padding(28.dp)
                    .border(1.dp, Gold.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            )
            // Kilau lengkung lembaran di tengah putaran.
            val sheen = (1f - abs(progress - 0.5f) * 2f).coerceIn(0f, 1f) * 0.28f
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = sheen), Color.Transparent)))
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 42.dp, vertical = 54.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("ا ب ت ث", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Gold, maxLines = 1)
                Spacer(Modifier.height(22.dp))
                Text("Yuk!", fontSize = 58.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text("Ngaji", fontSize = 58.sp, fontWeight = FontWeight.Black, color = Gold)
                Spacer(Modifier.height(14.dp))
                Text(
                    "Belajar mengaji untuk anak",
                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(34.dp))
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Gold)
                        .clickable { onRelease(if (progress > 0.5f) 0f else 1f) }
                        .padding(horizontal = 26.dp, vertical = 15.dp)
                        .semantics { contentDescription = if (progress > 0.5f) "Tutup sampul" else "Buka sampul" }
                ) {
                    Text(
                        if (progress > 0.5f) "Tutup Sampul" else "◀ Geser / Buka Sampul",
                        fontSize = 18.sp, fontWeight = FontWeight.Black, color = BookGreenDark, maxLines = 1
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("Geser dari kanan ke kiri", fontSize = 15.sp, color = Color.White.copy(alpha = 0.9f))
            }
        }
    }
}

@Composable
private fun HomeScreen(
    coverProgress: Float,
    onJilid: (Int) -> Unit,
    onCloseCover: () -> Unit,
    onMenu: (Screen) -> Unit,
    onLetter: (Letter) -> Unit,
    onListen: () -> Unit
) {
    val jilidColors = listOf(CardGreen, CardYellow, CardBlue, CardPink, Color(0xFFB8A7E8), Color(0xFFFFB26B))
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            // Menu bergeser halus ke kanan memberi ruang bekas sampul di kiri.
            .padding(start = (20 + 46 * coverProgress).dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Daftar Isi", fontSize = 38.sp, fontWeight = FontWeight.Black, color = BookGreen)
        Text(
            "Assalamualaikum, ayo belajar mengaji",
            fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        JilidList.forEach { jilid ->
            Row(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.72f))
                    .border(1.dp, BookGold.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                    .clickable { onJilid(jilid.number) }
                    .padding(horizontal = 14.dp, vertical = 11.dp)
                    .semantics { contentDescription = "Jilid ${jilid.number}, ${jilid.title}" },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(jilidColors[jilid.number - 1]),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${jilid.number}", fontSize = 21.sp, fontWeight = FontWeight.Black, color = DarkText)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Jilid ${jilid.number}", fontSize = 19.sp, fontWeight = FontWeight.Black, color = BookGreen)
                    Text(jilid.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkText)
                }
                Text("‹", fontSize = 30.sp, fontWeight = FontWeight.Black, color = BookGold)
            }
            Spacer(Modifier.height(9.dp))
        }
        Spacer(Modifier.height(7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MenuCard("ا ب", "Hijaiyah", CardGreen, Modifier.weight(1f)) { onMenu(Screen.Hijaiyah) }
            MenuCard("✦", "Doa Pendek", CardYellow, Modifier.weight(1f)) { onMenu(Screen.Doa) }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MenuCard("♪", "Suara", CardBlue, Modifier.weight(1f)) { onMenu(Screen.Suara) }
            MenuCard("★", "Bermain", CardPink, Modifier.weight(1f)) { onMenu(Screen.Bermain) }
        }
        Spacer(Modifier.height(16.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Letters.take(4).forEach { letter ->
                    LetterCard(letter, selected = false, modifier = Modifier.weight(1f)) { onLetter(letter) }
                }
            }
        }
        Spacer(Modifier.height(15.dp))
        Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)).background(Orange)
                .clickable { onListen() }.padding(vertical = 16.dp)
                .semantics { contentDescription = "Dengarkan Huruf" },
            contentAlignment = Alignment.Center
        ) {
            Text("▶ Dengarkan Huruf", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF231100))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Tutup Sampul",
            fontSize = 16.sp, fontWeight = FontWeight.Black, color = BookGreen,
            modifier = Modifier.clip(RoundedCornerShape(999.dp))
                .border(2.dp, BookGold, RoundedCornerShape(999.dp))
                .clickable { onCloseCover() }
                .padding(horizontal = 22.dp, vertical = 10.dp)
                .semantics { contentDescription = "Tutup sampul" }
        )
        Spacer(Modifier.height(8.dp))
        Text("Tombol besar • suara jelas • tanpa iklan", fontSize = 14.sp, color = DarkText, textAlign = TextAlign.Center)
    }
}

@Composable
private fun JilidScreen(
    selected: Int,
    onSelect: (Int) -> Unit,
    onBack: () -> Unit,
    onListen: (Jilid) -> Unit
) {
    val jilid = JilidList.first { it.number == selected }
    var picked by remember(selected) { mutableStateOf<String?>(null) }
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader("Jilid ${jilid.number}", onBack)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            JilidList.forEach { item ->
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                        .background(if (item.number == selected) Gold else Color.White.copy(alpha = 0.75f))
                        .border(2.dp, if (item.number == selected) Orange else BookGold, CircleShape)
                        .clickable { onSelect(item.number) }
                        .semantics { contentDescription = "Pilih Jilid ${item.number}" },
                    contentAlignment = Alignment.Center
                ) {
                    Text("${item.number}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = BookGreen)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(22.dp)).background(BookGreen)
                .border(2.dp, BookGold, RoundedCornerShape(22.dp)).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(jilid.title, fontSize = 22.sp, fontWeight = FontWeight.Black, color = Gold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(5.dp))
            Text(jilid.pokok, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(14.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (jilid.number == 6) 2 else 4),
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(jilid.examples) { example ->
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(20.dp))
                            .background(if (picked == example) Gold else Color.White.copy(alpha = 0.78f))
                            .border(2.dp, if (picked == example) Orange else BookGold.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                            .clickable { picked = example }
                            .padding(vertical = 18.dp, horizontal = 4.dp)
                            .semantics { contentDescription = "Latihan $example" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(example, fontSize = if (jilid.number == 6) 25.sp else 34.sp,
                            fontWeight = FontWeight.Black, color = BookGreen, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
        Box(
            modifier = Modifier.align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(999.dp)).background(Orange)
                .clickable { onListen(jilid) }
                .padding(horizontal = 26.dp, vertical = 14.dp)
                .semantics { contentDescription = "Dengar pokok Jilid ${jilid.number}" }
        ) {
            Text("▶ Dengar Pokok", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF231100))
        }
        Spacer(Modifier.height(10.dp))
        Text("Halaman Jilid ${jilid.number} dari 6", fontSize = 14.sp, fontWeight = FontWeight.Bold,
            color = DarkText, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun MenuCard(symbol: String, label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .height(96.dp)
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
            color = BookGreen,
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
            color = BookGreen,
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
                .background(BookGreen.copy(alpha = 0.92f))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )
        Spacer(Modifier.height(12.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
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
                        .background(Color.White.copy(alpha = 0.78f))
                        .border(2.dp, Gold.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                        .padding(18.dp)
                ) {
                    Text(doa.title, fontSize = 24.sp, fontWeight = FontWeight.Black, color = BookGreen)
                    Spacer(Modifier.height(8.dp))
                    Text(doa.arab, fontSize = 26.sp, color = BookGreen, lineHeight = 40.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(doa.latin, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                    Spacer(Modifier.height(6.dp))
                    Text(doa.arti, fontSize = 15.sp, color = DarkText, lineHeight = 21.sp)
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
            color = DarkText,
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
                .background(BookGreen.copy(alpha = 0.92f))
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
            color = DarkText,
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
            .background(if (active) Gold.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.78f))
            .border(
                width = 4.dp,
                color = if (active) Orange else BookGold.copy(alpha = 0.65f),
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
                    .border(4.dp, BookGreen, CircleShape),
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
            Text(title, fontSize = 27.sp, fontWeight = FontWeight.Black, color = BookGreen)
        }
        Spacer(Modifier.height(8.dp))
        Text(desc, fontSize = 16.sp, color = DarkText, lineHeight = 22.sp)
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(BookGreen)
                .clickable { onPreview() }
                .padding(horizontal = 20.dp, vertical = 13.dp)
                .semantics { contentDescription = "Dengar contoh $title" }
        ) {
            Text("▶ Dengar Contoh", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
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
            color = DarkText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Mana huruf ${target.name}?",
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            color = BookGreen,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Bintang: ${"★".repeat(score.coerceAtMost(10))} ($score)",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText,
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
                                        else -> Color.White.copy(alpha = 0.82f)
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
                color = DarkText,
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
