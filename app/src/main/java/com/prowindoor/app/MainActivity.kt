package com.prowindoor.app

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.OutputStream
import kotlin.math.max
import kotlin.math.roundToInt

enum class Adim { MUSTERI, SISTEM, OLCU, CIZIM }

enum class SistemTuru(
    val baslik: String,
    val aciklama: String,
    val varsayilanGen: Int,
    val varsayilanYuk: Int
) {
    ACILIR("Açılır Sistem", "70'lik / 80'lik Seri Pencere & Balkon Kapısı", 1400, 1200),
    SURME("Sürme Sistem", "Tekli, Çift Kanat & 4'lü Sürme Kapı / Pencere", 2400, 2100)
}

enum class ProfilRengi(
    val ad: String,
    val anaRenk: Color,
    val acikRenk: Color,
    val koyuRenk: Color,
    val cizgiRengi: Color
) {
    BEYAZ(ad = "Beyaz", anaRenk = Color(0xFFF1F5F9), acikRenk = Color(0xFFFFFFFF), koyuRenk = Color(0xFFCBD5E1), cizgiRengi = Color(0xFF1E293B)),
    ANTRASIT(ad = "Antrasit", anaRenk = Color(0xFF334155), acikRenk = Color(0xFF64748B), koyuRenk = Color(0xFF0F172A), cizgiRengi = Color(0xFF090D16)),
    ALTIN_MESE(ad = "Altın Meşe", anaRenk = Color(0xFFC68B3E), acikRenk = Color(0xFFE6B66D), koyuRenk = Color(0xFF855519), cizgiRengi = Color(0xFF3D2408)),
    KOYU_CEVIZ(ad = "Koyu Ceviz", anaRenk = Color(0xFF5C3A21), acikRenk = Color(0xFF8A5A36), koyuRenk = Color(0xFF331D0E), cizgiRengi = Color(0xFF1D0F06)),
    KREM(ad = "Krem", anaRenk = Color(0xFFEFE4CE), acikRenk = Color(0xFFFAF5EA), koyuRenk = Color(0xFFCBBBA0), cizgiRengi = Color(0xFF3F382C))
}

enum class AracTuru(val ad: String, val kisa: String) {
    DIKEY_KAYIT("Dikey Kayıt", "| Dikey"),
    YATAY_KAYIT("Yatay Kayıt", "— Yatay"),
    CIFT_ACILIM("Çift Açılım", "◁△ Çift"),
    SOL_KANAT("Sol Kanat", "◁ Sol"),
    SAG_KANAT("Sağ Kanat", "▷ Sağ"),
    VASISTAS("Vasistas", "△ Vasist."),
    SURME_KANAT("Tek Sürme", "⇄ Tek"),
    CIFT_SURME("Çift Kanat Sürme", "⇄2 Çift"),
    DORTLU_SURME("4'lü Sürme", "⇄4 4'lü"),
    SABIT_CAM("Sabit Cam", "□ Cam"),
    LAMBRI("Lambri Panel", "▤ Lambri"),
    TEMIZLE("Cam Yap", "↺ Cam Yap")
}

enum class DolguTuru(val etiket: String) {
    SABIT_CAM("Sabit Cam"),
    SOL_KANAT("Sol Kanat"),
    SAG_KANAT("Sağ Kanat"),
    CIFT_ACILIM("Çift Açılım"),
    VASISTAS("Vasistas"),
    SURME_KANAT("Tek Sürme Kanat"),
    CIFT_SURME("Çift Kanat Sürme"),
    DORTLU_SURME("4'lü Sürme"),
    LAMBRI("Lambri Panel")
}

data class DogramaHucre(val id: Int, val satir: Int, val sutun: Int, val dolgu: DolguTuru = DolguTuru.SABIT_CAM)

data class KayitliPoz(
    val pozId: Long,
    val pozNo: Int,
    val musteriAdi: String,
    val sistem: SistemTuru,
    val sutunGenislikleri: List<Int>,
    val satirYukseklikleri: List<Int>,
    val hucreler: List<DogramaHucre>,
    val profilRengi: ProfilRengi
) {
    val toplamGen: Int get() = sutunGenislikleri.sum()
    val toplamYuk: Int get() = satirYukseklikleri.sum()
}

private data class CizimDurumu(
    val sutunGenislikleri: List<Int>,
    val satirYukseklikleri: List<Int>,
    val hucreler: List<DogramaHucre>,
    val profilRengi: ProfilRengi
)

private fun hucreleriSerilestir(hucreler: List<DogramaHucre>): String =
    hucreler.joinToString(";") { "${it.id}:${it.satir}:${it.sutun}:${it.dolgu.name}" }

private fun hucreleriCozumle(raw: String?): List<DogramaHucre> {
    val parsed = raw?.split(";")?.filter { it.isNotBlank() }?.mapNotNull { item ->
        val p = item.split(":")
        val id = p.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
        val r = p.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
        val c = p.getOrNull(2)?.toIntOrNull() ?: return@mapNotNull null
        val dolgu = p.getOrNull(3)?.let { runCatching { DolguTuru.valueOf(it) }.getOrNull() } ?: DolguTuru.SABIT_CAM
        DogramaHucre(id = id, satir = r, sutun = c, dolgu = dolgu)
    }
    return if (parsed.isNullOrEmpty()) listOf(DogramaHucre(0, 0, 0, DolguTuru.SABIT_CAM)) else parsed
}

private val CizimDurumuSaver: Saver<CizimDurumu, String> = Saver(
    save = { d ->
        "${d.sutunGenislikleri.joinToString(",")}|${d.satirYukseklikleri.joinToString(",")}|${d.profilRengi.name}|${hucreleriSerilestir(d.hucreler)}"
    },
    restore = { raw ->
        val p = raw.split("|", limit = 4)
        val s = p.getOrNull(0)?.split(",")?.mapNotNull { it.toIntOrNull() }?.ifEmpty { listOf(1400) } ?: listOf(1400)
        val y = p.getOrNull(1)?.split(",")?.mapNotNull { it.toIntOrNull() }?.ifEmpty { listOf(1200) } ?: listOf(1200)
        val r = p.getOrNull(2)?.let { runCatching { ProfilRengi.valueOf(it) }.getOrNull() } ?: ProfilRengi.BEYAZ
        CizimDurumu(s, y, hucreleriCozumle(p.getOrNull(3)), r)
    }
)

private val KayitliPozListSaver: Saver<List<KayitliPoz>, String> = Saver(
    save = { liste ->
        liste.joinToString("##") { poz ->
            listOf(
                poz.pozId.toString(),
                poz.pozNo.toString(),
                poz.musteriAdi.replace("~", " ").replace("##", " "),
                poz.sistem.name,
                poz.sutunGenislikleri.joinToString(","),
                poz.satirYukseklikleri.joinToString(","),
                poz.profilRengi.name,
                hucreleriSerilestir(poz.hucreler)
            ).joinToString("~")
        }
    },
    restore = { raw ->
        if (raw.isBlank()) emptyList() else raw.split("##").filter { it.isNotBlank() }.mapNotNull { blok ->
            val p = blok.split("~", limit = 8)
            val pozId = p.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
            val pozNo = p.getOrNull(1)?.toIntOrNull() ?: 1
            val musteri = p.getOrNull(2) ?: "Müşteri"
            val sistem = p.getOrNull(3)?.let { runCatching { SistemTuru.valueOf(it) }.getOrNull() } ?: SistemTuru.ACILIR
            val s = p.getOrNull(4)?.split(",")?.mapNotNull { it.toIntOrNull() }?.ifEmpty { listOf(1400) } ?: listOf(1400)
            val y = p.getOrNull(5)?.split(",")?.mapNotNull { it.toIntOrNull() }?.ifEmpty { listOf(1200) } ?: listOf(1200)
            val r = p.getOrNull(6)?.let { runCatching { ProfilRengi.valueOf(it) }.getOrNull() } ?: ProfilRengi.BEYAZ
            KayitliPoz(pozId, pozNo, musteri, sistem, s, y, hucreleriCozumle(p.getOrNull(7)), r)
        }
    }
)

