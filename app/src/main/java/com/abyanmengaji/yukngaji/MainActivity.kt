package com.abyanmengaji.yukngaji

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import kotlinx.coroutines.launch
import kotlin.random.Random

private val Gold = Color(0xFFFFE08A)
private val Cream = Color(0xFFFFF3D6)
private val Brown = Color(0xFF6B3F1D)
private val BrownSoft = Color(0xFF8A5A2B)
private val DarkText = BrownSoft
private val CardGreen = Color(0xFF57CC6B)
private val CardYellow = Color(0xFFFFD166)
private val CardBlue = Color(0xFF4CC9F0)
private val CardPink = Color(0xFFFF8FAB)
private val Orange = Color(0xFFF59E0B)
private val BookGreen = Color(0xFF0B4D2A)
private val BookGreenDark = Color(0xFF06351D)
private val BookGold = Color(0xFFC9A227)
private val PageCream = Color.White

// Putih sebagai gambar bitmap, bukan warna: mode gelap paksa HP conk
// membalik permukaan putih berwarna menjadi hitam (terbukti di
// screenshot v0.6.0/v0.7.0), sedangkan gambar/foto tidak dibalik.
@Composable
private fun Modifier.whitePage(): Modifier =
    this.paint(painterResource(R.drawable.putih), contentScale = ContentScale.FillBounds)

private enum class Screen { Home, Jilid, Hijaiyah, Doa, Suara, Bermain }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    background = Color.White, surface = Color.White,
                    onBackground = Brown, onSurface = Brown
                )
            ) {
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
    var coverOpen by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    // Sekali geser langsung terbuka/tertutup penuh: selama digeser
    // sampul menempel jari 1:1 tanpa redaman lambat, lepas jari
    // diteruskan cepat (320 ms) sampai ujung, tidak perlahan.
    val animateCover: (Boolean) -> Unit = { open ->
        coverOpen = open
        scope.launch {
            cover.animateTo(if (open) 1f else 0f, tween(320, easing = FastOutSlowInEasing))
        }
    }
    val prefix = if (voice == "laki") "l" else "w"

    val goHome: () -> Unit = {
        player.stop()
        screen = Screen.Home
    }
    BackHandler(enabled = screen != Screen.Home) { goHome() }
    BackHandler(enabled = screen == Screen.Home && coverOpen) {
        animateCover(false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .whitePage()
    ) {
        BookPageFrame()
        when (screen) {
            Screen.Home -> HomeScreen(
                coverProgress = cover.value,
                onJilid = { selectedJilid = it; screen = Screen.Jilid },
                onCloseCover = { animateCover(false) },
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
                onSelect = {
                    player.stop()
                    selectedJilid = it
                },
                onBack = goHome,
                onCell = { jilid, index ->
                    player.play("${prefix}_${jilid.slugs[index]}")
                },
                onListen = { jilid ->
                    // Jujur: membaca semua contoh halaman ini berurutan,
                    // kanan ke kiri, bukan hanya nama huruf pokok.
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
        if (screen == Screen.Home && coverOpen) {
            // Sampul sudah hilang penuh; tepi kiri tetap bisa digeser
            // ke kanan untuk menutup sampul lagi (geser dua arah).
            var edgeDrag by remember { mutableFloatStateOf(0f) }
            Box(
                modifier = Modifier.align(Alignment.CenterStart).fillMaxHeight().width(36.dp)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { edgeDrag = 0f },
                            onDragEnd = {
                                if (edgeDrag > 72f) animateCover(false)
                            },
                            onDragCancel = { }
                        ) { change, dragAmount ->
                            change.consume()
                            edgeDrag += dragAmount
                        }
                    }
                    .semantics { contentDescription = "Geser ke kanan untuk menutup sampul" }
            )
        }
        if (screen == Screen.Home) {
            CoverScreen(
                progress = cover.value,
                onDragTo = { target -> scope.launch { cover.snapTo(target) } },
                onRelease = { open -> animateCover(open) }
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
            .background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.10f), Color.Transparent)))
    )
}

