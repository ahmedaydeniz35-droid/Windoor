package com.prowindoor.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    KAPI_SOL("Kapı (Sol Kol)", "🚪 Sol Kapı"),
    KAPI_SAG("Kapı (Sağ Kol)", "🚪 Sağ Kapı"),
    SOL_KANAT("Sol Kanat", "◁ Sol"),
    SAG_KANAT("Sağ Kanat", "▷ Sağ"),
    CIFT_ACILIM("Çift Açılım", "◁△ Çift"),
    VASISTAS("Vasistas", "△ Vasistas"),
    SURME_KANAT("Sürme Kanat", "⇄ Sürme"),
    SABIT_CAM("Sabit Cam", "□ Cam"),
    PANEL("Panel", "▤ Panel"),
    TEMIZLE("Gözü Sıfırla", "✕ Sil")
}

enum class DolguTuru {
    SABIT_CAM,
    SOL_KANAT,
    SAG_KANAT,
    CIFT_ACILIM,
    VASISTAS,
    SURME_KANAT,
    PANEL,
    KAPI_SOL,
    KAPI_SAG
}

data class KapiBolme(
    val yukseklikMm: Int,
    val dolgu: DolguTuru // SABIT_CAM veya PANEL
)

data class DogramaHucre(
    val id: Int,
    val satir: Int,
    val sutun: Int,
    val dolgu: DolguTuru = DolguTuru.SABIT_CAM,
    val kapiBolmeleri: List<KapiBolme> = emptyList()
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

        SistemTuru.entries.forEach { sistem ->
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

private fun kapiMi(dolgu: DolguTuru): Boolean =
    dolgu == DolguTuru.KAPI_SOL || dolgu == DolguTuru.KAPI_SAG

private fun varsayilanKapiBolmeleri(yukseklikMm: Int): List<KapiBolme> {
    val ust = (yukseklikMm * 0.65f).roundToInt().coerceAtLeast(150)
    val alt = (yukseklikMm - ust).coerceAtLeast(150)
    return listOf(
        KapiBolme(yukseklikMm = ust, dolgu = DolguTuru.SABIT_CAM),
        KapiBolme(yukseklikMm = alt, dolgu = DolguTuru.PANEL)
    )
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

    var seciliHucreId by remember { mutableStateOf<Int?>(0) }
    var kayitYukseklikText by remember { mutableStateOf("1400") }

    var suruklenenArac by remember { mutableStateOf<AracTuru?>(null) }
    var suruklemeKonumu by remember { mutableStateOf(Offset.Zero) }
    var canvasBounds by remember { mutableStateOf(Rect.Zero) }

    var duzenlenenOlcuTipi by remember { mutableStateOf<String?>(null) }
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
                val yeniDolgu = eski?.dolgu ?: DolguTuru.SABIT_CAM
                val yeniBolmeler = if (kapiMi(yeniDolgu)) {
                    if (eski?.kapiBolmeleri?.isNotEmpty() == true) eski.kapiBolmeleri
                    else varsayilanKapiBolmeleri(yeniSatirlar[r])
                } else emptyList()

                liste.add(
                    DogramaHucre(
                        id = sayac++,
                        satir = r,
                        sutun = c,
                        dolgu = yeniDolgu,
                        kapiBolmeleri = yeniBolmeler
                    )
                )
            }
        }
        sutunGenislikleri = yeniSutunlar
        satirYukseklikleri = yeniSatirlar
        hucreler = liste
        seciliHucreId = liste.firstOrNull()?.id
    }

    fun birakmaIsleminiUygula(arac: AracTuru, birakmaNoktasi: Offset) {
        if (!canvasBounds.contains(birakmaNoktasi)) return

        val icX = (birakmaNoktasi.x - canvasBounds.left).coerceIn(0f, canvasBounds.width)
        val icY = (birakmaNoktasi.y - canvasBounds.top).coerceIn(0f, canvasBounds.height)

        val oranX = if (canvasBounds.width > 0f) icX / canvasBounds.width else 0.5f
        val oranY = if (canvasBounds.height > 0f) icY / canvasBounds.height else 0.5f

        val hedefXmm = oranX * toplamGen
        val hedefYmm = oranY * toplamYuk

        var birikimliX = 0f
        var hedefSutun = 0
        for (i in sutunGenislikleri.indices) {
            birikimliX += sutunGenislikleri[i]
            if (hedefXmm <= birikimliX || i == sutunGenislikleri.lastIndex) {
                hedefSutun = i
                break
            }
        }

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
                    AracTuru.KAPI_SOL -> DolguTuru.KAPI_SOL
                    AracTuru.KAPI_SAG -> DolguTuru.KAPI_SAG
                    AracTuru.SOL_KANAT -> DolguTuru.SOL_KANAT
                    AracTuru.SAG_KANAT -> DolguTuru.SAG_KANAT
                    AracTuru.CIFT_ACILIM -> DolguTuru.CIFT_ACILIM
                    AracTuru.VASISTAS -> DolguTuru.VASISTAS
                    AracTuru.SURME_KANAT -> DolguTuru.SURME_KANAT
                    AracTuru.PANEL -> DolguTuru.PANEL
                    AracTuru.SABIT_CAM, AracTuru.TEMIZLE -> DolguTuru.SABIT_CAM
                    else -> DolguTuru.SABIT_CAM
                }
                val satYuk = satirYukseklikleri.getOrElse(hedefSatir) { toplamYuk }
                hucreler = hucreler.map {
                    if (it.satir == hedefSatir && it.sutun == hedefSutun) {
                        seciliHucreId = it.id
                        it.copy(
                            dolgu = yeniDolgu,
                            kapiBolmeleri = if (kapiMi(yeniDolgu)) {
                                if (it.kapiBolmeleri.isNotEmpty()) it.kapiBolmeleri
                                else varsayilanKapiBolmeleri(satYuk)
                            } else emptyList()
                        )
                    } else it
                }
            }
        }
    }

    val aracListesi = remember(sistem) {
        if (sistem == SistemTuru.SURME) {
            listOf(
                AracTuru.DIKEY_KAYIT,
                AracTuru.YATAY_KAYIT,
                AracTuru.KAPI_SOL,
                AracTuru.KAPI_SAG,
                AracTuru.SURME_KANAT,
                AracTuru.SABIT_CAM,
                AracTuru.PANEL,
                AracTuru.TEMIZLE
            )
        } else {
            listOf(
                AracTuru.DIKEY_KAYIT,
                AracTuru.YATAY_KAYIT,
                AracTuru.KAPI_SOL,
                AracTuru.KAPI_SAG,
                AracTuru.SOL_KANAT,
                AracTuru.SAG_KANAT,
                AracTuru.CIFT_ACILIM,
                AracTuru.VASISTAS,
                AracTuru.SABIT_CAM,
                AracTuru.PANEL,
                AracTuru.TEMIZLE
            )
        }
    }

    val seciliHucre = hucreler.find { it.id == seciliHucreId }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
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

            Surface(
                shadowElevation = 4.dp,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = "Kayıt, kapı veya kanat türlerini basılı tutup doğramaya sürükleyin:",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        aracListesi.forEach { arac ->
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
                                                suruklemeKonumu = Offset(
                                                    x = chipBounds.left + offset.x,
                                                    y = chipBounds.top + offset.y
                                                )
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                suruklemeKonumu = Offset(
                                                    x = suruklemeKonumu.x + dragAmount.x,
                                                    y = suruklemeKonumu.y + dragAmount.y
                                                )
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

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                OlcuEtiketi(
                    metin = "Toplam En: $toplamGen mm ✎",
                    onClick = {
                        duzenlenenOlcuTipi = "TOPLAM_GEN"
                        duzenlenenDegerText = toplamGen.toString()
                    }
                )

                if (sutunGenislikleri.size > 1) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(0.82f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        sutunGenislikleri.forEachIndexed { index, gen ->
                            OlcuEtiketi(
                                metin = "$gen mm",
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

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.padding(end = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OlcuEtiketi(
                            metin = "Boy\n$toplamYuk\n✎",
                            kucuk = true,
                            onClick = {
                                duzenlenenOlcuTipi = "TOPLAM_YUK"
                                duzenlenenDegerText = toplamYuk.toString()
                            }
                        )
                        if (satirYukseklikleri.size > 1) {
                            satirYukseklikleri.forEachIndexed { index, yuk ->
                                OlcuEtiketi(
                                    metin = "$yuk",
                                    kucuk = true,
                                    onClick = {
                                        duzenlenenOlcuTipi = "SATIR"
                                        duzenlenenIndex = index
                                        duzenlenenDegerText = yuk.toString()
                                    }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .onGloballyPositioned { coords ->
                                    canvasBounds = coords.boundsInRoot()
                                }
                                .clickable {
                                    val firstDoor = hucreler.firstOrNull { kapiMi(it.dolgu) }
                                    if (firstDoor != null) {
                                        seciliHucreId = firstDoor.id
                                    }
                                }
                        ) {
                            val kasaKalinlik = 18.dp.toPx()
                            val kayitKalinlik = 12.dp.toPx()

                            drawRect(
                                color = Color.White,
                                topLeft = Offset.Zero,
                                size = size
                            )
                            drawRect(
                                color = Color(0xFF2D3748),
                                topLeft = Offset.Zero,
                                size = size,
                                style = Stroke(width = 2.dp.toPx())
                            )

                            val icSol = kasaKalinlik
                            val icUst = kasaKalinlik
                            val icGen = (size.width - kasaKalinlik * 2).coerceAtLeast(10f)
                            val icYuk = (size.height - kasaKalinlik * 2).coerceAtLeast(10f)

                            var mevcutY = icUst
                            for (r in satirYukseklikleri.indices) {
                                val hOran = satirYukseklikleri[r].toFloat() / toplamYuk.coerceAtLeast(1).toFloat()
                                val hucreYuk = icYuk * hOran
                                var mevcutX = icSol

                                for (c in sutunGenislikleri.indices) {
                                    val wOran = sutunGenislikleri[c].toFloat() / toplamGen.coerceAtLeast(1).toFloat()
                                    val hucreGen = icGen * wOran
                                    val hucre = hucreler.find { it.satir == r && it.sutun == c }

                                    cizHucre(
                                        sol = mevcutX,
                                        ust = mevcutY,
                                        gen = hucreGen,
                                        yuk = hucreYuk,
                                        dolgu = hucre?.dolgu ?: DolguTuru.SABIT_CAM,
                                        kapiBolmeleri = hucre?.kapiBolmeleri ?: emptyList(),
                                        satirYukseklikMm = satirYukseklikleri[r],
                                        secili = hucre?.id == seciliHucreId
                                    )

                                    if (c < sutunGenislikleri.lastIndex) {
                                        val kayitX = mevcutX + hucreGen
                                        drawRect(
                                            color = Color.White,
                                            topLeft = Offset(kayitX - kayitKalinlik / 2, icUst),
                                            size = Size(kayitKalinlik, icYuk)
                                        )
                                        drawRect(
                                            color = Color(0xFF4A5568),
                                            topLeft = Offset(kayitX - kayitKalinlik / 2, icUst),
                                            size = Size(kayitKalinlik, icYuk),
                                            style = Stroke(width = 1.5.dp.toPx())
                                        )
                                    }

                                    mevcutX += hucreGen
                                }

                                if (r < satirYukseklikleri.lastIndex) {
                                    val kayitY = mevcutY + hucreYuk
                                    drawRect(
                                        color = Color.White,
                                        topLeft = Offset(icSol, kayitY - kayitKalinlik / 2),
                                        size = Size(icGen, kayitKalinlik)
                                    )
                                    drawRect(
                                        color = Color(0xFF4A5568),
                                        topLeft = Offset(icSol, kayitY - kayitKalinlik / 2),
                                        size = Size(icGen, kayitKalinlik),
                                        style = Stroke(width = 1.5.dp.toPx())
                                    )
                                }

                                mevcutY += hucreYuk
                            }
                        }
                    }
                }

                // Seçili kapı için yatay kayıt ve alt/üst Cam-Panel paneli
                if (seciliHucre != null && kapiMi(seciliHucre.dolgu)) {
                    val bolmeler = seciliHucre.kapiBolmeleri.ifEmpty {
                        varsayilanKapiBolmeleri(satirYukseklikleri.getOrElse(seciliHucre.satir) { toplamYuk })
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Kapı Kayıt & Dolgu (${if (seciliHucre.dolgu == DolguTuru.KAPI_SOL) "Sol Kol" else "Sağ Kol"})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = kayitYukseklikText,
                                        onValueChange = { kayitYukseklikText = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Yük (mm)") },
                                        singleLine = true,
                                        modifier = Modifier.width(100.dp)
                                    )
                                    Button(onClick = {
                                        val kayitY = (kayitYukseklikText.toIntOrNull() ?: 1400).coerceAtLeast(150)
                                        val mevcut = bolmeler.toMutableList()
                                        val son = mevcut.lastOrNull()
                                        if (son != null && son.yukseklikMm > kayitY + 150) {
                                            mevcut[mevcut.lastIndex] = son.copy(yukseklikMm = kayitY)
                                            mevcut.add(KapiBolme(yukseklikMm = son.yukseklikMm - kayitY, dolgu = DolguTuru.PANEL))
                                        } else {
                                            val yari = (bolmeler.sumOf { it.yukseklikMm } / 2).coerceAtLeast(150)
                                            mevcut.clear()
                                            mevcut.add(KapiBolme(yukseklikMm = yari, dolgu = DolguTuru.SABIT_CAM))
                                            mevcut.add(KapiBolme(yukseklikMm = yari, dolgu = DolguTuru.PANEL))
                                        }
                                        hucreler = hucreler.map {
                                            if (it.id == seciliHucre.id) it.copy(kapiBolmeleri = mevcut) else it
                                        }
                                    }) { Text("+ Kayıt") }
                                }
                            }

                            bolmeler.forEachIndexed { idx, bolme ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${idx + 1}. Bölme (${bolme.yukseklikMm} mm)", fontSize = 12.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = bolme.dolgu == DolguTuru.SABIT_CAM,
                                            onClick = {
                                                val updated = bolmeler.mapIndexed { i, b ->
                                                    if (i == idx) b.copy(dolgu = DolguTuru.SABIT_CAM) else b
                                                }
                                                hucreler = hucreler.map {
                                                    if (it.id == seciliHucre.id) it.copy(kapiBolmeleri = updated) else it
                                                }
                                            },
                                            label = { Text("Cam") }
                                        )
                                        FilterChip(
                                            selected = bolme.dolgu == DolguTuru.PANEL,
                                            onClick = {
                                                val updated = bolmeler.mapIndexed { i, b ->
                                                    if (i == idx) b.copy(dolgu = DolguTuru.PANEL) else b
                                                }
                                                hucreler = hucreler.map {
                                                    if (it.id == seciliHucre.id) it.copy(kapiBolmeleri = updated) else it
                                                }
                                            },
                                            label = { Text("Panel") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        suruklenenArac?.let { arac ->
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (suruklemeKonumu.x - 60f).roundToInt(),
                            y = (suruklemeKonumu.y - 60f).roundToInt()
                        )
                    }
                    .background(Color(0xFF2B6CB0), RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(arac.ad, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }

    if (duzenlenenOlcuTipi != null) {
        val baslik = when (duzenlenenOlcuTipi) {
            "TOPLAM_GEN" -> "Toplam Genişlik (mm)"
            "TOPLAM_YUK" -> "Toplam Yükseklik (mm)"
            "SUTUN" -> "${duzenlenenIndex + 1}. Bölme Genişliği (mm)"
            "SATIR" -> "${duzenlenenIndex + 1}. Kat Yüksekliği (mm)"
            else -> "Ölçü Girin (mm)"
        }

        AlertDialog(
            onDismissRequest = { duzenlenenOlcuTipi = null },
            title = { Text(baslik) },
            text = {
                OutlinedTextField(
                    value = duzenlenenDegerText,
                    onValueChange = { duzenlenenDegerText = it.filter { c -> c.isDigit() } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val yeniDeger = (duzenlenenDegerText.toIntOrNull() ?: 500).coerceIn(200, 6000)
                    when (duzenlenenOlcuTipi) {
                        "TOPLAM_GEN" -> {
                            val mevcutToplam = sutunGenislikleri.sum().coerceAtLeast(1)
                            val oranli = sutunGenislikleri.map {
                                ((it.toFloat() / mevcutToplam) * yeniDeger).roundToInt().coerceAtLeast(150)
                            }.toMutableList()
                            val fark = yeniDeger - oranli.sum()
                            oranli[oranli.lastIndex] = (oranli.last() + fark).coerceAtLeast(150)
                            sutunGenislikleri = oranli
                        }
                        "TOPLAM_YUK" -> {
                            val mevcutToplam = satirYukseklikleri.sum().coerceAtLeast(1)
                            val oranli = satirYukseklikleri.map {
                                ((it.toFloat() / mevcutToplam) * yeniDeger).roundToInt().coerceAtLeast(150)
                            }.toMutableList()
                            val fark = yeniDeger - oranli.sum()
                            oranli[oranli.lastIndex] = (oranli.last() + fark).coerceAtLeast(150)
                            satirYukseklikleri = oranli
                        }
                        "SUTUN" -> {
                            sutunGenislikleri = sutunGenislikleri.toMutableList().apply {
                                this[duzenlenenIndex] = yeniDeger
                            }
                        }
                        "SATIR" -> {
                            satirYukseklikleri = satirYukseklikleri.toMutableList().apply {
                                this[duzenlenenIndex] = yeniDeger
                            }
                        }
                    }
                    duzenlenenOlcuTipi = null
                }) {
                    Text("Uygula")
                }
            },
            dismissButton = {
                TextButton(onClick = { duzenlenenOlcuTipi = null }) {
                    Text("İptal")
                }
            }
        )
    }
}

@Composable
fun OlcuEtiketi(
    metin: String,
    kucuk: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFFEBF8FF),
        modifier = Modifier
            .border(1.dp, Color(0xFF3182CE), RoundedCornerShape(6.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = metin,
            fontSize = if (kucuk) 11.sp else 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2B6CB0),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private fun DrawScope.cizHucre(
    sol: Float,
    ust: Float,
    gen: Float,
    yuk: Float,
    dolgu: DolguTuru,
    kapiBolmeleri: List<KapiBolme>,
    satirYukseklikMm: Int,
    secili: Boolean
) {
    val icBosluk = 4.dp.toPx()
    val s = sol + icBosluk
    val u = ust + icBosluk
    val g = (gen - icBosluk * 2).coerceAtLeast(4f)
    val y = (yuk - icBosluk * 2).coerceAtLeast(4f)

    if (kapiMi(dolgu)) {
        val bolmeler = kapiBolmeleri.ifEmpty { varsayilanKapiBolmeleri(satirYukseklikMm) }
        val toplamMm = bolmeler.sumOf { it.yukseklikMm }.coerceAtLeast(1).toFloat()
        var cy = u
        bolmeler.forEachIndexed { idx, bolme ->
            val bh = y * (bolme.yukseklikMm / toplamMm)
            cizDolguAlani(s, cy, g, bh, bolme.dolgu)
            if (idx < bolmeler.lastIndex) {
                val kayitH = 6.dp.toPx()
                drawRect(
                    color = Color.White,
                    topLeft = Offset(s, cy + bh - kayitH / 2f),
                    size = Size(g, kayitH)
                )
                drawRect(
                    color = Color(0xFF2D3748),
                    topLeft = Offset(s, cy + bh - kayitH / 2f),
                    size = Size(g, kayitH),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }
            cy += bh
        }
    } else {
        cizDolguAlani(s, u, g, y, dolgu)
    }

    drawRect(
        color = if (secili) Color(0xFF2B6CB0) else Color(0xFF4A5568),
        topLeft = Offset(s, u),
        size = Size(g, y),
        style = Stroke(width = if (secili) 2.5.dp.toPx() else 1.5.dp.toPx())
    )

    val kanatMi = dolgu in listOf(
        DolguTuru.SOL_KANAT,
        DolguTuru.SAG_KANAT,
        DolguTuru.CIFT_ACILIM,
        DolguTuru.VASISTAS,
        DolguTuru.SURME_KANAT,
        DolguTuru.KAPI_SOL,
        DolguTuru.KAPI_SAG
    )
    if (kanatMi) {
        val kPay = 7.dp.toPx()
        if (g > kPay * 2 && y > kPay * 2) {
            drawRect(
                color = Color.White,
                topLeft = Offset(s, u),
                size = Size(g, y),
                style = Stroke(width = kPay)
            )
            drawRect(
                color = Color(0xFF2D3748),
                topLeft = Offset(s + kPay, u + kPay),
                size = Size(g - kPay * 2, y - kPay * 2),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
    }

    val kesikli = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
    val cizgiRengi = Color(0xFF1A365D)
    val kalinlik = 1.8.dp.toPx()

    when (dolgu) {
        DolguTuru.KAPI_SOL -> {
            drawLine(cizgiRengi, Offset(s, u), Offset(s + g, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s, u + y), Offset(s + g, u + y / 2f), kalinlik, pathEffect = kesikli)
            // Yatay kapı kolu (sağ kenarda)
            val kolX = s + g - 28.dp.toPx()
            val kolY = u + y * 0.52f
            drawRoundRect(cizgiRengi, Offset(kolX, kolY - 3.dp.toPx()), Size(22.dp.toPx(), 6.dp.toPx()))
        }
        DolguTuru.KAPI_SAG -> {
            drawLine(cizgiRengi, Offset(s + g, u), Offset(s, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s + g, u + y), Offset(s, u + y / 2f), kalinlik, pathEffect = kesikli)
            // Yatay kapı kolu (sol kenarda)
            val kolX = s + 6.dp.toPx()
            val kolY = u + y * 0.52f
            drawRoundRect(cizgiRengi, Offset(kolX, kolY - 3.dp.toPx()), Size(22.dp.toPx(), 6.dp.toPx()))
        }
        DolguTuru.SOL_KANAT -> {
            drawLine(cizgiRengi, Offset(s, u), Offset(s + g, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s, u + y), Offset(s + g, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawRect(cizgiRengi, Offset(s + g - 6.dp.toPx(), u + y / 2f - 10.dp.toPx()), Size(3.dp.toPx(), 20.dp.toPx()))
        }
        DolguTuru.SAG_KANAT -> {
            drawLine(cizgiRengi, Offset(s + g, u), Offset(s, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s + g, u + y), Offset(s, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawRect(cizgiRengi, Offset(s + 3.dp.toPx(), u + y / 2f - 10.dp.toPx()), Size(3.dp.toPx(), 20.dp.toPx()))
        }
        DolguTuru.CIFT_ACILIM -> {
            drawLine(cizgiRengi, Offset(s, u), Offset(s + g, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s, u + y), Offset(s + g, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s, u + y), Offset(s + g / 2f, u), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s + g, u + y), Offset(s + g / 2f, u), kalinlik, pathEffect = kesikli)
            drawRect(cizgiRengi, Offset(s + g - 6.dp.toPx(), u + y / 2f - 10.dp.toPx()), Size(3.dp.toPx(), 20.dp.toPx()))
        }
        DolguTuru.VASISTAS -> {
            drawLine(cizgiRengi, Offset(s, u + y), Offset(s + g / 2f, u), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s + g, u + y), Offset(s + g / 2f, u), kalinlik, pathEffect = kesikli)
        }
        DolguTuru.SURME_KANAT -> {
            val ortaY = u + y / 2f
            val okSol = s + g * 0.25f
            val okSag = s + g * 0.75f
            drawLine(cizgiRengi, Offset(okSol, ortaY), Offset(okSag, ortaY), 2.5.dp.toPx())
            val okUcu = Path().apply {
                moveTo(okSag, ortaY)
                lineTo(okSag - 10.dp.toPx(), ortaY - 6.dp.toPx())
                lineTo(okSag - 10.dp.toPx(), ortaY + 6.dp.toPx())
                close()
            }
            drawPath(okUcu, cizgiRengi)
        }
        DolguTuru.SABIT_CAM -> {
            drawLine(
                Color.White.copy(alpha = 0.85f),
                Offset(s + g * 0.35f, u + y * 0.35f),
                Offset(s + g * 0.55f, u + y * 0.15f),
                2.dp.toPx()
            )
            drawLine(
                Color.White.copy(alpha = 0.85f),
                Offset(s + g * 0.42f, u + y * 0.45f),
                Offset(s + g * 0.65f, u + y * 0.22f),
                2.dp.toPx()
            )
        }
        DolguTuru.PANEL -> Unit
    }
}

private fun DrawScope.cizDolguAlani(
    s: Float,
    u: Float,
    g: Float,
    y: Float,
    dolgu: DolguTuru
) {
    if (dolgu == DolguTuru.PANEL) {
        drawRect(
            color = Color(0xFFE2E8F0),
            topLeft = Offset(s, u),
            size = Size(g, y)
        )
        val icPad = 8.dp.toPx()
        if (g > icPad * 2 && y > icPad * 2) {
            drawRect(
                color = Color(0xFF94A3B8),
                topLeft = Offset(s + icPad, u + icPad),
                size = Size(g - icPad * 2, y - icPad * 2),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }
    } else {
        drawRect(
            color = Color(0xFFD6EEF8),
            topLeft = Offset(s, u),
            size = Size(g, y)
        )
    }
}
