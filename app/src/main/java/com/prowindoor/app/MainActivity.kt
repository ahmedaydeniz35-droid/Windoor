package com.prowindoor.app

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path as AndroidPath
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.OutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class Adim {
    MUSTERI,
    SISTEM,
    OLCU,
    CIZIM
}

enum class SistemTuru(
    val baslik: String,
    val aciklama: String,
    val varsayilanGen: Int,
    val varsayilanYuk: Int
) {
    ACILIR(
        baslik = "Açılır Sistem",
        aciklama = "70'lik / 80'lik Seri Pencere & Balkon Kapısı",
        varsayilanGen = 1800,
        varsayilanYuk = 1500
    ),
    SURME(
        baslik = "Sürme Sistem",
        aciklama = "Tekli, Çift Kanat & 4'lü Sürme Kapı / Pencere",
        varsayilanGen = 2400,
        varsayilanYuk = 2100
    )
}

enum class ProfilRengi(
    val ad: String,
    val anaRenk: Color,
    val acikRenk: Color,
    val koyuRenk: Color,
    val cizgiRengi: Color
) {
    BEYAZ(
        ad = "Beyaz",
        anaRenk = Color(0xFFF8FAFC),
        acikRenk = Color(0xFFFFFFFF),
        koyuRenk = Color(0xFFCBD5E1),
        cizgiRengi = Color(0xFF334155)
    ),
    ANTRASIT(
        ad = "Antrasit",
        anaRenk = Color(0xFF374151),
        acikRenk = Color(0xFF4B5563),
        koyuRenk = Color(0xFF1F2937),
        cizgiRengi = Color(0xFF111827)
    ),
    ALTIN_MESE(
        ad = "Altın Meşe",
        anaRenk = Color(0xFFC68B3E),
        acikRenk = Color(0xFFD9A35A),
        koyuRenk = Color(0xFF966424),
        cizgiRengi = Color(0xFF452B0A)
    ),
    KOYU_CEVIZ(
        ad = "Koyu Ceviz",
        anaRenk = Color(0xFF5C3A21),
        acikRenk = Color(0xFF784E30),
        koyuRenk = Color(0xFF3D2514),
        cizgiRengi = Color(0xFF241409)
    ),
    KREM(
        ad = "Krem",
        anaRenk = Color(0xFFF3EAD8),
        acikRenk = Color(0xFFFAF5EA),
        koyuRenk = Color(0xFFD8CCB4),
        cizgiRengi = Color(0xFF4A4235)
    )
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

data class DogramaHucre(
    val id: Int,
    val satir: Int,
    val sutun: Int,
    val dolgu: DolguTuru = DolguTuru.SABIT_CAM
)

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
    val parsed = raw
        ?.split(";")
        ?.filter { it.isNotBlank() }
        ?.mapNotNull { item ->
            val p = item.split(":")
            val id = p.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val r = p.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
            val c = p.getOrNull(2)?.toIntOrNull() ?: return@mapNotNull null
            val dolgu = p.getOrNull(3)?.let { runCatching { DolguTuru.valueOf(it) }.getOrNull() } ?: DolguTuru.SABIT_CAM
            DogramaHucre(id = id, satir = r, sutun = c, dolgu = dolgu)
        }
    return if (parsed.isNullOrEmpty()) {
        listOf(DogramaHucre(0, 0, 0, DolguTuru.SABIT_CAM))
    } else {
        parsed
    }
}

private val CizimDurumuSaver: Saver<CizimDurumu, String> = Saver(
    save = { durum ->
        val sutunStr = durum.sutunGenislikleri.joinToString(",")
        val satirStr = durum.satirYukseklikleri.joinToString(",")
        "${sutunStr}|${satirStr}|${durum.profilRengi.name}|${hucreleriSerilestir(durum.hucreler)}"
    },
    restore = { raw ->
        val parts = raw.split("|", limit = 4)
        val sutunlar = parts.getOrNull(0)?.split(",")?.mapNotNull { it.toIntOrNull() }?.ifEmpty { listOf(1800) } ?: listOf(1800)
        val satirlar = parts.getOrNull(1)?.split(",")?.mapNotNull { it.toIntOrNull() }?.ifEmpty { listOf(1500) } ?: listOf(1500)
        val renk = parts.getOrNull(2)?.let { runCatching { ProfilRengi.valueOf(it) }.getOrNull() } ?: ProfilRengi.BEYAZ
        CizimDurumu(
            sutunGenislikleri = sutunlar,
            satirYukseklikleri = satirlar,
            hucreler = hucreleriCozumle(parts.getOrNull(3)),
            profilRengi = renk
        )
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
        if (raw.isBlank()) {
            emptyList()
        } else {
            raw.split("##").filter { it.isNotBlank() }.mapNotNull { blok ->
                val p = blok.split("~", limit = 8)
                val pozId = p.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
                val pozNo = p.getOrNull(1)?.toIntOrNull() ?: 1
                val musteri = p.getOrNull(2) ?: "Müşteri"
                val sistem = p.getOrNull(3)?.let { runCatching { SistemTuru.valueOf(it) }.getOrNull() } ?: SistemTuru.ACILIR
                val sutunlar = p.getOrNull(4)?.split(",")?.mapNotNull { it.toIntOrNull() }?.ifEmpty { listOf(1800) } ?: listOf(1800)
                val satirlar = p.getOrNull(5)?.split(",")?.mapNotNull { it.toIntOrNull() }?.ifEmpty { listOf(1500) } ?: listOf(1500)
                val renk = p.getOrNull(6)?.let { runCatching { ProfilRengi.valueOf(it) }.getOrNull() } ?: ProfilRengi.BEYAZ
                val hucreler = hucreleriCozumle(p.getOrNull(7))
                KayitliPoz(
                    pozId = pozId,
                    pozNo = pozNo,
                    musteriAdi = musteri,
                    sistem = sistem,
                    sutunGenislikleri = sutunlar,
                    satirYukseklikleri = satirlar,
                    hucreler = hucreler,
                    profilRengi = renk
                )
            }
        }
    }
)