private fun varsayilanDolgu(sistem: SistemTuru): DolguTuru =
    if (sistem == SistemTuru.SURME) DolguTuru.CIFT_SURME else DolguTuru.SABIT_CAM

// ---------------------------------------------------------------------------
// KANAT YÖNÜ AYARI
// Standart doğrama çiziminde kesik çizgilerin birleştiği uç (üçgenin sivri ucu)
// MENTEŞE tarafını gösterir. Kulp ise menteşenin karşı tarafındadır.
//   Sol Kanat = menteşe solda, kulp sağda
//   Sağ Kanat = menteşe sağda, kulp solda
// Eğer ekranda sol/sağ sizin istediğinizin tersi görünüyorsa bu değeri false yapın.
// ---------------------------------------------------------------------------
private const val SOL_KANAT_MENTESE_SOLDA = true

private fun menteseSoldaMi(dolgu: DolguTuru): Boolean =
    (dolgu == DolguTuru.SOL_KANAT) == SOL_KANAT_MENTESE_SOLDA

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFE2E8F0)) {
                    ProWindoorApp()
                }
            }
        }
    }
}

@Composable
fun ProWindoorApp() {
    var mevcutAdim by rememberSaveable { mutableStateOf(Adim.MUSTERI) }
    var musteriAdi by rememberSaveable { mutableStateOf("") }
    var secilenSistem by rememberSaveable { mutableStateOf(SistemTuru.ACILIR) }
    var toplamGenislik by rememberSaveable { mutableStateOf(SistemTuru.ACILIR.varsayilanGen) }
    var toplamYukseklik by rememberSaveable { mutableStateOf(SistemTuru.ACILIR.varsayilanYuk) }
    var kayitliPozlar by rememberSaveable(stateSaver = KayitliPozListSaver) { mutableStateOf(emptyList()) }
    var yuklenecekPoz by remember { mutableStateOf<KayitliPoz?>(null) }

    when (mevcutAdim) {
        Adim.MUSTERI -> MusteriEkrani(
            musteriAdi = musteriAdi,
            onMusteriAdiDegisti = { musteriAdi = it },
            onDevam = { yuklenecekPoz = null; mevcutAdim = Adim.SISTEM }
        )
        Adim.SISTEM -> SistemSecimEkrani(
            musteriAdi = musteriAdi,
            secilenSistem = secilenSistem,
            onSistemSecildi = { yeni ->
                if (yeni != secilenSistem) {
                    secilenSistem = yeni
                    toplamGenislik = yeni.varsayilanGen
                    toplamYukseklik = yeni.varsayilanYuk
                }
            },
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
                yuklenecekPoz = null
                mevcutAdim = Adim.CIZIM
            },
            onGeri = { mevcutAdim = Adim.SISTEM }
        )
        Adim.CIZIM -> DogramaCizimEkrani(
            musteriAdi = musteriAdi,
            sistem = yuklenecekPoz?.sistem ?: secilenSistem,
            baslangicGenislik = yuklenecekPoz?.toplamGen ?: toplamGenislik,
            baslangicYukseklik = yuklenecekPoz?.toplamYuk ?: toplamYukseklik,
            yuklenecekPoz = yuklenecekPoz,
            onYuklenecekPozTuketildi = { yuklenecekPoz = null },
            kayitliPozlar = kayitliPozlar,
            onPozKaydet = { kayitliPozlar = kayitliPozlar + it },
            onPozSec = {
                musteriAdi = it.musteriAdi
                secilenSistem = it.sistem
                toplamGenislik = it.toplamGen
                toplamYukseklik = it.toplamYuk
                yuklenecekPoz = it
            },
            onPozSil = { id ->
                kayitliPozlar = kayitliPozlar.filterNot { it.pozId == id }.mapIndexed { i, p -> p.copy(pozNo = i + 1) }
            },
            onYeniProje = { yuklenecekPoz = null; mevcutAdim = Adim.MUSTERI }
        )
    }
}

@Composable
fun MusteriEkrani(musteriAdi: String, onMusteriAdiDegisti: (String) -> Unit, onDevam: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("ProWindoor", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A365D))
        Text("3D PVC & Alüminyum Doğrama Çizim", fontSize = 14.sp, color = Color.Gray)
        Spacer(Modifier.height(32.dp))
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("1. Adım: Müşteri Bilgisi", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = musteriAdi, onValueChange = onMusteriAdiDegisti, label = { Text("Müşteri Adı / İş Yeri") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))
                Button(onClick = onDevam, enabled = musteriAdi.trim().isNotEmpty(), modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Devam Et") }
            }
        }
    }
}

@Composable
fun SistemSecimEkrani(musteriAdi: String, secilenSistem: SistemTuru, onSistemSecildi: (SistemTuru) -> Unit, onGeri: () -> Unit, onDevam: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Müşteri: $musteriAdi", color = Color(0xFF2B6CB0), fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text("2. Adım: Doğrama Sistemini Seçin", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        SistemTuru.entries.forEach { sistem ->
            val secili = sistem == secilenSistem
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    .border(if (secili) 2.dp else 1.dp, if (secili) Color(0xFF2B6CB0) else Color.LightGray, RoundedCornerShape(12.dp))
                    .clickable { onSistemSecildi(sistem) },
                colors = CardDefaults.cardColors(containerColor = if (secili) Color(0xFFEBF8FF) else Color.White)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(sistem.baslik, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(sistem.aciklama, fontSize = 13.sp, color = Color.DarkGray)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onGeri, modifier = Modifier.weight(1f).height(48.dp)) { Text("Geri") }
            Button(onClick = onDevam, modifier = Modifier.weight(1f).height(48.dp)) { Text("Ölçü Gir") }
        }
    }
}

@Composable
fun IlkOlcuEkrani(musteriAdi: String, sistem: SistemTuru, genislik: Int, yukseklik: Int, onOlcuOnayla: (Int, Int) -> Unit, onGeri: () -> Unit) {
    var genText by rememberSaveable(sistem, genislik) { mutableStateOf(genislik.toString()) }
    var yukText by rememberSaveable(sistem, yukseklik) { mutableStateOf(yukseklik.toString()) }
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("$musteriAdi • ${sistem.baslik}", color = Color(0xFF2B6CB0), fontWeight = FontWeight.SemiBold)
        Text("3. Adım: Kasa Dış Ölçüleri (mm)", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(value = genText, onValueChange = { genText = it.filter { c -> c.isDigit() } }, label = { Text("Toplam Genişlik (mm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(value = yukText, onValueChange = { yukText = it.filter { c -> c.isDigit() } }, label = { Text("Toplam Yükseklik (mm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onGeri, modifier = Modifier.weight(1f).height(48.dp)) { Text("Geri") }
                    Button(onClick = {
                        onOlcuOnayla(
                            (genText.toIntOrNull() ?: sistem.varsayilanGen).coerceIn(350, 6500),
                            (yukText.toIntOrNull() ?: sistem.varsayilanYuk).coerceIn(350, 4200)
                        )
                    }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Doğramayı Oluştur") }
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
    yuklenecekPoz: KayitliPoz?,
    onYuklenecekPozTuketildi: () -> Unit,
    kayitliPozlar: List<KayitliPoz>,
    onPozKaydet: (KayitliPoz) -> Unit,
    onPozSec: (KayitliPoz) -> Unit,
    onPozSil: (Long) -> Unit,
    onYeniProje: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val kasaKalinlikPx = with(density) { 22.dp.toPx() }

    val baslangicDurum = remember(sistem, baslangicGenislik, baslangicYukseklik) {
        CizimDurumu(listOf(baslangicGenislik), listOf(baslangicYukseklik), listOf(DogramaHucre(0, 0, 0, varsayilanDolgu(sistem))), ProfilRengi.BEYAZ)
    }
    var aktifDurum by rememberSaveable(stateSaver = CizimDurumuSaver) { mutableStateOf(baslangicDurum) }
    if (yuklenecekPoz != null) {
        aktifDurum = CizimDurumu(yuklenecekPoz.sutunGenislikleri, yuklenecekPoz.satirYukseklikleri, yuklenecekPoz.hucreler, yuklenecekPoz.profilRengi)
        onYuklenecekPozTuketildi()
    }

    var kayitlarDialogAcik by rememberSaveable { mutableStateOf(false) }
    var geriYigini by remember { mutableStateOf<List<CizimDurumu>>(emptyList()) }
    var ileriYigini by remember { mutableStateOf<List<CizimDurumu>>(emptyList()) }
    var suruklenenArac by remember { mutableStateOf<AracTuru?>(null) }
    var suruklemeKonumuRoot by remember { mutableStateOf(Offset.Zero) }
    var hedefHucre by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var seciliHucre by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var cizimKutuBoundsRoot by remember { mutableStateOf(Rect.Zero) }
    var duzenlenenOlcuTipi by remember { mutableStateOf<String?>(null) }
    var duzenlenenIndex by remember { mutableStateOf(0) }
    var duzenlenenDegerText by remember { mutableStateOf("") }

    val sutunGenislikleri = aktifDurum.sutunGenislikleri
    val satirYukseklikleri = aktifDurum.satirYukseklikleri
    val hucreler = aktifDurum.hucreler
    val profilRengi = aktifDurum.profilRengi
    val toplamGen = sutunGenislikleri.sum()
    val toplamYuk = satirYukseklikleri.sum()

    val musteriPozlari = remember(kayitliPozlar, musteriAdi) {
        kayitliPozlar.filter { it.musteriAdi.equals(musteriAdi.trim(), ignoreCase = true) }.ifEmpty { kayitliPozlar }
    }

    fun gecmisKaydet() { geriYigini = geriYigini + aktifDurum; ileriYigini = emptyList() }
    fun geriAl() { val o = geriYigini.lastOrNull() ?: return; ileriYigini = ileriYigini + aktifDurum; geriYigini = geriYigini.dropLast(1); aktifDurum = o }
    fun ileriAl() { val s = ileriYigini.lastOrNull() ?: return; geriYigini = geriYigini + aktifDurum; ileriYigini = ileriYigini.dropLast(1); aktifDurum = s }

    // Yeni sütun/satır düzenine göre hücreleri yeniden kurar.
    // eskiSutun / eskiSatir: yeni indeksin ESKİ düzende hangi indekse karşılık geldiğini söyler
    // (null = yeni oluşan hücre, varsayılan dolgu verilir). Böylece araya kayıt eklenince
    // sağdaki kanatlar/lambriler kaymaz, kendi hücrelerinde kalır.
    fun hucreleriYenidenOlustur(
        yeniSutunlar: List<Int>,
        yeniSatirlar: List<Int>,
        eskiSutun: (Int) -> Int? = { it },
        eskiSatir: (Int) -> Int? = { it }
    ) {
        val eskiMap = hucreler.associateBy { "${it.satir}_${it.sutun}" }
        val liste = mutableListOf<DogramaHucre>()
        var sayac = 0
        for (r in yeniSatirlar.indices) {
            for (c in yeniSutunlar.indices) {
                val eskiR = eskiSatir(r)
                val eskiC = eskiSutun(c)
                val eskiDolgu = if (eskiR != null && eskiC != null) eskiMap["${eskiR}_${eskiC}"]?.dolgu else null
                liste.add(DogramaHucre(sayac++, r, c, eskiDolgu ?: varsayilanDolgu(sistem)))
            }
        }
        aktifDurum = aktifDurum.copy(sutunGenislikleri = yeniSutunlar, satirYukseklikleri = yeniSatirlar, hucreler = liste)
    }

    fun hucreBul(rootNokta: Offset): Pair<Int, Int>? {
        val bounds = cizimKutuBoundsRoot
        if (bounds.isEmpty || !bounds.contains(rootNokta)) return null
        val icSol = bounds.left + kasaKalinlikPx
        val icUst = bounds.top + kasaKalinlikPx
        val icGen = (bounds.width - kasaKalinlikPx * 2f).coerceAtLeast(1f)
        val icYuk = (bounds.height - kasaKalinlikPx * 2f).coerceAtLeast(1f)

        val oranX = ((rootNokta.x - icSol) / icGen).coerceIn(0f, 0.9999f)
        val oranY = ((rootNokta.y - icUst) / icYuk).coerceIn(0f, 0.9999f)

        val hedefXmm = oranX * toplamGen.coerceAtLeast(1)
        val hedefYmm = oranY * toplamYuk.coerceAtLeast(1)

        var accX = 0f
        var sutun = sutunGenislikleri.lastIndex
        for (i in sutunGenislikleri.indices) {
            accX += sutunGenislikleri[i]
            if (hedefXmm < accX) { sutun = i; break }
        }

        var accY = 0f
        var satir = satirYukseklikleri.lastIndex
        for (i in satirYukseklikleri.indices) {
            accY += satirYukseklikleri[i]
            if (hedefYmm < accY) { satir = i; break }
        }
        return satir to sutun
    }

    fun araciHucreyeUygula(arac: AracTuru, hedefSatir: Int, hedefSutun: Int) {
        if (hedefSatir !in satirYukseklikleri.indices || hedefSutun !in sutunGenislikleri.indices) return
        when (arac) {
            AracTuru.DIKEY_KAYIT -> {
                val mevcut = sutunGenislikleri[hedefSutun]
                if (mevcut >= 420) {
                    gecmisKaydet()
                    val y1 = mevcut / 2
                    val yeni = sutunGenislikleri.toMutableList().apply { removeAt(hedefSutun); add(hedefSutun, y1); add(hedefSutun + 1, mevcut - y1) }
                    hucreleriYenidenOlustur(
                        yeniSutunlar = yeni,
                        yeniSatirlar = satirYukseklikleri,
                        eskiSutun = { c ->
                            when {
                                c <= hedefSutun -> c
                                c == hedefSutun + 1 -> null
                                else -> c - 1
                            }
                        }
                    )
                    seciliHucre = hedefSatir to hedefSutun
                }
            }
            AracTuru.YATAY_KAYIT -> {
                val mevcut = satirYukseklikleri[hedefSatir]
                if (mevcut >= 420) {
                    gecmisKaydet()
                    val y1 = mevcut / 2
                    val yeni = satirYukseklikleri.toMutableList().apply { removeAt(hedefSatir); add(hedefSatir, y1); add(hedefSatir + 1, mevcut - y1) }
                    hucreleriYenidenOlustur(
                        yeniSutunlar = sutunGenislikleri,
                        yeniSatirlar = yeni,
                        eskiSatir = { r ->
                            when {
                                r <= hedefSatir -> r
                                r == hedefSatir + 1 -> null
                                else -> r - 1
                            }
                        }
                    )
                    seciliHucre = hedefSatir to hedefSutun
                }
            }
            else -> {
                gecmisKaydet()
                val dolgu = when (arac) {
                    AracTuru.SOL_KANAT -> DolguTuru.SOL_KANAT
                    AracTuru.SAG_KANAT -> DolguTuru.SAG_KANAT
                    AracTuru.CIFT_ACILIM -> DolguTuru.CIFT_ACILIM
                    AracTuru.VASISTAS -> DolguTuru.VASISTAS
                    AracTuru.SURME_KANAT -> DolguTuru.SURME_KANAT
                    AracTuru.CIFT_SURME -> DolguTuru.CIFT_SURME
                    AracTuru.DORTLU_SURME -> DolguTuru.DORTLU_SURME
                    AracTuru.LAMBRI -> DolguTuru.LAMBRI
                    else -> DolguTuru.SABIT_CAM
                }
                aktifDurum = aktifDurum.copy(
                    hucreler = hucreler.map { if (it.satir == hedefSatir && it.sutun == hedefSutun) it.copy(dolgu = dolgu) else it }
                )
                seciliHucre = hedefSatir to hedefSutun
            }
        }
    }

    val guncelHucreBul by rememberUpdatedState(::hucreBul)
    val guncelUygula by rememberUpdatedState(::araciHucreyeUygula)

    val aracListesi = remember(sistem) {
        if (sistem == SistemTuru.SURME) {
            listOf(AracTuru.DIKEY_KAYIT, AracTuru.YATAY_KAYIT, AracTuru.SURME_KANAT, AracTuru.CIFT_SURME, AracTuru.DORTLU_SURME, AracTuru.SABIT_CAM, AracTuru.LAMBRI, AracTuru.TEMIZLE)
        } else {
            listOf(AracTuru.DIKEY_KAYIT, AracTuru.YATAY_KAYIT, AracTuru.CIFT_ACILIM, AracTuru.SOL_KANAT, AracTuru.SAG_KANAT, AracTuru.VASISTAS, AracTuru.SABIT_CAM, AracTuru.LAMBRI, AracTuru.TEMIZLE)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Üst Bar
            Row(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF1A365D)).padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(musteriAdi, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${sistem.baslik} • ${profilRengi.ad} • ${toplamGen}x${toplamYuk} mm", color = Color(0xFFBEE3F8), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { geriAl() }, enabled = geriYigini.isNotEmpty(), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp), modifier = Modifier.height(30.dp)) {
                        Text("↩", fontSize = 11.sp, color = if (geriYigini.isNotEmpty()) Color.White else Color.Gray)
                    }
                    OutlinedButton(onClick = { ileriAl() }, enabled = ileriYigini.isNotEmpty(), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp), modifier = Modifier.height(30.dp)) {
                        Text("↪", fontSize = 11.sp, color = if (ileriYigini.isNotEmpty()) Color.White else Color.Gray)
                    }
                    Button(onClick = {
                        val pozNo = musteriPozlari.size + 1
                        onPozKaydet(KayitliPoz(System.currentTimeMillis(), pozNo, musteriAdi.trim().ifEmpty { "Müşteri" }, sistem, sutunGenislikleri.toList(), satirYukseklikleri.toList(), hucreler.toList(), profilRengi))
                        Toast.makeText(context, "Poz #$pozNo kaydedildi.", Toast.LENGTH_SHORT).show()
                    }, contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp), modifier = Modifier.height(30.dp)) {
                        Text("Kaydet", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { kayitlarDialogAcik = true }, contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp), modifier = Modifier.height(30.dp)) {
                        Text("Kayıt (${musteriPozlari.size})", fontSize = 10.sp, color = Color.White)
                    }
                    TextButton(onClick = onYeniProje, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp), modifier = Modifier.height(30.dp)) {
                        Text("Yeni", color = Color(0xFFFBD38D), fontSize = 10.sp)
                    }
                }
            }

            // Renk Şeridi
            Surface(color = Color(0xFFF8FAFC), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Renk:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
                    ProfilRengi.entries.forEach { renk ->
                        val secili = renk == profilRengi
                        Row(
                            modifier = Modifier.clickable {
                                if (renk != profilRengi) { gecmisKaydet(); aktifDurum = aktifDurum.copy(profilRengi = renk) }
                            }.background(if (secili) Color(0xFFDBEAFE) else Color.White, RoundedCornerShape(14.dp))
                                .border(if (secili) 1.5.dp else 1.dp, if (secili) Color(0xFF2563EB) else Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(12.dp).background(renk.anaRenk, CircleShape).border(1.dp, Color(0xFF64748B), CircleShape))
                            Spacer(Modifier.width(4.dp))
                            Text(renk.ad, fontSize = 11.sp, maxLines = 1, fontWeight = if (secili) FontWeight.Bold else FontWeight.Normal, color = Color(0xFF0F172A))
                        }
                    }
                }
            }

            // Araç Menüsü
            Surface(shadowElevation = 4.dp, color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    val hedefBilgi = hedefHucre?.let { " • Hedef: S${it.first + 1}/G${it.second + 1}" }
                        ?: seciliHucre?.let { " • Seçili: S${it.first + 1}/G${it.second + 1}" } ?: ""
                    Text("Sürükle-bırak veya göze dokunup araca tıkla$hedefBilgi", fontSize = 10.sp, color = Color(0xFF475569))
                    aracListesi.chunked(5).forEach { satirAraclari ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            satirAraclari.forEach { arac ->
                                var chipBoundsRoot by remember { mutableStateOf(Rect.Zero) }
                                val vurgulu = arac in listOf(AracTuru.CIFT_ACILIM, AracTuru.CIFT_SURME, AracTuru.DORTLU_SURME)
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.weight(1f)
                                        .onGloballyPositioned { chipBoundsRoot = it.boundsInRoot() }
                                        .pointerInput(arac) {
                                            detectTapGestures(
                                                onTap = {
                                                    seciliHucre?.let { (sr, sc) -> guncelUygula(arac, sr, sc) }
                                                }
                                            )
                                        }
                                        .pointerInput(arac) {
                                            // ÖNEMLİ: Konum her olayda "chip'in sol-üst köşesi + change.position"
                                            // ile MUTLAK olarak hesaplanır. Önceki sürümde konum, ekran yeniden
                                            // çizilmeden okunan eski bir değerin üstüne eklenerek biriktiriliyordu;
                                            // bu yüzden sayım ekranın sol üstünden başlıyor ve bırakılan kanat
                                            // hep soldaki göze düşüyordu.
                                            detectDragGestures(
                                                onDragStart = { offset ->
                                                    suruklenenArac = arac
                                                    val root = chipBoundsRoot.topLeft + offset
                                                    suruklemeKonumuRoot = root
                                                    hedefHucre = guncelHucreBul(root)
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    val root = chipBoundsRoot.topLeft + change.position
                                                    suruklemeKonumuRoot = root
                                                    hedefHucre = guncelHucreBul(root)
                                                },
                                                onDragEnd = {
                                                    val a = suruklenenArac
                                                    val h = hedefHucre
                                                    if (a != null && h != null) {
                                                        guncelUygula(a, h.first, h.second)
                                                    }
                                                    suruklenenArac = null
                                                    hedefHucre = null
                                                },
                                                onDragCancel = {
                                                    suruklenenArac = null
                                                    hedefHucre = null
                                                }
                                            )
                                        }
                                        .background(
                                            when { vurgulu -> Color(0xFFDBEAFE); arac == AracTuru.TEMIZLE -> Color(0xFFFEF3C7); else -> Color(0xFFF1F5F9) },
                                            RoundedCornerShape(6.dp)
                                        )
                                        .border(if (vurgulu) 1.5.dp else 1.dp, if (vurgulu) Color(0xFF2563EB) else Color(0xFF94A3B8), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 2.dp, vertical = 7.dp)
                                ) {
                                    Text(arac.kisa, fontWeight = if (vurgulu) FontWeight.Bold else FontWeight.SemiBold, fontSize = 10.5.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip, textAlign = TextAlign.Center, color = if (vurgulu) Color(0xFF1E3A8A) else Color(0xFF0F172A))
                                }
                            }
                            repeat(5 - satirAraclari.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            // Ölçülü & Orantılı 3D Çizim Alanı
            Column(modifier = Modifier.weight(1f).fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                OlcuEtiketi("Genişlik: $toplamGen mm ✎") { duzenlenenOlcuTipi = "TOPLAM_GEN"; duzenlenenDegerText = toplamGen.toString() }
                if (sutunGenislikleri.size > 1) {
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(0.92f), horizontalArrangement = Arrangement.SpaceEvenly) {
                        sutunGenislikleri.forEachIndexed { idx, gen ->
                            OlcuEtiketi("A${idx + 1}: $gen ✎", kucuk = true) { duzenlenenOlcuTipi = "SUTUN"; duzenlenenIndex = idx; duzenlenenDegerText = gen.toString() }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))

                Row(modifier = Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.padding(end = 6.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OlcuEtiketi("Boy\n$toplamYuk\n✎", kucuk = true) { duzenlenenOlcuTipi = "TOPLAM_YUK"; duzenlenenDegerText = toplamYuk.toString() }
                        if (satirYukseklikleri.size > 1) {
                            satirYukseklikleri.forEachIndexed { idx, yuk ->
                                OlcuEtiketi("K${idx + 1}: $yuk\n✎", kucuk = true) { duzenlenenOlcuTipi = "SATIR"; duzenlenenIndex = idx; duzenlenenDegerText = yuk.toString() }
                            }
                        }
                    }

                    BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxHeight().padding(4.dp), contentAlignment = Alignment.Center) {
                        val oran = toplamGen.toFloat() / toplamYuk.coerceAtLeast(1).toFloat()
                        val maxW = maxWidth
                        val maxH = maxHeight
                        val (kutuW, kutuH) = if (maxW / maxH > oran) {
                            val h = maxH
                            (h * oran) to h
                        } else {
                            val w = maxW
                            w to (w / oran.coerceAtLeast(0.25f))
                        }

                        var canvasCoordsRoot by remember { mutableStateOf<LayoutCoordinates?>(null) }

                        Canvas(
                            modifier = Modifier
                                .width(kutuW)
                                .height(kutuH)
                                .onGloballyPositioned {
                                    canvasCoordsRoot = it
                                    cizimKutuBoundsRoot = it.boundsInRoot()
                                }
                                .pointerInput(Unit) {
                                    detectTapGestures { localPos ->
                                        val coords = canvasCoordsRoot ?: return@detectTapGestures
                                        val rootPos = coords.localToRoot(localPos)
                                        seciliHucre = guncelHucreBul(rootPos)
                                    }
                                }
                        ) {
                            val kasaKalinlik = 22.dp.toPx()
                            val kayitKalinlik = 15.dp.toPx()
                            val renk = profilRengi

                            drawRoundRect(
                                color = Color.Black.copy(alpha = 0.18f),
                                topLeft = Offset(6.dp.toPx(), 8.dp.toPx()),
                                size = size,
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(renk.acikRenk, renk.anaRenk, renk.koyuRenk),
                                    start = Offset.Zero,
                                    end = Offset(size.width, size.height)
                                ),
                                topLeft = Offset.Zero,
                                size = size
                            )
                            drawRect(color = renk.cizgiRengi, topLeft = Offset.Zero, size = size, style = Stroke(width = 2.dp.toPx()))

                            val icSol = kasaKalinlik
                            val icUst = kasaKalinlik
                            val icGen = (size.width - kasaKalinlik * 2).coerceAtLeast(10f)
                            val icYuk = (size.height - kasaKalinlik * 2).coerceAtLeast(10f)

                            drawLine(renk.cizgiRengi.copy(alpha = 0.75f), Offset.Zero, Offset(icSol, icUst), 1.3.dp.toPx())
                            drawLine(renk.cizgiRengi.copy(alpha = 0.75f), Offset(size.width, 0f), Offset(icSol + icGen, icUst), 1.3.dp.toPx())
                            drawLine(renk.cizgiRengi.copy(alpha = 0.75f), Offset(0f, size.height), Offset(icSol, icUst + icYuk), 1.3.dp.toPx())
                            drawLine(renk.cizgiRengi.copy(alpha = 0.75f), Offset(size.width, size.height), Offset(icSol + icGen, icUst + icYuk), 1.3.dp.toPx())

                            drawRect(color = renk.cizgiRengi, topLeft = Offset(icSol, icUst), size = Size(icGen, icYuk), style = Stroke(width = 1.8.dp.toPx()))

                            var mevcutY = icUst
                            for (r in satirYukseklikleri.indices) {
                                val hucreYuk = icYuk * (satirYukseklikleri[r].toFloat() / toplamYuk.coerceAtLeast(1).toFloat())
                                var mevcutX = icSol
                                for (c in sutunGenislikleri.indices) {
                                    val hucreGen = icGen * (sutunGenislikleri[c].toFloat() / toplamGen.coerceAtLeast(1).toFloat())
                                    val dolgu = hucreler.find { it.satir == r && it.sutun == c }?.dolgu ?: varsayilanDolgu(sistem)
                                    cizHucre3D(mevcutX, mevcutY, hucreGen, hucreYuk, dolgu, renk)

                                    if (c < sutunGenislikleri.lastIndex) {
                                        val kx = mevcutX + hucreGen
                                        drawRect(
                                            brush = Brush.horizontalGradient(listOf(renk.acikRenk, renk.anaRenk, renk.koyuRenk), kx - kayitKalinlik / 2, kx + kayitKalinlik / 2),
                                            topLeft = Offset(kx - kayitKalinlik / 2, icUst),
                                            size = Size(kayitKalinlik, icYuk)
                                        )
                                        drawRect(renk.cizgiRengi, Offset(kx - kayitKalinlik / 2, icUst), Size(kayitKalinlik, icYuk), style = Stroke(width = 1.5.dp.toPx()))
                                    }
                                    mevcutX += hucreGen
                                }
                                if (r < satirYukseklikleri.lastIndex) {
                                    val ky = mevcutY + hucreYuk
                                    drawRect(
                                        brush = Brush.verticalGradient(listOf(renk.acikRenk, renk.anaRenk, renk.koyuRenk), ky - kayitKalinlik / 2, ky + kayitKalinlik / 2),
                                        topLeft = Offset(icSol, ky - kayitKalinlik / 2),
                                        size = Size(icGen, kayitKalinlik)
                                    )
                                    drawRect(renk.cizgiRengi, Offset(icSol, ky - kayitKalinlik / 2), Size(icGen, kayitKalinlik), style = Stroke(width = 1.5.dp.toPx()))
                                }
                                mevcutY += hucreYuk
                            }

                            val vurguluHucre = hedefHucre ?: seciliHucre
                            vurguluHucre?.let { (hr, hc) ->
                                if (hr in satirYukseklikleri.indices && hc in sutunGenislikleri.indices) {
                                    val hSol = icSol + icGen * (sutunGenislikleri.take(hc).sum().toFloat() / toplamGen.coerceAtLeast(1))
                                    val hUst = icUst + icYuk * (satirYukseklikleri.take(hr).sum().toFloat() / toplamYuk.coerceAtLeast(1))
                                    val hGen = icGen * (sutunGenislikleri[hc].toFloat() / toplamGen.coerceAtLeast(1))
                                    val hYuk = icYuk * (satirYukseklikleri[hr].toFloat() / toplamYuk.coerceAtLeast(1))
                                    drawRect(color = Color(0xFF2563EB).copy(alpha = if (hedefHucre != null) 0.25f else 0.12f), topLeft = Offset(hSol, hUst), size = Size(hGen, hYuk))
                                    drawRect(color = Color(0xFF1D4ED8), topLeft = Offset(hSol, hUst), size = Size(hGen, hYuk), style = Stroke(width = 3.dp.toPx()))
                                }
                            }
                        }
                    }
                }
            }
        }

        suruklenenArac?.let { arac ->
            Box(
                modifier = Modifier.offset { IntOffset((suruklemeKonumuRoot.x - 65f).roundToInt(), (suruklemeKonumuRoot.y - 60f).roundToInt()) }
                    .background(Color(0xFF1E40AF), RoundedCornerShape(8.dp)).padding(horizontal = 14.dp, vertical = 10.dp)
            ) { Text(arac.ad, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        }
    }

    if (kayitlarDialogAcik) {
        val gosterilecek = musteriPozlari.ifEmpty {
            listOf(KayitliPoz(0L, 1, musteriAdi.trim().ifEmpty { "Müşteri" }, sistem, sutunGenislikleri, satirYukseklikleri, hucreler, profilRengi))
        }
        AlertDialog(
            onDismissRequest = { kayitlarDialogAcik = false },
            title = { Text("$musteriAdi - Kayıtlı Pozlar", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    gosterilecek.forEach { poz ->
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))) {
                            Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Poz #${poz.pozNo} • ${poz.sistem.baslik}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("${poz.profilRengi.ad} • ${poz.toplamGen}x${poz.toplamYuk} mm", fontSize = 11.sp, color = Color(0xFF475569))
                                }
                                if (musteriPozlari.isNotEmpty()) {
                                    Row {
                                        TextButton(onClick = { onPozSec(poz); kayitlarDialogAcik = false }) { Text("Aç", fontSize = 11.sp) }
                                        TextButton(onClick = { onPozSil(poz.pozId) }) { Text("Sil", fontSize = 11.sp, color = Color(0xFFDC2626)) }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val ad = musteriPozlariTekSayfaJpgKaydet(context, musteriAdi.trim().ifEmpty { "Musteri" }, gosterilecek)
                    Toast.makeText(context, if (ad != null) "Galeriye kaydedildi: $ad" else "JPG kaydedilemedi.", Toast.LENGTH_LONG).show()
                }) { Text("JPG Galeriye Kaydet") }
            },
            dismissButton = { TextButton(onClick = { kayitlarDialogAcik = false }) { Text("Kapat") } }
        )
    }

    if (duzenlenenOlcuTipi != null) {
        val sonSutunIdx = sutunGenislikleri.lastIndex
        val sonSatirIdx = satirYukseklikleri.lastIndex
        AlertDialog(
            onDismissRequest = { duzenlenenOlcuTipi = null },
            title = { Text("Ölçü Düzenle (mm)", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        when (duzenlenenOlcuTipi) {
                            "SUTUN" -> "Değişim en son ara ölçüden (A${sonSutunIdx + 1}) düşülür/eklenir."
                            "SATIR" -> "Değişim en son ara ölçüden (K${sonSatirIdx + 1}) düşülür/eklenir."
                            else -> "Yeni kasa ölçüsü girin."
                        },
                        fontSize = 12.sp, color = Color(0xFF475569)
                    )
                    OutlinedTextField(value = duzenlenenDegerText, onValueChange = { duzenlenenDegerText = it.filter { c -> c.isDigit() } }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val girilen = duzenlenenDegerText.toIntOrNull() ?: 600
                    gecmisKaydet()
                    when (duzenlenenOlcuTipi) {
                        "TOPLAM_GEN" -> {
                            val yeniToplam = girilen.coerceIn(350, 6500)
                            val mevcut = sutunGenislikleri.sum().coerceAtLeast(1)
                            val oranli = sutunGenislikleri.map { ((it.toFloat() / mevcut) * yeniToplam).roundToInt().coerceAtLeast(180) }.toMutableList()
                            oranli[oranli.lastIndex] = (oranli.last() + (yeniToplam - oranli.sum())).coerceAtLeast(180)
                            aktifDurum = aktifDurum.copy(sutunGenislikleri = oranli)
                        }
                        "TOPLAM_YUK" -> {
                            val yeniToplam = girilen.coerceIn(350, 4200)
                            val mevcut = satirYukseklikleri.sum().coerceAtLeast(1)
                            val oranli = satirYukseklikleri.map { ((it.toFloat() / mevcut) * yeniToplam).roundToInt().coerceAtLeast(180) }.toMutableList()
                            oranli[oranli.lastIndex] = (oranli.last() + (yeniToplam - oranli.sum())).coerceAtLeast(180)
                            aktifDurum = aktifDurum.copy(satirYukseklikleri = oranli)
                        }
                        "SUTUN" -> {
                            if (sutunGenislikleri.size == 1) {
                                aktifDurum = aktifDurum.copy(sutunGenislikleri = listOf(girilen.coerceIn(350, 6500)))
                            } else {
                                val liste = sutunGenislikleri.toMutableList()
                                val minB = 180
                                if (duzenlenenIndex == sonSutunIdx) {
                                    liste[sonSutunIdx] = girilen.coerceIn(minB, 6500)
                                } else {
                                    val hedef = liste.sum()
                                    val sabit = liste.filterIndexed { i, _ -> i != duzenlenenIndex && i != sonSutunIdx }.sum()
                                    val yeniSecili = girilen.coerceIn(minB, (hedef - sabit - minB).coerceAtLeast(minB))
                                    liste[duzenlenenIndex] = yeniSecili
                                    liste[sonSutunIdx] = (hedef - sabit - yeniSecili).coerceAtLeast(minB)
                                }
                                aktifDurum = aktifDurum.copy(sutunGenislikleri = liste)
                            }
                        }
                        "SATIR" -> {
                            if (satirYukseklikleri.size == 1) {
                                aktifDurum = aktifDurum.copy(satirYukseklikleri = listOf(girilen.coerceIn(350, 4200)))
                            } else {
                                val liste = satirYukseklikleri.toMutableList()
                                val minB = 180
                                if (duzenlenenIndex == sonSatirIdx) {
                                    liste[sonSatirIdx] = girilen.coerceIn(minB, 4200)
                                } else {
                                    val hedef = liste.sum()
                                    val sabit = liste.filterIndexed { i, _ -> i != duzenlenenIndex && i != sonSatirIdx }.sum()
                                    val yeniSecili = girilen.coerceIn(minB, (hedef - sabit - minB).coerceAtLeast(minB))
                                    liste[duzenlenenIndex] = yeniSecili
                                    liste[sonSatirIdx] = (hedef - sabit - yeniSecili).coerceAtLeast(minB)
                                }
                                aktifDurum = aktifDurum.copy(satirYukseklikleri = liste)
                            }
                        }
                    }
                    duzenlenenOlcuTipi = null
                }) { Text("Uygula") }
            },
            dismissButton = { TextButton(onClick = { duzenlenenOlcuTipi = null }) { Text("İptal") } }
        )
    }
}

@Composable
fun OlcuEtiketi(metin: String, kucuk: Boolean = false, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color.White,
        modifier = Modifier.border(1.dp, Color(0xFF2563EB), RoundedCornerShape(6.dp)).clickable { onClick() }
    ) {
        Text(metin, fontSize = if (kucuk) 10.5.sp else 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A), textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp))
    }
}

private fun DrawScope.cizKulp3D(x: Float, y: Float, renk: ProfilRengi) {
    val metal = if (renk == ProfilRengi.ANTRASIT) Color(0xFFE2E8F0) else Color(0xFF1E293B)
    drawRoundRect(color = Color.Black.copy(alpha = 0.25f), topLeft = Offset(x - 2.dp.toPx(), y - 10.dp.toPx()), size = Size(6.dp.toPx(), 24.dp.toPx()), cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()))
    drawRoundRect(color = metal, topLeft = Offset(x - 3.dp.toPx(), y - 12.dp.toPx()), size = Size(6.dp.toPx(), 24.dp.toPx()), cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()))
}

private fun DrawScope.cizHucre3D(sol: Float, ust: Float, gen: Float, yuk: Float, dolgu: DolguTuru, renk: ProfilRengi) {
    val ic = 3.dp.toPx()
    val s = sol + ic; val u = ust + ic
    val g = (gen - ic * 2).coerceAtLeast(4f)
    val y = (yuk - ic * 2).coerceAtLeast(4f)

    if (dolgu == DolguTuru.LAMBRI) {
        drawRect(brush = Brush.horizontalGradient(listOf(renk.acikRenk, renk.anaRenk, renk.koyuRenk), s, s + g), topLeft = Offset(s, u), size = Size(g, y))
        val adim = 14.dp.toPx()
        var lx = s + adim
        while (lx < s + g) {
            drawLine(renk.cizgiRengi.copy(alpha = 0.65f), Offset(lx, u), Offset(lx, u + y), 1.5.dp.toPx())
            lx += adim
        }
    } else {
        drawRect(brush = Brush.linearGradient(listOf(Color(0xFFE0F2FE), Color(0xFF93C5FD), Color(0xFF60A5FA).copy(alpha = 0.45f)), Offset(s, u), Offset(s + g, u + y)), topLeft = Offset(s, u), size = Size(g, y))
        val camParlama = Path().apply {
            moveTo(s + g * 0.12f, u + y)
            lineTo(s + g * 0.48f, u)
            lineTo(s + g * 0.66f, u)
            lineTo(s + g * 0.30f, u + y)
            close()
        }
        drawPath(camParlama, Color.White.copy(alpha = 0.26f))
    }

    drawRect(renk.cizgiRengi, Offset(s, u), Size(g, y), style = Stroke(width = 1.5.dp.toPx()))

    val kanatMi = dolgu in listOf(DolguTuru.SOL_KANAT, DolguTuru.SAG_KANAT, DolguTuru.CIFT_ACILIM, DolguTuru.VASISTAS, DolguTuru.SURME_KANAT, DolguTuru.CIFT_SURME, DolguTuru.DORTLU_SURME)
    if (kanatMi && g > 16.dp.toPx() && y > 16.dp.toPx()) {
        val kPay = 8.dp.toPx()
        drawRect(brush = Brush.linearGradient(listOf(renk.acikRenk, renk.anaRenk, renk.koyuRenk), Offset(s, u), Offset(s + g, u + y)), topLeft = Offset(s, u), size = Size(g, y), style = Stroke(width = kPay))
        drawRect(renk.cizgiRengi, Offset(s, u), Size(g, y), style = Stroke(width = 1.5.dp.toPx()))
        drawRect(renk.cizgiRengi, Offset(s + kPay, u + kPay), Size(g - kPay * 2, y - kPay * 2), style = Stroke(width = 1.2.dp.toPx()))
    }

    val kesikli = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
    val cizgi = Color(0xFF0F172A)
    when (dolgu) {
        DolguTuru.SOL_KANAT, DolguTuru.SAG_KANAT -> {
            // Sivri uç menteşe tarafında, kulp karşı tarafta.
            val solda = menteseSoldaMi(dolgu)
            val menteseX = if (solda) s else s + g
            val kulpX = if (solda) s + g else s
            drawLine(cizgi, Offset(kulpX, u), Offset(menteseX, u + y / 2f), 1.8.dp.toPx(), pathEffect = kesikli)
            drawLine(cizgi, Offset(kulpX, u + y), Offset(menteseX, u + y / 2f), 1.8.dp.toPx(), pathEffect = kesikli)
            cizKulp3D(if (solda) s + g - 4.dp.toPx() else s + 4.dp.toPx(), u + y / 2f, renk)
        }
        DolguTuru.CIFT_ACILIM -> {
            // Yana açılım: menteşe solda, kulp sağda
            drawLine(cizgi, Offset(s + g, u), Offset(s, u + y / 2f), 1.8.dp.toPx(), pathEffect = kesikli)
            drawLine(cizgi, Offset(s + g, u + y), Offset(s, u + y / 2f), 1.8.dp.toPx(), pathEffect = kesikli)
            // Üstten (kip) açılım: menteşe altta
            drawLine(cizgi, Offset(s, u), Offset(s + g / 2f, u + y), 1.8.dp.toPx(), pathEffect = kesikli)
            drawLine(cizgi, Offset(s + g, u), Offset(s + g / 2f, u + y), 1.8.dp.toPx(), pathEffect = kesikli)
            cizKulp3D(s + g - 4.dp.toPx(), u + y / 2f, renk)
        }
        DolguTuru.VASISTAS -> {
            // Menteşe altta
            drawLine(cizgi, Offset(s, u), Offset(s + g / 2f, u + y), 1.8.dp.toPx(), pathEffect = kesikli)
            drawLine(cizgi, Offset(s + g, u), Offset(s + g / 2f, u + y), 1.8.dp.toPx(), pathEffect = kesikli)
        }
        DolguTuru.SURME_KANAT -> {
            val okY = u + y / 2f
            drawLine(cizgi, Offset(s + g * 0.25f, okY), Offset(s + g * 0.75f, okY), 2.5.dp.toPx())
            val ok = Path().apply { moveTo(s + g * 0.75f, okY); lineTo(s + g * 0.75f - 10.dp.toPx(), okY - 6.dp.toPx()); lineTo(s + g * 0.75f - 10.dp.toPx(), okY + 6.dp.toPx()); close() }
            drawPath(ok, cizgi)
            cizKulp3D(s + g * 0.52f, okY, renk)
        }
        DolguTuru.CIFT_SURME -> {
            val ortaX = s + g / 2f
            drawRect(renk.anaRenk, Offset(ortaX - 5.dp.toPx(), u), Size(10.dp.toPx(), y))
            drawRect(renk.cizgiRengi, Offset(ortaX - 5.dp.toPx(), u), Size(10.dp.toPx(), y), style = Stroke(width = 1.6.dp.toPx()))
            val okY = u + y / 2f
            drawLine(cizgi, Offset(s + g * 0.14f, okY), Offset(s + g * 0.38f, okY), 2.dp.toPx())
            drawLine(cizgi, Offset(s + g * 0.62f, okY), Offset(s + g * 0.86f, okY), 2.dp.toPx())
            cizKulp3D(ortaX, okY, renk)
        }
        DolguTuru.DORTLU_SURME -> {
            val ceyrek = g / 4f
            for (k in 1..3) {
                val kx = s + ceyrek * k
                drawRect(renk.anaRenk, Offset(kx - 4.dp.toPx(), u), Size(8.dp.toPx(), y))
                drawRect(renk.cizgiRengi, Offset(kx - 4.dp.toPx(), u), Size(8.dp.toPx(), y), style = Stroke(width = 1.5.dp.toPx()))
            }
            cizKulp3D(s + g / 2f, u + y / 2f, renk)
        }
        else -> Unit
    }
}

private fun musteriPozlariTekSayfaJpgKaydet(context: Context, musteriAdi: String, pozlar: List<KayitliPoz>): String? {
    val sayfaGenislik = 1080
    val pozKartYukseklik = 440
    val baslikYukseklik = 130
    val kenarBosluk = 32
    val kartAraligi = 24
    val toplamYukseklik = baslikYukseklik + kenarBosluk + pozlar.size * (pozKartYukseklik + kartAraligi) + kenarBosluk

    val bitmap = Bitmap.createBitmap(sayfaGenislik, toplamYukseklik, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(AndroidColor.parseColor("#EEF2F6"))

    val baslikPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#0F172A"); textSize = 36f; isFakeBoldText = true }
    val altPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#334155"); textSize = 22f }
    val kartPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.WHITE }
    val kartKenar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#CBD5E1"); style = Paint.Style.STROKE; strokeWidth = 2f }

    canvas.drawText("MÜŞTERİ: $musteriAdi", kenarBosluk.toFloat(), 58f, baslikPaint)
    canvas.drawText("Toplam Poz: ${pozlar.size} • ProWindoor 3D Tek Sayfa", kenarBosluk.toFloat(), 96f, altPaint)

    var mevcutY = baslikYukseklik + kenarBosluk
    pozlar.forEachIndexed { idx, poz ->
        val sol = kenarBosluk.toFloat(); val ust = mevcutY.toFloat()
        val sag = (sayfaGenislik - kenarBosluk).toFloat(); val alt = ust + pozKartYukseklik
        canvas.drawRect(sol, ust, sag, alt, kartPaint)
        canvas.drawRect(sol, ust, sag, alt, kartKenar)

        canvas.drawText("Poz #${idx + 1} (${poz.sistem.baslik} • ${poz.profilRengi.ad})", sol + 24f, ust + 42f, baslikPaint.apply { textSize = 26f })
        baslikPaint.textSize = 36f
        canvas.drawText("Ölçü: ${poz.toplamGen} x ${poz.toplamYuk} mm", sol + 24f, ust + 78f, altPaint)
        canvas.drawText("Ara Enler: ${poz.sutunGenislikleri.joinToString(" + ")} mm", sol + 24f, ust + 114f, altPaint)
        canvas.drawText("Ara Boylar: ${poz.satirYukseklikleri.joinToString(" + ")} mm", sol + 24f, ust + 150f, altPaint)

        val oran = poz.toplamGen.toFloat() / max(poz.toplamYuk, 1).toFloat()
        val maxW = 420f; val maxH = 360f
        val (wPx, hPx) = if (maxW / maxH > oran) (maxH * oran) to maxH else maxW to (maxW / max(oran, 0.25f))
        pozBitmapCiz3D(canvas, sag - 32f - wPx, ust + (pozKartYukseklik - hPx) / 2f, wPx, hPx, poz)
        mevcutY += pozKartYukseklik + kartAraligi
    }

    val dosyaAdi = "ProWindoor_${musteriAdi.replace(Regex("[^a-zA-Z0-9ğüşıöçĞÜŞİÖÇ_-]+"), "_")}_${System.currentTimeMillis()}.jpg"
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, dosyaAdi)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ProWindoor")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
    return try {
        val out: OutputStream = resolver.openOutputStream(uri) ?: return null
        out.use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear(); values.put(MediaStore.Images.Media.IS_PENDING, 0); resolver.update(uri, values, null, null)
        }
        bitmap.recycle(); dosyaAdi
    } catch (_: Exception) {
        resolver.delete(uri, null, null); bitmap.recycle(); null
    }
}

private fun pozBitmapCiz3D(canvas: AndroidCanvas, sol: Float, ust: Float, gen: Float, yuk: Float, poz: KayitliPoz) {
    val renk = poz.profilRengi
    val kasa = 14f; val kayit = 10f
    val grad = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(sol, ust, sol + gen, ust + yuk, intArrayOf(renk.acikRenk.toArgb(), renk.anaRenk.toArgb(), renk.koyuRenk.toArgb()), null, Shader.TileMode.CLAMP)
    }
    val cizgi = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = renk.cizgiRengi.toArgb(); style = Paint.Style.STROKE; strokeWidth = 2f }
    canvas.drawRect(sol, ust, sol + gen, ust + yuk, grad)
    canvas.drawRect(sol, ust, sol + gen, ust + yuk, cizgi)

    val icSol = sol + kasa; val icUst = ust + kasa
    val icGen = max(gen - kasa * 2, 10f); val icYuk = max(yuk - kasa * 2, 10f)
    canvas.drawLine(sol, ust, icSol, icUst, cizgi)
    canvas.drawLine(sol + gen, ust, icSol + icGen, icUst, cizgi)
    canvas.drawLine(sol, ust + yuk, icSol, icUst + icYuk, cizgi)
    canvas.drawLine(sol + gen, ust + yuk, icSol + icGen, icUst + icYuk, cizgi)
    canvas.drawRect(icSol, icUst, icSol + icGen, icUst + icYuk, cizgi)

    val cam = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color(0xFF93C5FD).toArgb() }
    val lambri = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = renk.anaRenk.toArgb() }
    val kesikli = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#0F172A"); style = Paint.Style.STROKE; strokeWidth = 2f; pathEffect = DashPathEffect(floatArrayOf(10f, 7f), 0f) }

    var curY = icUst
    for (r in poz.satirYukseklikleri.indices) {
        val hPx = icYuk * (poz.satirYukseklikleri[r].toFloat() / max(poz.toplamYuk, 1).toFloat())
        var curX = icSol
        for (c in poz.sutunGenislikleri.indices) {
            val wPx = icGen * (poz.sutunGenislikleri[c].toFloat() / max(poz.toplamGen, 1).toFloat())
            val dolgu = poz.hucreler.find { it.satir == r && it.sutun == c }?.dolgu ?: varsayilanDolgu(poz.sistem)
            val s = curX + 3f; val u = curY + 3f; val g = max(wPx - 6f, 4f); val y = max(hPx - 6f, 4f)
            canvas.drawRect(s, u, s + g, u + y, if (dolgu == DolguTuru.LAMBRI) lambri else cam)
            canvas.drawRect(s, u, s + g, u + y, cizgi)
            when (dolgu) {
                DolguTuru.SOL_KANAT, DolguTuru.SAG_KANAT -> {
                    val solda = menteseSoldaMi(dolgu)
                    val menteseX = if (solda) s else s + g
                    val kulpX = if (solda) s + g else s
                    canvas.drawLine(kulpX, u, menteseX, u + y / 2f, kesikli)
                    canvas.drawLine(kulpX, u + y, menteseX, u + y / 2f, kesikli)
                }
                DolguTuru.CIFT_ACILIM -> {
                    canvas.drawLine(s + g, u, s, u + y / 2f, kesikli)
                    canvas.drawLine(s + g, u + y, s, u + y / 2f, kesikli)
                    canvas.drawLine(s, u, s + g / 2f, u + y, kesikli)
                    canvas.drawLine(s + g, u, s + g / 2f, u + y, kesikli)
                }
                DolguTuru.VASISTAS -> {
                    canvas.drawLine(s, u, s + g / 2f, u + y, kesikli)
                    canvas.drawLine(s + g, u, s + g / 2f, u + y, kesikli)
                }
                DolguTuru.SURME_KANAT -> { val p = AndroidPath().apply { moveTo(s + g * 0.25f, u + y / 2f); lineTo(s + g * 0.75f, u + y / 2f) }; canvas.drawPath(p, cizgi) }
                DolguTuru.CIFT_SURME -> { canvas.drawRect(s + g / 2f - 4f, u, s + g / 2f + 4f, u + y, grad); canvas.drawRect(s + g / 2f - 4f, u, s + g / 2f + 4f, u + y, cizgi) }
                DolguTuru.DORTLU_SURME -> for (k in 1..3) { val kx = s + (g / 4f) * k; canvas.drawRect(kx - 3f, u, kx + 3f, u + y, grad); canvas.drawRect(kx - 3f, u, kx + 3f, u + y, cizgi) }
                else -> Unit
            }
            if (c < poz.sutunGenislikleri.lastIndex) {
                val kx = curX + wPx
                canvas.drawRect(kx - kayit / 2f, icUst, kx + kayit / 2f, icUst + icYuk, grad)
                canvas.drawRect(kx - kayit / 2f, icUst, kx + kayit / 2f, icUst + icYuk, cizgi)
            }
            curX += wPx
        }
        if (r < poz.satirYukseklikleri.lastIndex) {
            val ky = curY + hPx
            canvas.drawRect(icSol, ky - kayit / 2f, icSol + icGen, ky + kayit / 2f, grad)
            canvas.drawRect(icSol, ky - kayit / 2f, icSol + icGen, ky + kayit / 2f, cizgi)
        }
        curY += hPx
    }
}
