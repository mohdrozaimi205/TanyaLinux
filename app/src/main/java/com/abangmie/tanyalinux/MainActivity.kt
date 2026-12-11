package com.abangmie.tanyalinux

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// Palet warna (sama dengan web app)
private val Kertas = Color(0xFFF3EFE6)
private val Dakwat = Color(0xFF15171C)
private val Dakwat2 = Color(0xFF4A4E57)
private val Kelabu = Color(0xFF8A8C90)
private val Oren = Color(0xFFFF5A1F)
private val OrenLembut = Color(0xFFFFE3D6)
private val Lumut = Color(0xFF2F6B4F)
private val Mono = FontFamily.Monospace

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(color = Kertas, modifier = Modifier.fillMaxSize()) {
                    SkrinUtama()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkrinUtama() {
    val skop = rememberCoroutineScope()
    var soalan by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var distro by remember { mutableStateOf("") }
    var menghantar by remember { mutableStateOf(false) }
    var ralat by remember { mutableStateOf<String?>(null) }
    var tiket by remember { mutableIntStateOf(-1) }
    var dibuka by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val distros = listOf("Ubuntu", "Linux Mint", "Debian", "Fedora", "Arch", "Lain-lain", "Tak pasti")

    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        // Kepala
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .size(36.dp)
                    .shadow(0.dp, RoundedCornerShape(10.dp))
                    .background(Dakwat, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) { Text(">_", color = Kertas, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            Spacer(Modifier.width(10.dp))
            Text("TanyaLinux", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Dakwat)
            Spacer(Modifier.weight(1f))
            Row(
                Modifier
                    .background(Color.White, RoundedCornerShape(99.dp))
                    .border(1.5.dp, Dakwat, RoundedCornerShape(99.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(7.dp).background(Lumut, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text("terbuka", fontFamily = Mono, fontSize = 12.sp, color = Dakwat)
            }
        }

        Spacer(Modifier.height(30.dp))

        AnimatedContent(
            targetState = tiket >= 0,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) },
            label = "skrin"
        ) { selesai ->
            if (selesai) {
                SkrinBerjaya(tiket) {
                    soalan = ""; nama = ""; distro = ""; ralat = null
                    dibuka = System.currentTimeMillis()
                    tiket = -1
                }
            } else {
                Column {
                    Text(
                        buildAnnotatedString {
                            append("Linux buat hal?\n")
                            withStyle(SpanStyle(color = Oren)) { append("Tanya je.") }
                        },
                        fontSize = 42.sp, lineHeight = 42.sp, fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1.5).sp, color = Dakwat
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Tulis soalan anda. Jawapan akan datang dalam bentuk video tutorial, langkah demi langkah guna terminal.",
                        color = Dakwat2, fontSize = 16.sp, lineHeight = 23.sp
                    )
                    Spacer(Modifier.height(22.dp))
                    BarisPrompt()
                    Spacer(Modifier.height(10.dp))

                    // Kad borang
                    Box(Modifier.fillMaxWidth()) {
                        Box(
                            Modifier
                                .matchParentSize()
                                .offset(6.dp, 6.dp)
                                .background(Dakwat, RoundedCornerShape(18.dp))
                        )
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(Color.White, RoundedCornerShape(18.dp))
                                .border(2.dp, Dakwat, RoundedCornerShape(18.dp))
                                .padding(18.dp)
                        ) {
                            Label("Soalan anda")
                            Medan(
                                nilai = soalan,
                                ubah = { if (it.length <= 2000) soalan = it },
                                petunjuk = "Contoh: Macam mana nak update semua app dalam Ubuntu guna terminal?",
                                mono = true,
                                minTinggi = 150.dp
                            )
                            Text(
                                "${soalan.length} / 2000",
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                fontFamily = Mono, fontSize = 12.sp,
                                color = if (soalan.length > 1800) Oren else Kelabu,
                                textAlign = androidx.compose.ui.text.style.TextAlign.End
                            )
                            Spacer(Modifier.height(16.dp))

                            Label("Distro yang anda guna", "pilihan")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                distros.forEach { d ->
                                    val pilih = distro == d
                                    Text(
                                        d,
                                        modifier = Modifier
                                            .background(if (pilih) Dakwat else Color.White, RoundedCornerShape(99.dp))
                                            .border(1.5.dp, Dakwat, RoundedCornerShape(99.dp))
                                            .clickable { distro = if (pilih) "" else d }
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        color = if (pilih) Kertas else Dakwat,
                                        fontSize = 14.sp, fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            Spacer(Modifier.height(20.dp))

                            Label("Nama panggilan", "pilihan")
                            Medan(
                                nilai = nama,
                                ubah = { if (it.length <= 40) nama = it },
                                petunjuk = "Contoh: Ali",
                                satuBaris = true
                            )
                            Spacer(Modifier.height(22.dp))

                            // Butang Hantar
                            Box(Modifier.fillMaxWidth()) {
                                Box(
                                    Modifier
                                        .matchParentSize()
                                        .offset(4.dp, 4.dp)
                                        .background(Dakwat, RoundedCornerShape(14.dp))
                                )
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(Oren, RoundedCornerShape(14.dp))
                                        .border(2.dp, Dakwat, RoundedCornerShape(14.dp))
                                        .alpha(if (menghantar) 0.7f else 1f)
                                        .clickable(enabled = !menghantar) {
                                            ralat = null
                                            val s = soalan.trim()
                                            if (s.length < 10) {
                                                ralat = "Soalan terlalu pendek. Tulis sekurang-kurangnya 10 huruf."
                                                return@clickable
                                            }
                                            menghantar = true
                                            skop.launch {
                                                when (val h = Api.hantar(s, distro, nama.trim(), System.currentTimeMillis() - dibuka)) {
                                                    is Hasil.Berjaya -> tiket = h.nombor
                                                    is Hasil.Gagal -> ralat = h.mesej
                                                }
                                                menghantar = false
                                            }
                                        }
                                        .padding(vertical = 16.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (menghantar) {
                                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(10.dp))
                                    }
                                    Text(
                                        if (menghantar) "Menghantar…" else "Hantar soalan",
                                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp
                                    )
                                }
                            }

                            ralat?.let {
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    it,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(OrenLembut, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    color = Color(0xFF8A2A06), fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(28.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Langkah("01", "Anda hantar soalan", Modifier.weight(1f))
                        Langkah("02", "Soalan masuk terus kepada saya", Modifier.weight(1f))
                        Langkah("03", "Jawapan keluar sebagai video", Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(Modifier.height(30.dp))
        Text(
            "TanyaLinux · soalan dijawab melalui video",
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            fontFamily = Mono, fontSize = 12.sp, color = Kelabu
        )
    }
}

@Composable
private fun BarisPrompt() {
    val kelip = rememberInfiniteTransition(label = "kursor")
    val a by kelip.animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "a"
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = Lumut, fontWeight = FontWeight.SemiBold)) { append("tetamu@tanyalinux") }
                append(":~$ tanya --soalan ")
            },
            fontFamily = Mono, fontSize = 13.sp, color = Dakwat2, maxLines = 1
        )
        Box(Modifier.size(8.dp, 15.dp).alpha(a).background(Oren))
    }
}

@Composable
private fun Label(teks: String, tambahan: String? = null) {
    Row(Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(teks, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Dakwat)
        if (tambahan != null) {
            Spacer(Modifier.width(6.dp))
            Text(tambahan, fontFamily = Mono, fontSize = 12.sp, color = Kelabu)
        }
    }
}

@Composable
private fun Medan(
    nilai: String,
    ubah: (String) -> Unit,
    petunjuk: String,
    mono: Boolean = false,
    satuBaris: Boolean = false,
    minTinggi: Dp = 0.dp
) {
    TextField(
        value = nilai,
        onValueChange = ubah,
        placeholder = { Text(petunjuk, color = Kelabu, fontFamily = if (mono) Mono else FontFamily.Default, fontSize = 15.sp) },
        singleLine = satuBaris,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = if (mono) Mono else FontFamily.Default, fontSize = 15.sp, color = Dakwat, lineHeight = 23.sp
        ),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Kertas,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Oren
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minTinggi)
            .border(BorderStroke(1.5.dp, if (nilai.isNotEmpty()) Dakwat else Color.Transparent), RoundedCornerShape(12.dp))
    )
}

@Composable
private fun Langkah(no: String, teks: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .border(1.5.dp, Dakwat2.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Text(no, fontFamily = Mono, color = Oren, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(teks, fontSize = 13.sp, lineHeight = 17.sp, color = Dakwat2)
    }
}

@Composable
private fun SkrinBerjaya(nombor: Int, tanyaLagi: () -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .matchParentSize()
                .offset(6.dp, 6.dp)
                .background(Dakwat, RoundedCornerShape(18.dp))
        )
        Column(
            Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(18.dp))
                .border(2.dp, Dakwat, RoundedCornerShape(18.dp))
                .padding(20.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Dakwat, RoundedCornerShape(14.dp))
                    .padding(18.dp)
            ) {
                val gaya = MaterialTheme.typography.bodyMedium.copy(fontFamily = Mono, fontSize = 14.sp, lineHeight = 24.sp)
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(color = Kelabu)) { append("$ ") }; append("tanya --hantar")
                }, style = gaya, color = Color(0xFFE9E6DD))
                Text("✔ soalan diterima", style = gaya, color = Color(0xFF7BD3A0))
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(color = Color(0xFFFF9A6B))) { append("→ ") }
                    append("tiket #${if (nombor > 0) nombor.toString() else "ok"}")
                }, style = gaya, color = Color(0xFFE9E6DD))
                Text("# nantikan video tutorial", style = gaya, color = Kelabu)
            }
            Spacer(Modifier.height(18.dp))
            Text("Terima kasih!", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.8).sp, color = Dakwat)
            Spacer(Modifier.height(8.dp))
            Text(
                "Soalan anda dah sampai. Simpan nombor tiket di atas, ia akan disebut dalam video jawapan nanti.",
                color = Dakwat2, fontSize = 15.sp, lineHeight = 22.sp
            )
            Spacer(Modifier.height(18.dp))
            Text(
                "Tanya soalan lain",
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Dakwat, RoundedCornerShape(14.dp))
                    .clickable { tanyaLagi() }
                    .padding(vertical = 14.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Dakwat
            )
        }
    }
}
