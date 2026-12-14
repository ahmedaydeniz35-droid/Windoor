package com.prowindoor.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

enum class Adim {
    MUSTERI, SISTEM, OLCU, CIZIM
}

enum class SistemTuru(val baslik: String, val aciklama: String) {
    ACILIR("Açılır Sistem", "Standart PVC Pencere / Kapı (70'lik / 80'lik Seri)"),
    SURME("Sürme Sistem", "Teras / Balkon Sürme & Hebeschiebe Seri")
}

enum class AracTuru(val ad: String, val kisa: String) {
    DIKEY_KAYIT("Dikey Kayıt", "| Kayıt"),
    YATAY_KAYIT("Yatay Kayıt", "— Kayıt"),
    SOL_KANAT("Sol Kanat", "◁ Sol"),
    SAG_KANAT("Sağ Kanat", "▷ Sağ"),
    CIFT_ACILIM("Çift Açılım", "◁△ Çift"),
    VASISTAS("Vasistas", "△ Vasistas"),
    SURME_KANAT("Sürme Kanat", "⇄ Sürme"),
    SABIT_CAM("Sabit Cam", "□ Cam"),
    LAMBRI("Lambri Panel", "▤ Lambri"),
    TEMIZLE("Gözü Sıfırla", "✕ Sil")
}

enum class DolguTuru {
    SABIT_CAM,
    SOL_KANAT,
    SAG_KANAT,
    CIFT_ACILIM,
    VASISTAS,
    SURME_KANAT,
    LAMBRI
}

data class DogramaHucre(
    val id: Int,
    val satir: Int,
    val sutun: Int,
    val dolgu: DolguTuru = DolguTuru.SABIT_CAM
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF3F5F8)
                ) {
                    ProWindoorApp()
                }
            }
        }
    }
}

@Composable
fun ProWindoorApp() {
    var mevcutAdim by remember { mutableStateOf(Adim.MUSTERI) }
    var musteriAdi by remember { mutableStateOf("") }
    var secilenSistem by remember { mutableStateOf(SistemTuru.ACILIR) }
    var toplamGenislik by remember { mutableStateOf(1600) }
    var toplamYukseklik by remember { mutableStateOf(1400) }

    when (mevcutAdim) {
        Adim.MUSTERI -> MusteriEkrani(
            musteriAdi = musteriAdi,
            onMusteriAdiDegisti = { musteriAdi = it },
            onDevam = { mevcutAdim = Adim.SISTEM }
        )
        Adim.SISTEM -> SistemSecimEkrani(
            musteriAdi = musteriAdi,
            secilenSistem = secilenSistem,
            onSistemSecildi = { secilenSistem = it },
            onGeri = { mevcutAdim = Adim.MUSTERI },
            onDevam = { mevcutAdim = Adim.OLCU }
        )
        Adim.OLCU -> IlkOlcuEkrani(
            musteriAdi = musteriAdi,
            sistem = secilenSistem,
            genislik = toplamGenislik,
            yukseklik = toplamYukseklik,
            onOlcuOnayla = { g, y ->
                toplamGenislik = g
                toplamYukseklik = y
                mevcutAdim = Adim.CIZIM
            },
            onGeri = { mevcutAdim = Adim.SISTEM }
        )
        Adim.CIZIM -> DogramaCizimEkrani(
            musteriAdi = musteriAdi,
            sistem = secilenSistem,
            baslangicGenislik = toplamGenislik,
            baslangicYukseklik = toplamYukseklik,
            onYeniProje = { mevcutAdim = Adim.MUSTERI }
        )
    }
}

@Composable
fun MusteriEkrani(
    musteriAdi: String,
    onMusteriAdiDegisti: (String) -> Unit,
    onDevam: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "ProWindoor",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A365D)
        )
        Text(
            text = "PVC Doğrama Çizim & Ölçülendirme",
            fontSize = 14.sp,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(32.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("1. Adım: Müşteri Bilgisi", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = musteriAdi,
                    onValueChange = onMusteriAdiDegisti,
                    label = { Text("Müşteri Adı / İş Yeri") },
                    placeholder = { Text("Örn: Ahmet Yılmaz - Daire 4") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDevam,
                    enabled = musteriAdi.trim().isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Devam Et")
                }
            }
        }
    }
}