@Composable
private fun CoverScreen(progress: Float, onDragTo: (Float) -> Unit, onRelease: (Boolean) -> Unit) {
    // Sesudah terbuka penuh sampul benar-benar hilang, tidak ada strip
    // bekas sampul di kiri. Menutup lagi lewat geser tepi kiri ke kanan
    // atau tombol Tutup Sampul di Daftar Isi.
    if (progress >= 0.999f) return
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
        var startProgress by remember { mutableFloatStateOf(0f) }
        // Nilai terbaru tanpa me-restart gesture: pointerInput tidak
        // boleh bergantung pada progress, itu yang membuat geseran
        // v0.7.0 terasa perlahan dan harus berkali-kali.
        val currentProgress by rememberUpdatedState(progress)
        var totalDrag by remember { mutableFloatStateOf(0f) }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // Sampul bergeser keluar ke kiri menempel jari 1:1,
                    // lalu hilang penuh sesudah sekali geser.
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    rotationY = -16f * progress
                    translationX = -progress * widthPx * 1.02f
                    cameraDistance = 24f * density
                    shadowElevation = 18f * progress
                }
                .background(Color(0xFF0A1F3C))
                .pointerInput(widthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            totalDrag = 0f
                            startProgress = currentProgress
                        },
                        onDragEnd = {
                            // Sekali geser berarti penuh: geseran kiri
                            // yang jelas langsung membuka penuh,
                            // geseran kanan langsung menutup penuh.
                            val open = when {
                                totalDrag < -72f -> true
                                totalDrag > 72f -> false
                                else -> currentProgress > 0.5f
                            }
                            onRelease(open)
                        },
                        onDragCancel = { onRelease(currentProgress > 0.5f) }
                    ) { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                        // Geser kanan ke kiri membuka, sebaliknya
                        // menutup; sampul menempel jari 1:1.
                        onDragTo((startProgress - totalDrag / widthPx).coerceIn(0f, 1f))
                    }
                }
                .semantics { contentDescription = "Sampul Yuk Ngaji, geser dari kanan ke kiri untuk membuka" }
        ) {
            // Foto referensi kiriman conk menjadi sampul awal persis.
            Image(
                painter = painterResource(R.drawable.sampul_referensi),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Column(
                modifier = Modifier.fillMaxSize()
                    .padding(horizontal = 58.dp, vertical = 64.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Keluarga varian 2 di tengah gerbang mihrab: ibu
                // berkerudung memeluk anak berpeci hijau zamrud, ayah
                // tersenyum. Tanpa teks Arab di atas judul.
                Image(
                    painter = painterResource(R.drawable.keluarga_varian2),
                    contentDescription = "Ibu, ayah, dan anak tersenyum",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.width(205.dp).aspectRatio(620f / 716f)
                        .clip(RoundedCornerShape(topStart = 96.dp, topEnd = 96.dp, bottomStart = 24.dp, bottomEnd = 24.dp))
                        .border(
                            2.dp, BookGold,
                            RoundedCornerShape(topStart = 96.dp, topEnd = 96.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
                        )
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    "Yuk! Ngaji",
                    fontSize = 38.sp, fontWeight = FontWeight.Black, color = Gold,
                    maxLines = 1, softWrap = false, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Belajar mengaji\nuntuk anak",
                    fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White,
                    textAlign = TextAlign.Center, lineHeight = 23.sp
                )
                Spacer(Modifier.height(26.dp))
                Text(
                    "◀ Geser dari kanan ke kiri",
                    fontSize = 15.sp, fontWeight = FontWeight.Black, color = Gold,
                    maxLines = 1, softWrap = false,
                    modifier = Modifier.clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF0A1F3C).copy(alpha = 0.85f))
                        .border(1.dp, BookGold.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 18.dp, vertical = 9.dp)
                )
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
            .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Daftar Isi", fontSize = 38.sp, fontWeight = FontWeight.Black, color = Brown)
        Text(
            "Assalamualaikum, ayo belajar mengaji",
            fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        JilidList.forEach { jilid ->
            Row(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .whitePage()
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
                    Text("Jilid ${jilid.number}", fontSize = 19.sp, fontWeight = FontWeight.Black, color = Brown)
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
            fontSize = 16.sp, fontWeight = FontWeight.Black, color = Brown,
            modifier = Modifier.clip(RoundedCornerShape(999.dp))
                .border(2.dp, BookGold, RoundedCornerShape(999.dp))
                .clickable { onCloseCover() }
                .padding(horizontal = 22.dp, vertical = 10.dp)
                .semantics { contentDescription = "Tutup sampul" }
        )
    }
}

@Composable
private fun JilidScreen(
    selected: Int,
    onSelect: (Int) -> Unit,
    onBack: () -> Unit,
    onCell: (Jilid, Int) -> Unit,
    onListen: (Jilid) -> Unit
) {
    val jilid = JilidList.first { it.number == selected }
    var picked by remember(selected) { mutableIntStateOf(-1) }
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader("Jilid ${jilid.number}", onBack)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            JilidList.forEach { item ->
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                        .then(if (item.number == selected) Modifier.background(Gold) else Modifier.whitePage())
                        .border(2.dp, if (item.number == selected) Orange else BookGold, CircleShape)
                        .clickable { onSelect(item.number) }
                        .semantics { contentDescription = "Pilih Jilid ${item.number}" },
                    contentAlignment = Alignment.Center
                ) {
                    Text("${item.number}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Brown)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(22.dp)).background(Brown)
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
                itemsIndexed(jilid.examples) { index, example ->
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(20.dp))
                            .then(if (picked == index) Modifier.background(Cream) else Modifier.whitePage())
                            .border(2.dp, if (picked == index) Orange else BookGold, RoundedCornerShape(20.dp))
                            .clickable {
                                picked = index
                                onCell(jilid, index)
                            }
                            .padding(vertical = 18.dp, horizontal = 4.dp)
                            .semantics { contentDescription = "Latihan $example, ketuk untuk mendengar bacaannya" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(example, fontSize = if (jilid.number == 6) 25.sp else 34.sp,
                            fontWeight = FontWeight.Black, color = Brown, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
        Box(
            modifier = Modifier.align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(999.dp)).background(Orange)
                .clickable { onListen(jilid) }
                .padding(horizontal = 26.dp, vertical = 14.dp)
                .semantics { contentDescription = "Dengar semua contoh Jilid ${jilid.number}" }
        ) {
            Text("▶ Dengar Semua Contoh", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF231100))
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
            .whitePage()
            .border(2.dp, BookGold, RoundedCornerShape(28.dp))
            .clickable { onClick() }
            .padding(8.dp)
            .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(symbol, fontSize = 40.sp, fontWeight = FontWeight.Black, color = Brown)
        Text(label, fontSize = 21.sp, fontWeight = FontWeight.Black, color = Brown)
    }
}

@Composable
private fun LetterCard(letter: Letter, selected: Boolean, modifier: Modifier = Modifier, big: Boolean = false, onClick: () -> Unit) {
    // Kartu tidak membesar: terpilih ditandai warna + garis tepi, tidak menimpa tetangga.
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(23.dp))
            .then(if (selected) Modifier.background(Cream) else Modifier.whitePage())
            .border(
                width = if (selected) 3.dp else 2.dp,
                color = if (selected) Orange else BookGold,
                shape = RoundedCornerShape(23.dp)
            )
            .clickable { onClick() }
            .padding(vertical = if (big) 18.dp else 10.dp, horizontal = 2.dp)
            .semantics { contentDescription = "Huruf ${letter.name}" },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(letter.arab, fontSize = if (big) 58.sp else 42.sp, fontWeight = FontWeight.Black, color = Brown, maxLines = 1)
        // Nama Latin selalu kiri-ke-kanan supaya 'Ain tidak terbaca Ai'
        // di dalam susunan kanan-ke-kiri.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                letter.name,
                fontSize = if (letter.name.length > 5) (if (big) 15.sp else 12.sp) else (if (big) 19.sp else 15.sp),
                fontWeight = FontWeight.Black,
                color = BrownSoft,
                maxLines = 1,
                softWrap = false
            )
        }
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
            color = Brown,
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
            color = Brown,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(52.dp))
    }
}

@Composable
private fun HijaiyahScreen(onBack: () -> Unit, onLetter: (Letter) -> Unit) {
    var selected by remember { mutableStateOf<Letter?>(null) }
    // 9 huruf per halaman (3x3), total 4 halaman: 9+9+9+3.
    val pages = remember { Letters.chunked(9) }
    var page by remember { mutableIntStateOf(0) }
    var pageDrag by remember { mutableFloatStateOf(0f) }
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
                .background(Brown)
                .border(2.dp, BookGold, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .pointerInput(page) {
                    detectHorizontalDragGestures(
                        onDragStart = { pageDrag = 0f },
                        onDragEnd = {
                            // Geser kanan ke kiri = halaman berikutnya,
                            // sebaliknya = halaman sebelumnya.
                            if (pageDrag < -60f && page < pages.lastIndex) page++
                            else if (pageDrag > 60f && page > 0) page--
                        },
                        onDragCancel = { }
                    ) { change, dragAmount ->
                        change.consume()
                        pageDrag += dragAmount
                    }
                }
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(pages[page]) { letter ->
                        LetterCard(letter, selected = selected?.slug == letter.slug, big = true) {
                            selected = letter
                            onLetter(letter)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "◀ Berikutnya",
                fontSize = 16.sp, fontWeight = FontWeight.Black,
                color = if (page < pages.lastIndex) Brown else Brown.copy(alpha = 0.35f),
                maxLines = 1, softWrap = false,
                modifier = Modifier.clip(RoundedCornerShape(999.dp))
                    .whitePage()
                    .border(2.dp, BookGold, RoundedCornerShape(999.dp))
                    .clickable(enabled = page < pages.lastIndex) { page++ }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .semantics { contentDescription = "Halaman huruf berikutnya" }
            )
            Text(
                "${page + 1} dari ${pages.size}",
                fontSize = 16.sp, fontWeight = FontWeight.Black, color = Brown,
                maxLines = 1, softWrap = false
            )
            Text(
                "Sebelumnya ▶",
                fontSize = 16.sp, fontWeight = FontWeight.Black,
                color = if (page > 0) Brown else Brown.copy(alpha = 0.35f),
                maxLines = 1, softWrap = false,
                modifier = Modifier.clip(RoundedCornerShape(999.dp))
                    .whitePage()
                    .border(2.dp, BookGold, RoundedCornerShape(999.dp))
                    .clickable(enabled = page > 0) { page-- }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .semantics { contentDescription = "Halaman huruf sebelumnya" }
            )
        }
        Spacer(Modifier.height(22.dp))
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
                        .whitePage()
                        .border(2.dp, BookGold, RoundedCornerShape(26.dp))
                        .padding(18.dp)
                ) {
                    Text(doa.title, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Brown)
                    Spacer(Modifier.height(8.dp))
                    Text(doa.arab, fontSize = 26.sp, color = Brown, lineHeight = 40.sp)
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
            desc = "Suara wanita yang cerah dan ramah untuk anak.",
            active = voice == "wanita",
            onSelect = { onSelect("wanita") },
            onPreview = { onPreview("wanita") }
        )
        VoiceCard(
            title = "Laki-laki Hangat",
            desc = "Suara laki-laki yang tenang dan hangat.",
            active = voice == "laki",
            onSelect = { onSelect("laki") },
            onPreview = { onPreview("laki") }
        )
        Text(
            "Pilihan suara tersimpan di HP ini.",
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
            .then(if (active) Modifier.background(Cream) else Modifier.whitePage())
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
                    .border(4.dp, Brown, CircleShape),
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
            Text(title, fontSize = 27.sp, fontWeight = FontWeight.Black, color = Brown)
        }
        Spacer(Modifier.height(8.dp))
        Text(desc, fontSize = 16.sp, color = DarkText, lineHeight = 22.sp)
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Brown)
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
    var wrong by remember { mutableStateOf<Set<String>>(emptySet()) }
    var solved by remember { mutableStateOf(false) }
    var lastTarget by remember { mutableStateOf<String?>(null) }
    val target = remember(round) {
        var pick = Letters[Random.nextInt(Letters.size)]
        while (pick.slug == lastTarget) pick = Letters[Random.nextInt(Letters.size)]
        pick
    }
    val options = remember(round) {
        (listOf(target) + Letters.filter { it.slug != target.slug }.shuffled().take(3)).shuffled()
    }
    // Bunyi soal otomatis tiap soal baru; anak tidak perlu menekan dulu.
    LaunchedEffect(round) {
        lastTarget = target.slug
        onHear(target)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenHeader("Bermain", onBack)
        Text(
            "Dengarkan, lalu tebak hurufnya!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = Brown,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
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
                .semantics { contentDescription = "Dengarkan lagi bunyi hurufnya" }
        ) {
            Text("♪ Dengarkan Lagi", fontSize = 20.sp, fontWeight = FontWeight.Black, color = DarkText)
        }
        Spacer(Modifier.height(18.dp))
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { letter ->
                        val isWrong = letter.slug in wrong
                        val isRight = solved && letter.slug == target.slug
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(26.dp))
                                .then(
                                    when {
                                        isRight -> Modifier.background(CardGreen)
                                        isWrong -> Modifier.background(CardPink)
                                        else -> Modifier.whitePage()
                                    }
                                )
                                .border(2.dp, if (isRight) Orange else BookGold, RoundedCornerShape(26.dp))
                                .clickable(enabled = !solved && !isWrong) {
                                    if (letter.slug == target.slug) {
                                        solved = true
                                        if (wrong.isEmpty()) score++
                                    } else {
                                        // Salah tidak mengunci soal: pilihan itu
                                        // saja yang mati, anak bisa coba lagi.
                                        wrong = wrong + letter.slug
                                    }
                                }
                                .padding(vertical = 18.dp)
                                .semantics { contentDescription = "Pilihan huruf" },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(letter.arab, fontSize = 56.sp, fontWeight = FontWeight.Black, color = Brown)
                        }
                    }
                }
            }
        }
        if (wrong.isNotEmpty() && !solved) {
            Spacer(Modifier.height(16.dp))
            Text(
                "Belum tepat, coba lagi ya.",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = DarkText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            )
        }
        if (solved) {
            Spacer(Modifier.height(16.dp))
            Text(
                "Hebat! Benar, itu huruf ${target.name} ★",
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
                        wrong = emptySet()
                        solved = false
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