private fun varsayilanDolgu(sistem: SistemTuru): DolguTuru =
    if (sistem == SistemTuru.SURME) DolguTuru.CIFT_SURME else DolguTuru.SABIT_CAM

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFE9EEF5)
                ) {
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
    var kayitliPozlar by rememberSaveable(stateSaver = KayitliPozListSaver) {
        mutableStateOf(emptyList())
    }
    var yuklenecekPoz by remember { mutableStateOf<KayitliPoz?>(null) }

    when (mevcutAdim) {
        Adim.MUSTERI -> MusteriEkrani(
            musteriAdi = musteriAdi,
            onMusteriAdiDegisti = { musteriAdi = it },
            onDevam = {
                yuklenecekPoz = null
                mevcutAdim = Adim.SISTEM
            }
        )

        Adim.SISTEM -> SistemSecimEkrani(
            musteriAdi = musteriAdi,
            secilenSistem = secilenSistem,
            onSistemSecildi = { yeniSistem ->
                if (yeniSistem != secilenSistem) {
                    secilenSistem = yeniSistem
                    toplamGenislik = yeniSistem.varsayilanGen
                    toplamYukseklik = yeniSistem.varsayilanYuk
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
            onPozKaydet = { yeniPoz ->
                kayitliPozlar = kayitliPozlar + yeniPoz
            },
            onPozSec = { secilen ->
                musteriAdi = secilen.musteriAdi
                secilenSistem = secilen.sistem
                toplamGenislik = secilen.toplamGen
                toplamYukseklik = secilen.toplamYuk
                yuklenecekPoz = secilen
            },
            onPozSil = { silinecekId ->
                val kalanlar = kayitliPozlar.filterNot { it.pozId == silinecekId }
                kayitliPozlar = kalanlar.mapIndexed { idx, p -> p.copy(pozNo = idx + 1) }
            },
            onYeniProje = {
                yuklenecekPoz = null
                mevcutAdim = Adim.MUSTERI
            }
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
            text = "PVC & Alüminyum Doğrama Çizim ve Ölçü",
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
                Text(
                    text = "1. Adım: Müşteri Bilgisi",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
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
        Text(
            text = "Müşteri: $musteriAdi",
            color = Color(0xFF2B6CB0),
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "2. Adım: Doğrama Sistemini Seçin",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onGeri,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Geri")
            }
            Button(
                onClick = onDevam,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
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
    var genText by rememberSaveable(sistem, genislik) { mutableStateOf(genislik.toString()) }
    var yukText by rememberSaveable(sistem, yukseklik) { mutableStateOf(yukseklik.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "$musteriAdi • ${sistem.baslik}",
            color = Color(0xFF2B6CB0),
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "3. Adım: Kasa Dış Ölçüleri (mm)",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Örnek: Pencere 1800x1500 mm, Balkon Kapısı 900x2100 mm, Sürme 2400x2100 mm",
            fontSize = 12.sp,
            color = Color(0xFF475569)
        )
        Spacer(modifier = Modifier.height(16.dp))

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onGeri,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Geri")
                    }
                    Button(
                        onClick = {
                            val g = (genText.toIntOrNull() ?: sistem.varsayilanGen).coerceIn(350, 6500)
                            val y = (yukText.toIntOrNull() ?: sistem.varsayilanYuk).coerceIn(350, 4200)
                            onOlcuOnayla(g, y)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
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
    yuklenecekPoz: KayitliPoz?,
    onYuklenecekPozTuketildi: () -> Unit,
    kayitliPozlar: List<KayitliPoz>,
    onPozKaydet: (KayitliPoz) -> Unit,
    onPozSec: (KayitliPoz) -> Unit,
    onPozSil: (Long) -> Unit,
    onYeniProje: () -> Unit
) {
    val context = LocalContext.current

    val baslangicDurum = remember(sistem, baslangicGenislik, baslangicYukseklik) {
        CizimDurumu(
            sutunGenislikleri = listOf(baslangicGenislik),
            satirYukseklikleri = listOf(baslangicYukseklik),
            hucreler = listOf(
                DogramaHucre(
                    id = 0,
                    satir = 0,
                    sutun = 0,
                    dolgu = varsayilanDolgu(sistem)
                )
            ),
            profilRengi = ProfilRengi.BEYAZ
        )
    }

    var aktifDurum by rememberSaveable(stateSaver = CizimDurumuSaver) {
        mutableStateOf(baslangicDurum)
    }

    if (yuklenecekPoz != null) {
        aktifDurum = CizimDurumu(
            sutunGenislikleri = yuklenecekPoz.sutunGenislikleri,
            satirYukseklikleri = yuklenecekPoz.satirYukseklikleri,
            hucreler = yuklenecekPoz.hucreler,
            profilRengi = yuklenecekPoz.profilRengi
        )
        onYuklenecekPozTuketildi()
    }

    var kayitlarDialogAcik by rememberSaveable { mutableStateOf(false) }
    var geriYigini by remember { mutableStateOf<List<CizimDurumu>>(emptyList()) }
    var ileriYigini by remember { mutableStateOf<List<CizimDurumu>>(emptyList()) }

    var suruklenenArac by remember { mutableStateOf<AracTuru?>(null) }
    var suruklemeKonumu by remember { mutableStateOf(Offset.Zero) }
    var canvasBounds by remember { mutableStateOf(Rect.Zero) }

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
        val eslesen = kayitliPozlar.filter {
            it.musteriAdi.equals(musteriAdi.trim(), ignoreCase = true)
        }
        eslesen.ifEmpty { kayitliPozlar }
    }

    fun gecmisKaydet() {
        geriYigini = geriYigini + aktifDurum
        ileriYigini = emptyList()
    }

    fun geriAl() {
        val onceki = geriYigini.lastOrNull() ?: return
        ileriYigini = ileriYigini + aktifDurum
        geriYigini = geriYigini.dropLast(1)
        aktifDurum = onceki
    }

    fun ileriAl() {
        val sonraki = ileriYigini.lastOrNull() ?: return
        geriYigini = geriYigini + aktifDurum
        ileriYigini = ileriYigini.dropLast(1)
        aktifDurum = sonraki
    }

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
                        dolgu = eski?.dolgu ?: varsayilanDolgu(sistem)
                    )
                )
            }
        }
        aktifDurum = aktifDurum.copy(
            sutunGenislikleri = yeniSutunlar,
            satirYukseklikleri = yeniSatirlar,
            hucreler = liste
        )
    }

    fun mevcutCizimiKaydet(): KayitliPoz {
        val pozNo = musteriPozlari.size + 1
        val yeniPoz = KayitliPoz(
            pozId = System.currentTimeMillis(),
            pozNo = pozNo,
            musteriAdi = musteriAdi.trim().ifEmpty { "Müşteri" },
            sistem = sistem,
            sutunGenislikleri = sutunGenislikleri.toList(),
            satirYukseklikleri = satirYukseklikleri.toList(),
            hucreler = hucreler.toList(),
            profilRengi = profilRengi
        )
        onPozKaydet(yeniPoz)
        Toast.makeText(context, "Poz #$pozNo kaydedildi.", Toast.LENGTH_SHORT).show()
        return yeniPoz
    }

    fun birakmaIsleminiUygula(arac: AracTuru, birakmaNoktasi: Offset) {
        if (!canvasBounds.contains(birakmaNoktasi)) return

        val icX = (birakmaNoktasi.x - canvasBounds.left).coerceIn(0f, canvasBounds.width)
        val icY = (birakmaNoktasi.y - canvasBounds.top).coerceIn(0f, canvasBounds.height)

        val oranX = if (canvasBounds.width > 0f) icX / canvasBounds.width else 0.5f
        val oranY = if (canvasBounds.height > 0f) icY / canvasBounds.height else 0.5f

        val hedefXmm = oranX * toplamGen.coerceAtLeast(1)
        val hedefYmm = oranY * toplamYuk.coerceAtLeast(1)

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
                if (mevcut >= 440) {
                    gecmisKaydet()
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
                if (mevcut >= 440) {
                    gecmisKaydet()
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
                gecmisKaydet()
                val yeniDolgu = when (arac) {
                    AracTuru.SOL_KANAT -> DolguTuru.SOL_KANAT
                    AracTuru.SAG_KANAT -> DolguTuru.SAG_KANAT
                    AracTuru.CIFT_ACILIM -> DolguTuru.CIFT_ACILIM
                    AracTuru.VASISTAS -> DolguTuru.VASISTAS
                    AracTuru.SURME_KANAT -> DolguTuru.SURME_KANAT
                    AracTuru.CIFT_SURME -> DolguTuru.CIFT_SURME
                    AracTuru.DORTLU_SURME -> DolguTuru.DORTLU_SURME
                    AracTuru.LAMBRI -> DolguTuru.LAMBRI
                    AracTuru.SABIT_CAM, AracTuru.TEMIZLE -> DolguTuru.SABIT_CAM
                    else -> DolguTuru.SABIT_CAM
                }
                aktifDurum = aktifDurum.copy(
                    hucreler = hucreler.map {
                        if (it.satir == hedefSatir && it.sutun == hedefSutun) {
                            it.copy(dolgu = yeniDolgu)
                        } else {
                            it
                        }
                    }
                )
            }
        }
    }

    val aracListesi = remember(sistem) {
        if (sistem == SistemTuru.SURME) {
            listOf(
                AracTuru.DIKEY_KAYIT,
                AracTuru.YATAY_KAYIT,
                AracTuru.SURME_KANAT,
                AracTuru.CIFT_SURME,
                AracTuru.DORTLU_SURME,
                AracTuru.SABIT_CAM,
                AracTuru.LAMBRI,
                AracTuru.TEMIZLE
            )
        } else {
            listOf(
                AracTuru.DIKEY_KAYIT,
                AracTuru.YATAY_KAYIT,
                AracTuru.CIFT_ACILIM,
                AracTuru.SOL_KANAT,
                AracTuru.SAG_KANAT,
                AracTuru.VASISTAS,
                AracTuru.SABIT_CAM,
                AracTuru.LAMBRI,
                AracTuru.TEMIZLE
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Üst Başlık + Geri/İleri + Kaydet + Kayıtlar + Yeni
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1A365D))
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = musteriAdi,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${sistem.baslik} • ${profilRengi.ad} • ${toplamGen}x${toplamYuk} mm",
                        color = Color(0xFFBEE3F8),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { geriAl() },
                        enabled = geriYigini.isNotEmpty(),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = "↩",
                            fontSize = 11.sp,
                            color = if (geriYigini.isNotEmpty()) Color.White else Color.Gray
                        )
                    }
                    OutlinedButton(
                        onClick = { ileriAl() },
                        enabled = ileriYigini.isNotEmpty(),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = "↪",
                            fontSize = 11.sp,
                            color = if (ileriYigini.isNotEmpty()) Color.White else Color.Gray
                        )
                    }
                    Button(
                        onClick = { mevcutCizimiKaydet() },
                        contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Kaydet", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { kayitlarDialogAcik = true },
                        contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = "Kayıt (${musteriPozlari.size})",
                            fontSize = 10.sp,
                            color = Color.White
                        )
                    }
                    TextButton(
                        onClick = onYeniProje,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Yeni", color = Color(0xFFFBD38D), fontSize = 10.sp)
                    }
                }
            }

            // Profil Renk Seçici Şeridi
            Surface(
                color = Color(0xFFF8FAFC),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Renk:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF334155)
                    )
                    ProfilRengi.entries.forEach { renk ->
                        val secili = renk == profilRengi
                        Row(
                            modifier = Modifier
                                .clickable {
                                    if (renk != profilRengi) {
                                        gecmisKaydet()
                                        aktifDurum = aktifDurum.copy(profilRengi = renk)
                                    }
                                }
                                .background(
                                    color = if (secili) Color(0xFFDBEAFE) else Color.White,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .border(
                                    width = if (secili) 1.5.dp else 1.dp,
                                    color = if (secili) Color(0xFF2563EB) else Color(0xFFCBD5E1),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(renk.anaRenk, CircleShape)
                                    .border(1.dp, Color(0xFF64748B), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = renk.ad,
                                fontSize = 11.sp,
                                maxLines = 1,
                                fontWeight = if (secili) FontWeight.Bold else FontWeight.Normal,
                                color = Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }

            // Yana Kaydırmasız Tam Sığan Araç Menüsü
            Surface(
                shadowElevation = 4.dp,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Sürükle-bırak (birden fazla kayıt atabilir, ara ölçülere dokunarak düzenleyebilirsin):",
                        fontSize = 10.sp,
                        color = Color(0xFF475569),
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )

                    val satirlar = aracListesi.chunked(5)
                    satirlar.forEach { satirAraclari ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            satirAraclari.forEach { arac ->
                                var chipBounds by remember { mutableStateOf(Rect.Zero) }
                                val vurgulu = arac in listOf(
                                    AracTuru.CIFT_ACILIM,
                                    AracTuru.CIFT_SURME,
                                    AracTuru.DORTLU_SURME
                                )
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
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
                                            color = when {
                                                vurgulu -> Color(0xFFDBEAFE)
                                                arac == AracTuru.TEMIZLE -> Color(0xFFFEF3C7)
                                                else -> Color(0xFFF1F5F9)
                                            },
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .border(
                                            width = if (vurgulu) 1.5.dp else 1.dp,
                                            color = if (vurgulu) Color(0xFF2563EB) else Color(0xFF94A3B8),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 2.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = arac.kisa,
                                        fontWeight = if (vurgulu) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Clip,
                                        textAlign = TextAlign.Center,
                                        color = if (vurgulu) Color(0xFF1E3A8A) else Color(0xFF0F172A)
                                    )
                                }
                            }
                            repeat(5 - satirAraclari.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Çizim ve Ölçülendirme Alanı
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                OlcuEtiketi(
                    metin = "Kasa Genişlik: $toplamGen mm ✎",
                    onClick = {
                        duzenlenenOlcuTipi = "TOPLAM_GEN"
                        duzenlenenDegerText = toplamGen.toString()
                    }
                )

                if (sutunGenislikleri.size > 1) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(0.92f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        sutunGenislikleri.forEachIndexed { index, gen ->
                            OlcuEtiketi(
                                metin = "A${index + 1}: $gen ✎",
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
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OlcuEtiketi(
                            metin = "Yükseklik\n$toplamYuk mm\n✎",
                            kucuk = true,
                            onClick = {
                                duzenlenenOlcuTipi = "TOPLAM_YUK"
                                duzenlenenDegerText = toplamYuk.toString()
                            }
                        )
                        if (satirYukseklikleri.size > 1) {
                            satirYukseklikleri.forEachIndexed { index, yuk ->
                                OlcuEtiketi(
                                    metin = "K${index + 1}: $yuk\n✎",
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
                        ) {
                            val kasaKalinlik = 22.dp.toPx()
                            val kayitKalinlik = 15.dp.toPx()
                            val renk = profilRengi

                            // Kasa dış gölge ve gönyeli profil gövdesi
                            drawRect(
                                color = Color.Black.copy(alpha = 0.12f),
                                topLeft = Offset(5.dp.toPx(), 5.dp.toPx()),
                                size = size
                            )
                            drawRect(
                                color = renk.anaRenk,
                                topLeft = Offset.Zero,
                                size = size
                            )
                            drawRect(
                                color = renk.acikRenk,
                                topLeft = Offset(1.5.dp.toPx(), 1.5.dp.toPx()),
                                size = Size(
                                    (size.width - 3.dp.toPx()).coerceAtLeast(4f),
                                    (size.height - 3.dp.toPx()).coerceAtLeast(4f)
                                ),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                            drawRect(
                                color = renk.cizgiRengi,
                                topLeft = Offset.Zero,
                                size = size,
                                style = Stroke(width = 2.dp.toPx())
                            )

                            val icSol = kasaKalinlik
                            val icUst = kasaKalinlik
                            val icGen = (size.width - kasaKalinlik * 2).coerceAtLeast(10f)
                            val icYuk = (size.height - kasaKalinlik * 2).coerceAtLeast(10f)

                            // 45 derece gönye birleşim çizgileri (dış kasa -> iç kasa)
                            drawLine(
                                color = renk.cizgiRengi.copy(alpha = 0.7f),
                                start = Offset(0f, 0f),
                                end = Offset(icSol, icUst),
                                strokeWidth = 1.2.dp.toPx()
                            )
                            drawLine(
                                color = renk.cizgiRengi.copy(alpha = 0.7f),
                                start = Offset(size.width, 0f),
                                end = Offset(icSol + icGen, icUst),
                                strokeWidth = 1.2.dp.toPx()
                            )
                            drawLine(
                                color = renk.cizgiRengi.copy(alpha = 0.7f),
                                start = Offset(0f, size.height),
                                end = Offset(icSol, icUst + icYuk),
                                strokeWidth = 1.2.dp.toPx()
                            )
                            drawLine(
                                color = renk.cizgiRengi.copy(alpha = 0.7f),
                                start = Offset(size.width, size.height),
                                end = Offset(icSol + icGen, icUst + icYuk),
                                strokeWidth = 1.2.dp.toPx()
                            )

                            drawRect(
                                color = renk.cizgiRengi,
                                topLeft = Offset(icSol, icUst),
                                size = Size(icGen, icYuk),
                                style = Stroke(width = 1.8.dp.toPx())
                            )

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
                                        dolgu = hucre?.dolgu ?: varsayilanDolgu(sistem),
                                        renk = renk
                                    )

                                    if (c < sutunGenislikleri.lastIndex) {
                                        val kayitX = mevcutX + hucreGen
                                        drawRect(
                                            color = renk.anaRenk,
                                            topLeft = Offset(kayitX - kayitKalinlik / 2, icUst),
                                            size = Size(kayitKalinlik, icYuk)
                                        )
                                        drawLine(
                                            color = renk.acikRenk,
                                            start = Offset(kayitX - 2.dp.toPx(), icUst + 1.dp.toPx()),
                                            end = Offset(kayitX - 2.dp.toPx(), icUst + icYuk - 1.dp.toPx()),
                                            strokeWidth = 1.dp.toPx()
                                        )
                                        drawRect(
                                            color = renk.cizgiRengi,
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
                                        color = renk.anaRenk,
                                        topLeft = Offset(icSol, kayitY - kayitKalinlik / 2),
                                        size = Size(icGen, kayitKalinlik)
                                    )
                                    drawLine(
                                        color = renk.acikRenk,
                                        start = Offset(icSol + 1.dp.toPx(), kayitY - 2.dp.toPx()),
                                        end = Offset(icSol + icGen - 1.dp.toPx(), kayitY - 2.dp.toPx()),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                    drawRect(
                                        color = renk.cizgiRengi,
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
            }
        }

        suruklenenArac?.let { arac ->
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (suruklemeKonumu.x - 65f).roundToInt(),
                            y = (suruklemeKonumu.y - 60f).roundToInt()
                        )
                    }
                    .background(Color(0xFF1E40AF), RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = arac.ad,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }

    // Müşteri Kayıtlı Pozları ve Tek Sayfa JPG Galeri Çıktısı Penceresi
    if (kayitlarDialogAcik) {
        val gosterilecekPozlar = if (musteriPozlari.isEmpty()) {
            listOf(
                KayitliPoz(
                    pozId = 0L,
                    pozNo = 1,
                    musteriAdi = musteriAdi.trim().ifEmpty { "Müşteri" },
                    sistem = sistem,
                    sutunGenislikleri = sutunGenislikleri,
                    satirYukseklikleri = satirYukseklikleri,
                    hucreler = hucreler,
                    profilRengi = profilRengi
                )
            )
        } else {
            musteriPozlari
        }

        AlertDialog(
            onDismissRequest = { kayitlarDialogAcik = false },
            title = {
                Text(
                    text = "$musteriAdi - Kayıtlı Pozlar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (musteriPozlari.isEmpty()) {
                        Text(
                            text = "Henüz kayıtlı poz yok. Önce 'Kaydet' butonuna basarak poz ekleyebilir veya mevcut çizimi tek sayfa JPG olarak kaydedebilirsin.",
                            fontSize = 12.sp,
                            color = Color(0xFF475569)
                        )
                    }

                    gosterilecekPozlar.forEach { poz ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Poz #${poz.pozNo} • ${poz.sistem.baslik}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        text = "${poz.profilRengi.ad} • ${poz.toplamGen} x ${poz.toplamYuk} mm • ${poz.hucreler.size} göz",
                                        fontSize = 11.sp,
                                        color = Color(0xFF475569)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (musteriPozlari.isNotEmpty()) {
                                        TextButton(
                                            onClick = {
                                                onPozSec(poz)
                                                kayitlarDialogAcik = false
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("Aç", fontSize = 11.sp)
                                        }
                                        TextButton(
                                            onClick = { onPozSil(poz.pozId) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("Sil", fontSize = 11.sp, color = Color(0xFFDC2626))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val kaydedilenAd = musteriPozlariTekSayfaJpgKaydet(
                            context = context,
                            musteriAdi = musteriAdi.trim().ifEmpty { "Musteri" },
                            pozlar = gosterilecekPozlar
                        )
                        if (kaydedilenAd != null) {
                            Toast.makeText(
                                context,
                                "Galeriye kaydedildi: $kaydedilenAd",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                "JPG kaydedilemedi.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ) {
                    Text("JPG Galeriye Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { kayitlarDialogAcik = false }) {
                    Text("Kapat")
                }
            }
        )
    }

    // Ölçü Düzenleme Penceresi (Ara ölçülerde değişim en son ara ölçüden düşülür/eklenir)
    if (duzenlenenOlcuTipi != null) {
        val sonSutunIdx = sutunGenislikleri.lastIndex
        val sonSatirIdx = satirYukseklikleri.lastIndex

        val baslik = when (duzenlenenOlcuTipi) {
            "TOPLAM_GEN" -> "Toplam Kasa Genişliği (mm)"
            "TOPLAM_YUK" -> "Toplam Kasa Yüksekliği (mm)"
            "SUTUN" -> "A${duzenlenenIndex + 1} Ara Ölçüsü (mm)"
            "SATIR" -> "K${duzenlenenIndex + 1} Ara Ölçüsü (mm)"
            else -> "Ölçü Girin (mm)"
        }

        val aciklama = when (duzenlenenOlcuTipi) {
            "SUTUN" -> if (sutunGenislikleri.size > 1 && duzenlenenIndex != sonSutunIdx) {
                "Toplam genişlik ($toplamGen mm) korunur; fark en son ara ölçüden (A${sonSutunIdx + 1}) düşülür veya eklenir."
            } else if (sutunGenislikleri.size > 1) {
                "En son ara ölçü (A${sonSutunIdx + 1}) güncellenir; diğer ara ölçüler korunur."
            } else {
                "Tek ara ölçü güncellenir."
            }

            "SATIR" -> if (satirYukseklikleri.size > 1 && duzenlenenIndex != sonSatirIdx) {
                "Toplam yükseklik ($toplamYuk mm) korunur; fark en son ara ölçüden (K${sonSatirIdx + 1}) düşülür veya eklenir."
            } else if (satirYukseklikleri.size > 1) {
                "En son ara ölçü (K${sonSatirIdx + 1}) güncellenir; diğer ara ölçüler korunur."
            } else {
                "Tek ara ölçü güncellenir."
            }

            else -> "Yeni kasa ölçüsü girin (mm)."
        }

        AlertDialog(
            onDismissRequest = { duzenlenenOlcuTipi = null },
            title = { Text(baslik, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(aciklama, fontSize = 12.sp, color = Color(0xFF475569))
                    OutlinedTextField(
                        value = duzenlenenDegerText,
                        onValueChange = { duzenlenenDegerText = it.filter { c -> c.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val girilen = duzenlenenDegerText.toIntOrNull() ?: 600
                    gecmisKaydet()

                    when (duzenlenenOlcuTipi) {
                        "TOPLAM_GEN" -> {
                            val yeniToplam = girilen.coerceIn(350, 6500)
                            val mevcutToplam = sutunGenislikleri.sum().coerceAtLeast(1)
                            val oranli = sutunGenislikleri.map {
                                ((it.toFloat() / mevcutToplam) * yeniToplam).roundToInt().coerceAtLeast(180)
                            }.toMutableList()
                            val fark = yeniToplam - oranli.sum()
                            oranli[oranli.lastIndex] = (oranli.last() + fark).coerceAtLeast(180)
                            aktifDurum = aktifDurum.copy(sutunGenislikleri = oranli)
                        }

                        "TOPLAM_YUK" -> {
                            val yeniToplam = girilen.coerceIn(350, 4200)
                            val mevcutToplam = satirYukseklikleri.sum().coerceAtLeast(1)
                            val oranli = satirYukseklikleri.map {
                                ((it.toFloat() / mevcutToplam) * yeniToplam).roundToInt().coerceAtLeast(180)
                            }.toMutableList()
                            val fark = yeniToplam - oranli.sum()
                            oranli[oranli.lastIndex] = (oranli.last() + fark).coerceAtLeast(180)
                            aktifDurum = aktifDurum.copy(satirYukseklikleri = oranli)
                        }

                        "SUTUN" -> {
                            if (sutunGenislikleri.size == 1) {
                                aktifDurum = aktifDurum.copy(sutunGenislikleri = listOf(girilen.coerceIn(350, 6500)))
                            } else {
                                val liste = sutunGenislikleri.toMutableList()
                                val sonIdx = liste.lastIndex
                                val minBolme = 180
                                if (duzenlenenIndex == sonIdx) {
                                    liste[sonIdx] = girilen.coerceIn(minBolme, 6500)
                                } else {
                                    val hedefToplam = liste.sum()
                                    val sabitDigerleri = liste.filterIndexed { i, _ -> i != duzenlenenIndex && i != sonIdx }.sum()
                                    val maxSecili = (hedefToplam - sabitDigerleri - minBolme).coerceAtLeast(minBolme)
                                    val yeniSecili = girilen.coerceIn(minBolme, maxSecili)
                                    liste[duzenlenenIndex] = yeniSecili
                                    liste[sonIdx] = (hedefToplam - sabitDigerleri - yeniSecili).coerceAtLeast(minBolme)
                                }
                                aktifDurum = aktifDurum.copy(sutunGenislikleri = liste)
                            }
                        }

                        "SATIR" -> {
                            if (satirYukseklikleri.size == 1) {
                                aktifDurum = aktifDurum.copy(satirYukseklikleri = listOf(girilen.coerceIn(350, 4200)))
                            } else {
                                val liste = satirYukseklikleri.toMutableList()
                                val sonIdx = liste.lastIndex
                                val minBolme = 180
                                if (duzenlenenIndex == sonIdx) {
                                    liste[sonIdx] = girilen.coerceIn(minBolme, 4200)
                                } else {
                                    val hedefToplam = liste.sum()
                                    val sabitDigerleri = liste.filterIndexed { i, _ -> i != duzenlenenIndex && i != sonIdx }.sum()
                                    val maxSecili = (hedefToplam - sabitDigerleri - minBolme).coerceAtLeast(minBolme)
                                    val yeniSecili = girilen.coerceIn(minBolme, maxSecili)
                                    liste[duzenlenenIndex] = yeniSecili
                                    liste[sonIdx] = (hedefToplam - sabitDigerleri - yeniSecili).coerceAtLeast(minBolme)
                                }
                                aktifDurum = aktifDurum.copy(satirYukseklikleri = liste)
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
        color = Color.White,
        modifier = Modifier
            .border(1.dp, Color(0xFF2563EB), RoundedCornerShape(6.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = metin,
            fontSize = if (kucuk) 10.5.sp else 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E3A8A),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
        )
    }
}

private fun DrawScope.cizKulp(x: Float, y: Float, renk: ProfilRengi) {
    val kulpGovde = if (renk == ProfilRengi.ANTRASIT) Color(0xFFE2E8F0) else Color(0xFF1E293B)
    drawRoundRect(
        color = kulpGovde,
        topLeft = Offset(x - 3.dp.toPx(), y - 12.dp.toPx()),
        size = Size(6.dp.toPx(), 24.dp.toPx()),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
    )
    drawCircle(
        color = kulpGovde,
        radius = 2.5.dp.toPx(),
        center = Offset(x, y + 6.dp.toPx())
    )
}

private fun DrawScope.cizHucre(
    sol: Float,
    ust: Float,
    gen: Float,
    yuk: Float,
    dolgu: DolguTuru,
    renk: ProfilRengi
) {
    val icBosluk = 3.dp.toPx()
    val s = sol + icBosluk
    val u = ust + icBosluk
    val g = (gen - icBosluk * 2).coerceAtLeast(4f)
    val y = (yuk - icBosluk * 2).coerceAtLeast(4f)

    if (dolgu == DolguTuru.LAMBRI) {
        drawRect(
            color = renk.anaRenk,
            topLeft = Offset(s, u),
            size = Size(g, y)
        )
        val lambaAraligi = 14.dp.toPx()
        var lx = s + lambaAraligi
        while (lx < s + g) {
            drawLine(
                color = renk.acikRenk.copy(alpha = 0.75f),
                start = Offset(lx - 1.dp.toPx(), u + 1.dp.toPx()),
                end = Offset(lx - 1.dp.toPx(), u + y - 1.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = renk.koyuRenk.copy(alpha = 0.65f),
                start = Offset(lx, u),
                end = Offset(lx, u + y),
                strokeWidth = 1.5.dp.toPx()
            )
            lx += lambaAraligi
        }
    } else {
        drawRect(
            color = Color(0xFFBFDBFE),
            topLeft = Offset(s, u),
            size = Size(g, y)
        )
        drawRect(
            color = Color(0xFFE0F2FE).copy(alpha = 0.65f),
            topLeft = Offset(s, u),
            size = Size(g, y * 0.45f)
        )
    }

    drawRect(
        color = renk.cizgiRengi,
        topLeft = Offset(s, u),
        size = Size(g, y),
        style = Stroke(width = 1.5.dp.toPx())
    )

    val kanatMi = dolgu in listOf(
        DolguTuru.SOL_KANAT,
        DolguTuru.SAG_KANAT,
        DolguTuru.CIFT_ACILIM,
        DolguTuru.VASISTAS,
        DolguTuru.SURME_KANAT,
        DolguTuru.CIFT_SURME,
        DolguTuru.DORTLU_SURME
    )
    if (kanatMi) {
        val kPay = 8.dp.toPx()
        if (g > kPay * 2 && y > kPay * 2) {
            drawRect(
                color = renk.anaRenk,
                topLeft = Offset(s, u),
                size = Size(g, y),
                style = Stroke(width = kPay)
            )
            // Kanat gönye hatları
            drawLine(
                color = renk.cizgiRengi.copy(alpha = 0.65f),
                start = Offset(s, u),
                end = Offset(s + kPay, u + kPay),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = renk.cizgiRengi.copy(alpha = 0.65f),
                start = Offset(s + g, u),
                end = Offset(s + g - kPay, u + kPay),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = renk.cizgiRengi.copy(alpha = 0.65f),
                start = Offset(s, u + y),
                end = Offset(s + kPay, u + y - kPay),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = renk.cizgiRengi.copy(alpha = 0.65f),
                start = Offset(s + g, u + y),
                end = Offset(s + g - kPay, u + y - kPay),
                strokeWidth = 1.dp.toPx()
            )
            drawRect(
                color = renk.cizgiRengi,
                topLeft = Offset(s, u),
                size = Size(g, y),
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawRect(
                color = renk.cizgiRengi,
                topLeft = Offset(s + kPay, u + kPay),
                size = Size(g - kPay * 2, y - kPay * 2),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
    }

    val kesikli = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
    val cizgiRengi = Color(0xFF0F172A)
    val kalinlik = 1.8.dp.toPx()

    when (dolgu) {
        DolguTuru.SOL_KANAT -> {
            drawLine(cizgiRengi, Offset(s, u), Offset(s + g, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s, u + y), Offset(s + g, u + y / 2f), kalinlik, pathEffect = kesikli)
            cizKulp(s + g - 4.dp.toPx(), u + y / 2f, renk)
        }

        DolguTuru.SAG_KANAT -> {
            drawLine(cizgiRengi, Offset(s + g, u), Offset(s, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s + g, u + y), Offset(s, u + y / 2f), kalinlik, pathEffect = kesikli)
            cizKulp(s + 4.dp.toPx(), u + y / 2f, renk)
        }

        DolguTuru.CIFT_ACILIM -> {
            drawLine(cizgiRengi, Offset(s, u), Offset(s + g, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s, u + y), Offset(s + g, u + y / 2f), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s, u + y), Offset(s + g / 2f, u), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s + g, u + y), Offset(s + g / 2f, u), kalinlik, pathEffect = kesikli)
            cizKulp(s + g - 4.dp.toPx(), u + y / 2f, renk)
        }

        DolguTuru.VASISTAS -> {
            drawLine(cizgiRengi, Offset(s, u + y), Offset(s + g / 2f, u), kalinlik, pathEffect = kesikli)
            drawLine(cizgiRengi, Offset(s + g, u + y), Offset(s + g / 2f, u), kalinlik, pathEffect = kesikli)
        }

        DolguTuru.SURME_KANAT -> {
            // Üst ve alt sürme ray hatları
            drawLine(renk.cizgiRengi, Offset(s, u + 3.dp.toPx()), Offset(s + g, u + 3.dp.toPx()), 1.4.dp.toPx())
            drawLine(renk.cizgiRengi, Offset(s, u + y - 3.dp.toPx()), Offset(s + g, u + y - 3.dp.toPx()), 1.4.dp.toPx())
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
            cizKulp(s + g * 0.52f, ortaY, renk)
        }

        DolguTuru.CIFT_SURME -> {
            // Üst/alt ray + ortada kanat kenet dikmesi
            drawLine(renk.cizgiRengi, Offset(s, u + 3.dp.toPx()), Offset(s + g, u + 3.dp.toPx()), 1.4.dp.toPx())
            drawLine(renk.cizgiRengi, Offset(s, u + y - 3.dp.toPx()), Offset(s + g, u + y - 3.dp.toPx()), 1.4.dp.toPx())
            val ortaX = s + g / 2f
            drawRect(
                color = renk.anaRenk,
                topLeft = Offset(ortaX - 5.dp.toPx(), u),
                size = Size(10.dp.toPx(), y)
            )
            drawRect(
                color = renk.cizgiRengi,
                topLeft = Offset(ortaX - 5.dp.toPx(), u),
                size = Size(10.dp.toPx(), y),
                style = Stroke(width = 1.6.dp.toPx())
            )
            val ortaY = u + y / 2f
            drawLine(cizgiRengi, Offset(s + g * 0.14f, ortaY), Offset(s + g * 0.38f, ortaY), 2.dp.toPx())
            drawLine(cizgiRengi, Offset(s + g * 0.62f, ortaY), Offset(s + g * 0.86f, ortaY), 2.dp.toPx())
            cizKulp(ortaX, ortaY, renk)
        }

        DolguTuru.DORTLU_SURME -> {
            drawLine(renk.cizgiRengi, Offset(s, u + 3.dp.toPx()), Offset(s + g, u + 3.dp.toPx()), 1.4.dp.toPx())
            drawLine(renk.cizgiRengi, Offset(s, u + y - 3.dp.toPx()), Offset(s + g, u + y - 3.dp.toPx()), 1.4.dp.toPx())
            val ceyrekG = g / 4f
            for (k in 1..3) {
                val kx = s + ceyrekG * k
                drawRect(
                    color = renk.anaRenk,
                    topLeft = Offset(kx - 4.dp.toPx(), u),
                    size = Size(8.dp.toPx(), y)
                )
                drawRect(
                    color = renk.cizgiRengi,
                    topLeft = Offset(kx - 4.dp.toPx(), u),
                    size = Size(8.dp.toPx(), y),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            val ortaY = u + y / 2f
            drawLine(cizgiRengi, Offset(s + g * 0.06f, ortaY), Offset(s + g * 0.19f, ortaY), 1.8.dp.toPx())
            drawLine(cizgiRengi, Offset(s + g * 0.81f, ortaY), Offset(s + g * 0.94f, ortaY), 1.8.dp.toPx())
            cizKulp(s + g / 2f, ortaY, renk)
        }

        DolguTuru.SABIT_CAM -> {
            drawLine(
                Color.White.copy(alpha = 0.88f),
                Offset(s + g * 0.28f, u + y * 0.36f),
                Offset(s + g * 0.52f, u + y * 0.14f),
                2.2.dp.toPx()
            )
            drawLine(
                Color.White.copy(alpha = 0.88f),
                Offset(s + g * 0.36f, u + y * 0.46f),
                Offset(s + g * 0.62f, u + y * 0.20f),
                2.2.dp.toPx()
            )
        }

        DolguTuru.LAMBRI -> Unit
    }
}

private fun musteriPozlariTekSayfaJpgKaydet(
    context: Context,
    musteriAdi: String,
    pozlar: List<KayitliPoz>
): String? {
    val sayfaGenislik = 1080
    val pozKartYukseklik = 440
    val baslikYukseklik = 130
    val kenarBosluk = 32
    val kartAraligi = 24
    val toplamYukseklik = baslikYukseklik + kenarBosluk +
        pozlar.size * (pozKartYukseklik + kartAraligi) + kenarBosluk

    val bitmap = Bitmap.createBitmap(sayfaGenislik, toplamYukseklik, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(AndroidColor.parseColor("#EEF2F6"))

    val baslikPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#0F172A")
        textSize = 36f
        isFakeBoldText = true
    }
    val altBaslikPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#334155")
        textSize = 22f
    }
    val kartPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.FILL
    }
    val kartKenarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#CBD5E1")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    canvas.drawText("MÜŞTERİ: $musteriAdi", kenarBosluk.toFloat(), 58f, baslikPaint)
    canvas.drawText(
        "Toplam Poz Sayısı: ${pozlar.size} • ProWindoor Tek Sayfa Çıktı",
        kenarBosluk.toFloat(),
        96f,
        altBaslikPaint
    )

    var mevcutY = baslikYukseklik + kenarBosluk
    pozlar.forEachIndexed { index, poz ->
        val sol = kenarBosluk.toFloat()
        val ust = mevcutY.toFloat()
        val sag = (sayfaGenislik - kenarBosluk).toFloat()
        val alt = (mevcutY + pozKartYukseklik).toFloat()

        canvas.drawRect(sol, ust, sag, alt, kartPaint)
        canvas.drawRect(sol, ust, sag, alt, kartKenarPaint)

        canvas.drawText(
            "Poz #${index + 1} (${poz.sistem.baslik} • ${poz.profilRengi.ad})",
            sol + 24f,
            ust + 42f,
            baslikPaint.apply { textSize = 26f }
        )
        baslikPaint.textSize = 36f

        canvas.drawText(
            "Ölçü: ${poz.toplamGen} x ${poz.toplamYuk} mm",
            sol + 24f,
            ust + 78f,
            altBaslikPaint
        )
        canvas.drawText(
            "Ara Enler: ${poz.sutunGenislikleri.joinToString(" + ")} mm",
            sol + 24f,
            ust + 114f,
            altBaslikPaint
        )
        canvas.drawText(
            "Ara Boylar: ${poz.satirYukseklikleri.joinToString(" + ")} mm",
            sol + 24f,
            ust + 150f,
            altBaslikPaint
        )

        val detaylar = poz.hucreler.joinToString("\n") { h ->
            val e = poz.sutunGenislikleri.getOrElse(h.sutun) { poz.toplamGen }
            val b = poz.satirYukseklikleri.getOrElse(h.satir) { poz.toplamYuk }
            "• S${h.satir + 1}/K${h.sutun + 1}: ${e}x${b} ${h.dolgu.etiket}"
        }
        var detayY = ust + 190f
        detaylar.lines().take(7).forEach { satirMetin ->
            canvas.drawText(satirMetin, sol + 24f, detayY, altBaslikPaint.apply { textSize = 18f })
            detayY += 28f
        }
        altBaslikPaint.textSize = 22f

        val cizimMaxGen = 420f
        val cizimMaxYuk = 360f
        val oran = min(
            cizimMaxGen / max(poz.toplamGen, 1).toFloat(),
            cizimMaxYuk / max(poz.toplamYuk, 1).toFloat()
        )
        val wPx = max(poz.toplamGen * oran, 90f)
        val hPx = max(poz.toplamYuk * oran, 90f)
        val cSol = sag - 32f - wPx
        val cUst = ust + (pozKartYukseklik - hPx) / 2f
        pozBitmapCiz(canvas, cSol, cUst, wPx, hPx, poz)

        mevcutY += pozKartYukseklik + kartAraligi
    }

    val guvenliAd = musteriAdi
        .trim()
        .replace(Regex("[^a-zA-Z0-9ğüşıöçĞÜŞİÖÇ_-]+"), "_")
        .ifEmpty { "Musteri" }
    val dosyaAdi = "ProWindoor_${guvenliAd}_${System.currentTimeMillis()}.jpg"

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
        out.use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, stream)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        bitmap.recycle()
        dosyaAdi
    } catch (_: Exception) {
        resolver.delete(uri, null, null)
        bitmap.recycle()
        null
    }
}

private fun pozBitmapCiz(
    canvas: AndroidCanvas,
    sol: Float,
    ust: Float,
    gen: Float,
    yuk: Float,
    poz: KayitliPoz
) {
    val renk = poz.profilRengi
    val kasaKalinlik = 14f
    val kayitKalinlik = 10f

    val profilDolgu = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = renk.anaRenk.toArgb()
        style = Paint.Style.FILL
    }
    val profilAcikPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = renk.acikRenk.toArgb()
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
    }
    val cizgiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = renk.cizgiRengi.toArgb()
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    canvas.drawRect(sol, ust, sol + gen, ust + yuk, profilDolgu)
    canvas.drawRect(sol, ust, sol + gen, ust + yuk, cizgiPaint)

    val icSol = sol + kasaKalinlik
    val icUst = ust + kasaKalinlik
    val icGen = max(gen - kasaKalinlik * 2, 10f)
    val icYuk = max(yuk - kasaKalinlik * 2, 10f)

    // Gönye çizgileri
    canvas.drawLine(sol, ust, icSol, icUst, profilAcikPaint)
    canvas.drawLine(sol + gen, ust, icSol + icGen, icUst, profilAcikPaint)
    canvas.drawLine(sol, ust + yuk, icSol, icUst + icYuk, profilAcikPaint)
    canvas.drawLine(sol + gen, ust + yuk, icSol + icGen, icUst + icYuk, profilAcikPaint)
    canvas.drawRect(icSol, icUst, icSol + icGen, icUst + icYuk, cizgiPaint)

    val camPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color(0xFFBFDBFE).toArgb()
        style = Paint.Style.FILL
    }
    val lambriPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = renk.anaRenk.toArgb()
        style = Paint.Style.FILL
    }
    val kanatCizgiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#0F172A")
        style = Paint.Style.STROKE
        strokeWidth = 2f
        pathEffect = DashPathEffect(floatArrayOf(10f, 7f), 0f)
    }

    val toplamG = max(poz.toplamGen, 1).toFloat()
    val toplamY = max(poz.toplamYuk, 1).toFloat()

    var curY = icUst
    for (r in poz.satirYukseklikleri.indices) {
        val hPx = icYuk * (poz.satirYukseklikleri[r].toFloat() / toplamY)
        var curX = icSol
        for (c in poz.sutunGenislikleri.indices) {
            val wPx = icGen * (poz.sutunGenislikleri[c].toFloat() / toplamG)
            val hucre = poz.hucreler.find { it.satir == r && it.sutun == c }
            val dolgu = hucre?.dolgu ?: varsayilanDolgu(poz.sistem)

            val s = curX + 3f
            val u = curY + 3f
            val g = max(wPx - 6f, 4f)
            val y = max(hPx - 6f, 4f)

            canvas.drawRect(s, u, s + g, u + y, if (dolgu == DolguTuru.LAMBRI) lambriPaint else camPaint)
            canvas.drawRect(s, u, s + g, u + y, cizgiPaint)

            if (dolgu in listOf(
                    DolguTuru.SOL_KANAT,
                    DolguTuru.SAG_KANAT,
                    DolguTuru.CIFT_ACILIM,
                    DolguTuru.VASISTAS,
                    DolguTuru.SURME_KANAT,
                    DolguTuru.CIFT_SURME,
                    DolguTuru.DORTLU_SURME
                )
            ) {
                canvas.drawRect(s + 6f, u + 6f, s + g - 6f, u + y - 6f, cizgiPaint)
            }

            when (dolgu) {
                DolguTuru.SOL_KANAT -> {
                    canvas.drawLine(s + 6f, u + 6f, s + g - 6f, u + y / 2f, kanatCizgiPaint)
                    canvas.drawLine(s + 6f, u + y - 6f, s + g - 6f, u + y / 2f, kanatCizgiPaint)
                }
                DolguTuru.SAG_KANAT -> {
                    canvas.drawLine(s + g - 6f, u + 6f, s + 6f, u + y / 2f, kanatCizgiPaint)
                    canvas.drawLine(s + g - 6f, u + y - 6f, s + 6f, u + y / 2f, kanatCizgiPaint)
                }
                DolguTuru.CIFT_ACILIM -> {
                    canvas.drawLine(s + 6f, u + 6f, s + g - 6f, u + y / 2f, kanatCizgiPaint)
                    canvas.drawLine(s + 6f, u + y - 6f, s + g - 6f, u + y / 2f, kanatCizgiPaint)
                    canvas.drawLine(s + 6f, u + y - 6f, s + g / 2f, u + 6f, kanatCizgiPaint)
                    canvas.drawLine(s + g - 6f, u + y - 6f, s + g / 2f, u + 6f, kanatCizgiPaint)
                }
                DolguTuru.VASISTAS -> {
                    canvas.drawLine(s + 6f, u + y - 6f, s + g / 2f, u + 6f, kanatCizgiPaint)
                    canvas.drawLine(s + g - 6f, u + y - 6f, s + g / 2f, u + 6f, kanatCizgiPaint)
                }
                DolguTuru.SURME_KANAT -> {
                    val okPath = AndroidPath().apply {
                        moveTo(s + g * 0.25f, u + y / 2f)
                        lineTo(s + g * 0.75f, u + y / 2f)
                    }
                    canvas.drawPath(okPath, cizgiPaint)
                }
                DolguTuru.CIFT_SURME -> {
                    canvas.drawRect(s + g / 2f - 4f, u, s + g / 2f + 4f, u + y, profilDolgu)
                    canvas.drawRect(s + g / 2f - 4f, u, s + g / 2f + 4f, u + y, cizgiPaint)
                    canvas.drawLine(s + g * 0.15f, u + y / 2f, s + g * 0.38f, u + y / 2f, cizgiPaint)
                    canvas.drawLine(s + g * 0.62f, u + y / 2f, s + g * 0.85f, u + y / 2f, cizgiPaint)
                }
                DolguTuru.DORTLU_SURME -> {
                    for (k in 1..3) {
                        val kx = s + (g / 4f) * k
                        canvas.drawRect(kx - 3f, u, kx + 3f, u + y, profilDolgu)
                        canvas.drawRect(kx - 3f, u, kx + 3f, u + y, cizgiPaint)
                    }
                }
                else -> Unit
            }

            if (c < poz.sutunGenislikleri.lastIndex) {
                val kx = curX + wPx
                canvas.drawRect(kx - kayitKalinlik / 2f, icUst, kx + kayitKalinlik / 2f, icUst + icYuk, profilDolgu)
                canvas.drawRect(kx - kayitKalinlik / 2f, icUst, kx + kayitKalinlik / 2f, icUst + icYuk, cizgiPaint)
            }
            curX += wPx
        }

        if (r < poz.satirYukseklikleri.lastIndex) {
            val ky = curY + hPx
            canvas.drawRect(icSol, ky - kayitKalinlik / 2f, icSol + icGen, ky + kayitKalinlik / 2f, profilDolgu)
            canvas.drawRect(icSol, ky - kayitKalinlik / 2f, icSol + icGen, ky + kayitKalinlik / 2f, cizgiPaint)
        }
        curY += hPx
    }
}