@Composable
fun SistemSecimEkrani(
    musteriAdi: String,
    secilenSistem: SistemTuru,
    onSistemSecildi: (SistemTuru) -> Unit,
    onGeri: () -> Unit,
    onDevam: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Müşteri: $musteriAdi", color = Color(0xFF2B6CB0), fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text("2. Adım: Doğrama Sistemini Seçin", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        SistemTuru.values().forEach { sistem ->
            val secili = sistem == secilenSistem
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(
                        width = if (secili) 2.dp else 1.dp,
                        color = if (secili) Color(0xFF2B6CB0) else Color.LightGray,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onSistemSecildi(sistem) },
                colors = CardDefaults.cardColors(
                    containerColor = if (secili) Color(0xFFEBF8FF) else Color.White
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(sistem.baslik, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(sistem.aciklama, fontSize = 13.sp, color = Color.DarkGray)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onGeri, modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Geri")
            }
            Button(onClick = onDevam, modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Ölçü Gir")
            }
        }
    }
}

@Composable
fun IlkOlcuEkrani(
    musteriAdi: String,
    sistem: SistemTuru,
    genislik: Int,
    yukseklik: Int,
    onOlcuOnayla: (Int, Int) -> Unit,
    onGeri: () -> Unit
) {
    var genText by remember { mutableStateOf(genislik.toString()) }
    var yukText by remember { mutableStateOf(yukseklik.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("$musteriAdi • ${sistem.baslik}", color = Color(0xFF2B6CB0), fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text("3. Adım: Kasa Dış Ölçüleri (mm)", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = genText,
                    onValueChange = { genText = it.filter { c -> c.isDigit() } },
                    label = { Text("Toplam Genişlik (mm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = yukText,
                    onValueChange = { yukText = it.filter { c -> c.isDigit() } },
                    label = { Text("Toplam Yükseklik (mm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onGeri, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Geri")
                    }
                    Button(
                        onClick = {
                            val g = (genText.toIntOrNull() ?: 1600).coerceIn(300, 6000)
                            val y = (yukText.toIntOrNull() ?: 1400).coerceIn(300, 4000)
                            onOlcuOnayla(g, y)
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Doğramayı Oluştur")
                    }
                }
            }
        }
    }
}

@Composable
fun DogramaCizimEkrani(
    musteriAdi: String,
    sistem: SistemTuru,
    baslangicGenislik: Int,
    baslangicYukseklik: Int,
    onYeniProje: () -> Unit
) {
    var sutunGenislikleri by remember { mutableStateOf(listOf(baslangicGenislik)) }
    var satirYukseklikleri by remember { mutableStateOf(listOf(baslangicYukseklik)) }

    var hucreler by remember {
        mutableStateOf(
            listOf(
                DogramaHucre(
                    id = 0,
                    satir = 0,
                    sutun = 0,
                    dolgu = if (sistem == SistemTuru.SURME) DolguTuru.SURME_KANAT else DolguTuru.SABIT_CAM
                )
            )
        )
    }

    // Sürükle-bırak durumları
    var suruklenenArac by remember { mutableStateOf<AracTuru?>(null) }
    var suruklemeKonumu by remember { mutableStateOf(Offset.Zero) }
    var canvasBounds by remember { mutableStateOf(Rect.Zero) }

    // Ölçü düzenleme dialog durumları
    var duzenlenenOlcuTipi by remember { mutableStateOf<String?>(null) } // "TOPLAM_GEN", "TOPLAM_YUK", "SUTUN", "SATIR"
    var duzenlenenIndex by remember { mutableStateOf(0) }
    var duzenlenenDegerText by remember { mutableStateOf("") }

    val toplamGen = sutunGenislikleri.sum()
    val toplamYuk = satirYukseklikleri.sum()

    fun hucreleriYenidenOlustur(yeniSutunlar: List<Int>, yeniSatirlar: List<Int>) {
        val eskiMap = hucreler.associateBy { "${it.satir}_${it.sutun}" }
        val liste = mutableListOf<DogramaHucre>()
        var sayac = 0
        for (r in yeniSatirlar.indices) {
            for (c in yeniSutunlar.indices) {
                val eski = eskiMap["${r}_${c}"]
                liste.add(
                    DogramaHucre(
                        id = sayac++,
                        satir = r,
                        sutun = c,
                        dolgu = eski?.dolgu ?: DolguTuru.SABIT_CAM
                    )
                )
            }
        }
        sutunGenislikleri = yeniSutunlar
        satirYukseklikleri = yeniSatirlar
        hucreler = liste
    }

    fun birakmaIsleminiUygula(arac: AracTuru, birakmaNoktasi: Offset) {
        if (!canvasBounds.contains(birakmaNoktasi)) return

        val icX = (birakmaNoktasi.x - canvasBounds.left).coerceIn(0f, canvasBounds.width)
        val icY = (birakmaNoktasi.y - canvasBounds.top).coerceIn(0f, canvasBounds.height)

        val oranX = if (canvasBounds.width > 0f) icX / canvasBounds.width else 0.5f
        val oranY = if (canvasBounds.height > 0f) icY / canvasBounds.height else 0.5f

        val hedefXmm = oranX * toplamGen
        val hedefYmm = oranY * toplamYuk

        // Hangi sütuna denk geldiğini bul
        var birikimliX = 0f
        var hedefSutun = 0
        for (i in sutunGenislikleri.indices) {
            birikimliX += sutunGenislikleri[i]
            if (hedefXmm <= birikimliX || i == sutunGenislikleri.lastIndex) {
                hedefSutun = i
                break
            }
        }

        // Hangi satıra denk geldiğini bul
        var birikimliY = 0f
        var hedefSatir = 0
        for (i in satirYukseklikleri.indices) {
            birikimliY += satirYukseklikleri[i]
            if (hedefYmm <= birikimliY || i == satirYukseklikleri.lastIndex) {
                hedefSatir = i
                break
            }
        }

        when (arac) {
            AracTuru.DIKEY_KAYIT -> {
                val mevcut = sutunGenislikleri[hedefSutun]
                if (mevcut >= 300) {
                    val yari1 = mevcut / 2
                    val yari2 = mevcut - yari1
                    val yeniList = sutunGenislikleri.toMutableList().apply {
                        removeAt(hedefSutun)
                        add(hedefSutun, yari1)
                        add(hedefSutun + 1, yari2)
                    }
                    hucreleriYenidenOlustur(yeniList, satirYukseklikleri)
                }
            }
            AracTuru.YATAY_KAYIT -> {
                val mevcut = satirYukseklikleri[hedefSatir]
                if (mevcut >= 300) {
                    val yari1 = mevcut / 2
                    val yari2 = mevcut - yari1
                    val yeniList = satirYukseklikleri.toMutableList().apply {
                        removeAt(hedefSatir)
                        add(hedefSatir, yari1)
                        add(hedefSatir + 1, yari2)
                    }
                    hucreleriYenidenOlustur(sutunGenislikleri, yeniList)
                }
            }
            else -> {
                val yeniDolgu = when (arac) {
                    AracTuru.SOL_KANAT -> DolguTuru.SOL_KANAT
                    AracTuru.SAG_KANAT -> DolguTuru.SAG_KANAT
                    AracTuru.CIFT_ACILIM -> DolguTuru.CIFT_ACILIM
                    AracTuru.VASISTAS -> DolguTuru.VASISTAS
                    AracTuru.SURME_KANAT -> DolguTuru.SURME_KANAT
                    AracTuru.LAMBRI -> DolguTuru.LAMBRI
                    AracTuru.SABIT_CAM, AracTuru.TEMIZLE -> DolguTuru.SABIT_CAM
                    else -> DolguTuru.SABIT_CAM
                }
                hucreler = hucreler.map {
                    if (it.satir == hedefSatir && it.sutun == hedefSutun) it.copy(dolgu = yeniDolgu) else it
                }
            }
        }
    }

    val aracListesi = remember(sistem) {
        if (sistem == SistemTuru.SURME) {
            listOf(
                AracTuru.DIKEY_KAYIT,
                AracTuru.YATAY_KAYIT,
                AracTuru.SURME_KANAT,
                AracTuru.SABIT_CAM,
                AracTuru.LAMBRI,
                AracTuru.TEMIZLE
            )
        } else {
            listOf(
                AracTuru.DIKEY_KAYIT,
                AracTuru.YATAY_KAYIT,
                AracTuru.SOL_KANAT,
                AracTuru.SAG_KANAT,
                AracTuru.CIFT_ACILIM,
                AracTuru.VASISTAS,
                AracTuru.SABIT_CAM,
                AracTuru.LAMBRI,
                AracTuru.TEMIZLE
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Üst Bilgi Şeridi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1A365D))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(musteriAdi, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "${sistem.baslik} • ${toplamGen}x${toplamYuk} mm",
                        color = Color(0xFFBEE3F8),
                        fontSize = 12.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        hucreleriYenidenOlustur(listOf(toplamGen), listOf(toplamYuk))
                    }) {
                        Text("Kayıtları Sıfırla", color = Color(0xFFFBD38D), fontSize = 12.sp)
                    }
                    TextButton(onClick = onYeniProje) {
                        Text("Yeni", color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            // ÜST SÜRÜKLE-BIRAK ARAÇ ÇUBUĞU
            Surface(
                shadowElevation = 4.dp,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = "Aşağıdaki kayıt veya kanat türlerini basılı tutup doğramaya sürükleyin:",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(aracListesi) { arac ->
                            var chipBounds by remember { mutableStateOf(Rect.Zero) }
                            Box(
                                modifier = Modifier
                                    .onGloballyPositioned { coords ->
                                        chipBounds = coords.boundsInRoot()
                                    }
                                    .pointerInput(arac) {
                                        detectDragGestures(
                                            onDragStart = { offset ->
                                                suruklenenArac = arac
                                                suruklemeKonumu = chipBounds.topLeft + offset
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                suruklemeKonumu += dragAmount
                                            },
                                            onDragEnd = {
                                                suruklenenArac?.let {
                                                    birakmaIsleminiUygula(it, suruklemeKonumu)
                                                }
                                                suruklenenArac = null
                                            },
                                            onDragCancel = {
                                                suruklenenArac = null
                                            }
                                        )
                                    }
                                    .background(
                                        color = if (arac == AracTuru.TEMIZLE) Color(0xFFFED7D7) else Color(0xFFEDF2F7),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(1.dp, Color(0xFFCBD5E0), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = arac.kisa,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = if (arac == AracTuru.TEMIZLE) Color(0xFF9B2C2C) else Color(0xFF1A202C)
                                )
                            }
                        }
                    }
                }
            }

            // ÇİZİM VE ÖLÇÜLENDİRME ALANI
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Üst Toplam Genişlik Ölçüsü (Tıklanabilir)
                OlcuEtiketi(
                    metin = "Toplam En: $toplamGen mm ✎",
                    onClick = {
                        duzenlenenOlcuTipi = "TOPLAM_GEN"
                        duzenlenenDegerText = toplamGen.toString()
                    }
                )

                // Sütun Genişlikleri (Birden fazla sütun varsa her birine tıklanabilir ölçü)
                if (sutunGenislikleri.size > 1) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(0.82f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        sutunGenislikleri.forEachIndexed { index, gen ->
                            OlcuEtiketi(
                                metin = "${gen} mm",
                                kucuk = true,
                                onClick = {
                                    duzenlenenOlcuTipi = "SUTUN"
                                    duzenlenenIndex = index
                                    duzenlenenDegerText = gen.toString()
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Orta Satır: Sol Yükseklik Ölçüleri + Doğrama Çizim Tuvali
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sol Tarafta Toplam Boy ve Satır Yükseklikleri (Tıklanabilir)
                    Column(
                        modifier = Modifier.padding(end = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement
