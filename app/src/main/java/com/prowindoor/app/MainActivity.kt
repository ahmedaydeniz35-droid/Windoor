package com.prowindoor.app

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint as AndroidPaint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream
import java.net.URLDecoder
import java.net.URLEncoder
import kotlin.math.roundToInt

// ===================================================================================
// ÇEKİRDEK
// ===================================================================================

object Olcu {
    const val KASA = 70
    const val KAYIT = 80
    const val KANAT = 62
    const val CAM_BINDIRME = 14
    const val SABIT_CAM_PAY = 22
    const val SURME_BINDIRME = 40
    const val KAPI_KAYIT_YUK = 900
    const val MIN_GOZ = 200
    const val MIN_GEN = 350
    const val MAX_GEN = 6500
    const val MIN_YUK = 350
    const val MAX_YUK = 4200
}

enum class Sistem(val ad: String, val aciklama: String, val genVarsayilan: Int, val yukVarsayilan: Int) {
    ACILIR("Açılır Sistem", "70'lik / 80'lik seri pencere ve kapı", 1400, 1200),
    SURME("Sürme Sistem", "2'li, 3'lü, 4'lü sürme pencere ve kapı", 2400, 2100)
}

enum class Renk(val ad: String) {
    BEYAZ("Beyaz"),
    ANTRASIT("Antrasit"),
    ALTIN_MESE("Altın Meşe"),
    VIZON("Vizon")
}

enum class Dolgu(val ad: String) {
    SABIT("Sabit Cam"),
    SOL_ACILIR("Sol Açılır"),
    SAG_ACILIR("Sağ Açılır"),
    VASISTAS("Vasistas"),
    SOL_CIFT("Sol Çift Açılım"),
    SAG_CIFT("Sağ Çift Açılım"),
    KAPI_SOL("Sol Kapı"),
    KAPI_SAG("Sağ Kapı"),
    SURME2("2'li Sürme"),
    SURME3("3'lü Sürme"),
    SURME4("4'lü Sürme"),
    PANEL("Panel")
}

fun Dolgu.surmeAdedi(): Int = when (this) {
    Dolgu.SURME2 -> 2
    Dolgu.SURME3 -> 3
    Dolgu.SURME4 -> 4
    else -> 0
}

fun Dolgu.kapiMi(): Boolean = this == Dolgu.KAPI_SOL || this == Dolgu.KAPI_SAG

fun Dolgu.menteseSolda(solMentese: Boolean): Boolean? = when (this) {
    Dolgu.SOL_ACILIR, Dolgu.SOL_CIFT, Dolgu.KAPI_SOL -> solMentese
    Dolgu.SAG_ACILIR, Dolgu.SAG_CIFT, Dolgu.KAPI_SAG -> !solMentese
    else -> null
}

fun Dolgu.vasistasli(): Boolean =
    this == Dolgu.VASISTAS || this == Dolgu.SOL_CIFT || this == Dolgu.SAG_CIFT

fun varsayilanDolgu(sistem: Sistem): Dolgu =
    if (sistem == Sistem.SURME) Dolgu.SURME2 else Dolgu.SABIT

fun kapiKayitOraniYerden(yukMm: Int, yerdenMm: Int = Olcu.KAPI_KAYIT_YUK): Float {
    val h = yukMm.coerceAtLeast(1)
    val alt = yerdenMm.coerceIn(150, (h - 150).coerceAtLeast(150))
    return ((h - alt).toFloat() / h.toFloat()).coerceIn(0.08f, 0.92f)
}

// ------------------------------ Bölme ağacı ------------------------------------

sealed class Node
data class Leaf(
    val id: Int,
    val dolgu: Dolgu,
    val kapiKayitli: Boolean = false,
    val kapiKayitOrani: Float = 0.55f,
    val kapiUstDolgu: Dolgu = Dolgu.SABIT,
    val kapiAltDolgu: Dolgu = Dolgu.PANEL
) : Node()

data class Split(val dikey: Boolean, val ilk: Int, val a: Node, val b: Node) : Node()

data class MmRect(val x: Int, val y: Int, val w: Int, val h: Int) {
    val sag: Int get() = x + w
    val alt: Int get() = y + h
}

data class YaprakKutu(val id: Int, val dolgu: Dolgu, val r: MmRect, val leaf: Leaf)
data class KayitKutu(val dikey: Boolean, val r: MmRect)

fun cocuklar(s: Split, r: MmRect): Pair<MmRect, MmRect> {
    val m = Olcu.KAYIT / 2
    return if (s.dikey) {
        MmRect(r.x, r.y, s.ilk - m, r.h) to MmRect(r.x + s.ilk + m, r.y, r.w - s.ilk - m, r.h)
    } else {
        MmRect(r.x, r.y, r.w, s.ilk - m) to MmRect(r.x, r.y + s.ilk + m, r.w, r.h - s.ilk - m)
    }
}

fun enAz(n: Node, dikey: Boolean): Int = when (n) {
    is Leaf -> Olcu.MIN_GOZ
    is Split ->
        if (n.dikey == dikey) enAz(n.a, dikey) + Olcu.KAYIT + enAz(n.b, dikey)
        else maxOf(enAz(n.a, dikey), enAz(n.b, dikey))
}

fun yapraklar(n: Node, r: MmRect, out: MutableList<YaprakKutu> = mutableListOf()): MutableList<YaprakKutu> {
    when (n) {
        is Leaf -> out.add(YaprakKutu(n.id, n.dolgu, r, n))
        is Split -> {
            val (ra, rb) = cocuklar(n, r)
            yapraklar(n.a, ra, out)
            yapraklar(n.b, rb, out)
        }
    }
    return out
}

fun kayitlar(n: Node, r: MmRect, out: MutableList<KayitKutu> = mutableListOf()): MutableList<KayitKutu> {
    if (n is Split) {
        val m = Olcu.KAYIT / 2
        val band = if (n.dikey) MmRect(r.x + n.ilk - m, r.y, Olcu.KAYIT, r.h)
        else MmRect(r.x, r.y + n.ilk - m, r.w, Olcu.KAYIT)
        out.add(KayitKutu(n.dikey, band))
        val (ra, rb) = cocuklar(n, r)
        kayitlar(n.a, ra, out)
        kayitlar(n.b, rb, out)
    }
    return out
}

fun yaprakBul(n: Node, r: MmRect, x: Float, y: Float): Int = when (n) {
    is Leaf -> n.id
    is Split -> {
        val (ra, rb) = cocuklar(n, r)
        val sinir = (if (n.dikey) r.x else r.y) + n.ilk
        val ilkTaraf = if (n.dikey) x < sinir else y < sinir
        if (ilkTaraf) yaprakBul(n.a, ra, x, y) else yaprakBul(n.b, rb, x, y)
    }
}

fun icerir(n: Node, id: Int): Boolean = when (n) {
    is Leaf -> n.id == id
    is Split -> icerir(n.a, id) || icerir(n.b, id)
}

fun enBuyukId(n: Node): Int = when (n) {
    is Leaf -> n.id
    is Split -> maxOf(enBuyukId(n.a), enBuyukId(n.b))
}

fun bol(n: Node, r: MmRect, id: Int, dikey: Boolean, yeniId: Int, bos: Dolgu): Node? = when (n) {
    is Leaf -> {
        if (n.id != id) null
        else if (!dikey && n.dolgu.kapiMi()) {
            n.copy(
                kapiKayitli = true,
                kapiKayitOrani = if (n.kapiKayitli) n.kapiKayitOrani else kapiKayitOraniYerden(r.h + 2 * Olcu.KASA),
                kapiUstDolgu = if (n.kapiKayitli) n.kapiUstDolgu else Dolgu.SABIT,
                kapiAltDolgu = if (n.kapiKayitli) n.kapiAltDolgu else Dolgu.PANEL
            )
        } else {
            val boyut = if (dikey) r.w else r.h
            if (boyut < 2 * Olcu.MIN_GOZ + Olcu.KAYIT) null
            else Split(dikey, (boyut - Olcu.KAYIT) / 2 + Olcu.KAYIT / 2, n, Leaf(yeniId, bos))
        }
    }
    is Split -> {
        val (ra, rb) = cocuklar(n, r)
        val a = bol(n.a, ra, id, dikey, yeniId, bos)
        if (a != null) n.copy(a = a)
        else bol(n.b, rb, id, dikey, yeniId, bos)?.let { n.copy(b = it) }
    }
}

private fun sadeceDikeyZincir(node: Node): List<Leaf>? = when (node) {
    is Leaf -> listOf(node)
    is Split -> if (node.dikey) {
        val l = sadeceDikeyZincir(node.a)
        val r = sadeceDikeyZincir(node.b)
        if (l != null && r != null) l + r else null
    } else null
}

private fun dikeyEsitZincirKur(yapraklar: List<Leaf>, toplamGen: Int): Node? {
    val nCount = yapraklar.size
    if (nCount == 0) return null
    if (nCount == 1) return yapraklar.first()
    val gozGen = (toplamGen - (nCount - 1) * Olcu.KAYIT) / nCount
    if (gozGen < Olcu.MIN_GOZ) return null
    fun kur(idx: Int): Node =
        if (idx == yapraklar.lastIndex) yapraklar[idx]
        else Split(true, gozGen + Olcu.KAYIT / 2, yapraklar[idx], kur(idx + 1))
    return kur(0)
}

fun dikeyEsitBol(kok: Node, ic: MmRect, hedefId: Int, yeniId: Int, bos: Dolgu): Node? {
    val kokZincir = sadeceDikeyZincir(kok)
    if (kokZincir != null && icerir(kok, hedefId)) {
        return dikeyEsitZincirKur(kokZincir + Leaf(yeniId, bos), ic.w)
    }
    fun seritteBol(node: Node, r: MmRect): Node? = when (node) {
        is Leaf -> null
        is Split -> {
            val (ra, rb) = cocuklar(node, r)
            val inA = icerir(node.a, hedefId)
            val inB = icerir(node.b, hedefId)
            if (!inA && !inB) null
            else if (node.dikey) {
                val zincir = sadeceDikeyZincir(node)
                if (zincir != null) dikeyEsitZincirKur(zincir + Leaf(yeniId, bos), r.w)
                else if (inA) seritteBol(node.a, ra)?.let { node.copy(a = it) }
                else seritteBol(node.b, rb)?.let { node.copy(b = it) }
            } else {
                if (inA) seritteBol(node.a, ra)?.let { node.copy(a = it) }
                    ?: bol(node.a, ra, hedefId, true, yeniId, bos)?.let { node.copy(a = it) }
                else seritteBol(node.b, rb)?.let { node.copy(b = it) }
                    ?: bol(node.b, rb, hedefId, true, yeniId, bos)?.let { node.copy(b = it) }
            }
        }
    }
    return seritteBol(kok, ic) ?: bol(kok, ic, hedefId, true, yeniId, bos)
}

fun kayitSil(n: Node, id: Int): Node? = when (n) {
    is Leaf -> if (n.id == id && n.kapiKayitli) n.copy(kapiKayitli = false) else null
    is Split -> {
        val a = n.a
        val b = n.b
        if (a is Leaf && a.id == id) a
        else if (b is Leaf && b.id == id) b
        else kayitSil(a, id)?.let { n.copy(a = it) }
            ?: kayitSil(b, id)?.let { n.copy(b = it) }
    }
}

fun dolguAta(n: Node, id: Int, d: Dolgu, ustteMi: Boolean? = null): Node = when (n) {
    is Leaf -> {
        if (n.id == id) {
            if (n.dolgu.kapiMi() && n.kapiKayitli && ustteMi != null && (d == Dolgu.SABIT || d == Dolgu.PANEL)) {
                if (ustteMi) n.copy(kapiUstDolgu = d) else n.copy(kapiAltDolgu = d)
            } else {
                n.copy(dolgu = d, kapiKayitli = if (d.kapiMi()) n.kapiKayitli else false)
            }
        } else n
    }
    is Split -> n.copy(a = dolguAta(n.a, id, d, ustteMi), b = dolguAta(n.b, id, d, ustteMi))
}

fun kapiKayitGuncelle(
    n: Node,
    id: Int,
    kapiKayitli: Boolean? = null,
    kapiKayitOrani: Float? = null,
    kapiUstDolgu: Dolgu? = null,
    kapiAltDolgu: Dolgu? = null
): Node = when (n) {
    is Leaf -> {
        if (n.id == id) {
            n.copy(
                kapiKayitli = kapiKayitli ?: n.kapiKayitli,
                kapiKayitOrani = (kapiKayitOrani ?: n.kapiKayitOrani).coerceIn(0.08f, 0.92f),
                kapiUstDolgu = kapiUstDolgu ?: n.kapiUstDolgu,
                kapiAltDolgu = kapiAltDolgu ?: n.kapiAltDolgu
            )
        } else n
    }
    is Split -> n.copy(
        a = kapiKayitGuncelle(n.a, id, kapiKayitli, kapiKayitOrani, kapiUstDolgu, kapiAltDolgu),
        b = kapiKayitGuncelle(n.b, id, kapiKayitli, kapiKayitOrani, kapiUstDolgu, kapiAltDolgu)
    )
}

fun olcekle(n: Node, eskiW: Int, eskiH: Int, yeniW: Int, yeniH: Int): Node = when (n) {
    is Leaf -> n
    is Split -> {
        val m = Olcu.KAYIT / 2
        val eskiBoy = if (n.dikey) eskiW else eskiH
        val yeniBoy = if (n.dikey) yeniW else yeniH
        val ham = (n.ilk.toLong() * yeniBoy / maxOf(eskiBoy, 1)).toInt()
        val lo = enAz(n.a, n.dikey) + m
        val hi = yeniBoy - m - enAz(n.b, n.dikey)
        val ilk = if (hi >= lo) ham.coerceIn(lo, hi) else maxOf(lo, ham)
        val yeni = n.copy(ilk = ilk)
        val (eA, eB) = cocuklar(n, MmRect(0, 0, eskiW, eskiH))
        val (yA, yB) = cocuklar(yeni, MmRect(0, 0, yeniW, yeniH))
        yeni.copy(a = olcekle(n.a, eA.w, eA.h, yA.w, yA.h), b = olcekle(n.b, eB.w, eB.h, yB.w, yB.h))
    }
}

fun gozOlcuAyarla(n: Node, r: MmRect, id: Int, dikey: Boolean, hedef: Int): Node? {
    if (n !is Split) return null
    val (ra, rb) = cocuklar(n, r)
    val inA = icerir(n.a, id)
    val derin = if (inA) gozOlcuAyarla(n.a, ra, id, dikey, hedef) else gozOlcuAyarla(n.b, rb, id, dikey, hedef)
    if (derin != null) return if (inA) n.copy(a = derin) else n.copy(b = derin)
    if (n.dikey != dikey) return null
    val toplam = if (dikey) r.w else r.h
    val m = Olcu.KAYIT / 2
    val lo = enAz(n.a, dikey) + m
    val hi = toplam - m - enAz(n.b, dikey)
    if (hi < lo) return null
    val yeniIlk = (if (inA) hedef + m else toplam - m - hedef).coerceIn(lo, hi)
    val yeni = n.copy(ilk = yeniIlk)
    val (nra, nrb) = cocuklar(yeni, r)
    return yeni.copy(a = olcekle(n.a, ra.w, ra.h, nra.w, nra.h), b = olcekle(n.b, rb.w, rb.h, nrb.w, nrb.h))
}

// ------------------------------ Kalem & Ayar -----------------------------------

data class Kalem(
    val id: Long,
    val ad: String,
    val sistem: Sistem,
    val gen: Int,
    val yuk: Int,
    val renk: Renk,
    val adet: Int,
    val kok: Node,
    val musteriId: Long = 0L
) {
    fun icAlan(): MmRect = MmRect(Olcu.KASA, Olcu.KASA, gen - 2 * Olcu.KASA, yuk - 2 * Olcu.KASA)
}

fun yeniKalem(
    id: Long, ad: String, sistem: Sistem, gen: Int, yuk: Int, renk: Renk, adet: Int, musteriId: Long = 0L
): Kalem = Kalem(
    id, ad, sistem,
    gen.coerceIn(Olcu.MIN_GEN, Olcu.MAX_GEN),
    yuk.coerceIn(Olcu.MIN_YUK, Olcu.MAX_YUK),
    renk, adet.coerceIn(1, 999),
    Leaf(0, varsayilanDolgu(sistem)),
    musteriId
)

fun Kalem.enAzGen(): Int = maxOf(Olcu.MIN_GEN, enAz(kok, true) + 2 * Olcu.KASA)
fun Kalem.enAzYuk(): Int = maxOf(Olcu.MIN_YUK, enAz(kok, false) + 2 * Olcu.KASA)

fun Kalem.olcuDegistir(yeniGen: Int, yeniYuk: Int): Kalem {
    val g = yeniGen.coerceIn(enAzGen(), maxOf(enAzGen(), Olcu.MAX_GEN))
    val y = yeniYuk.coerceIn(enAzYuk(), maxOf(enAzYuk(), Olcu.MAX_YUK))
    val eski = icAlan()
    val yeni = MmRect(Olcu.KASA, Olcu.KASA, g - 2 * Olcu.KASA, y - 2 * Olcu.KASA)
    return copy(gen = g, yuk = y, kok = olcekle(kok, eski.w, eski.h, yeni.w, yeni.h))
}

fun Kalem.gozOlcuUygula(id: Int, dikey: Boolean, hedef: Int): Kalem? {
    if (hedef < Olcu.MIN_GOZ) return null
    val ic = icAlan()
    val yeni = gozOlcuAyarla(kok, ic, id, dikey, hedef)
    if (yeni != null) return copy(kok = yeni)
    val kutu = yapraklar(kok, ic).firstOrNull { it.id == id } ?: return null
    val kapliyor = if (dikey) kutu.r.w == ic.w else kutu.r.h == ic.h
    if (!kapliyor) return null
    return if (dikey) olcuDegistir(hedef + 2 * Olcu.KASA, yuk) else olcuDegistir(gen, hedef + 2 * Olcu.KASA)
}

data class Ayar(
    val profil: Double = 150.0,
    val cam: Double = 900.0,
    val panel: Double = 700.0,
    val aksesuar: Double = 350.0,
    val renkFarki: Double = 20.0,
    val solMentese: Boolean = true,
    val firmaAdi: String = "Aydeniz Metal",
    val telefon: String = "",
    val adres: String = "İzmir",
    val logoYolu: String = ""
)

data class Hesap(
    val kasa: Double,
    val kayit: Double,
    val kanat: Double,
    val cam: Double,
    val panel: Double,
    val kanatAdedi: Int,
    val alan: Double
)

fun hesapla(k: Kalem): Hesap {
    val ic = k.icAlan()
    var kayit = 0.0
    var kanat = 0.0
    var cam = 0.0
    var panel = 0.0
    var adet = 0
    val camPay = 2.0 * (Olcu.KANAT - Olcu.CAM_BINDIRME)
    for (kb in kayitlar(k.kok, ic)) kayit += (if (kb.dikey) kb.r.h else kb.r.w) / 1000.0
    for (y in yapraklar(k.kok, ic)) {
        val w = y.r.w.toDouble()
        val h = y.r.h.toDouble()
        val n = y.dolgu.surmeAdedi()
        when {
            y.dolgu == Dolgu.PANEL -> panel += w * h / 1e6
            y.dolgu == Dolgu.SABIT -> {
                val p = 2.0 * Olcu.SABIT_CAM_PAY
                cam += maxOf(0.0, w - p) * maxOf(0.0, h - p) / 1e6
            }
            n > 0 -> {
                val wn = (w + (n - 1) * Olcu.SURME_BINDIRME) / n
                kanat += n * 2.0 * (wn + h) / 1000.0
                adet += n
                cam += n * maxOf(0.0, wn - camPay) * maxOf(0.0, h - camPay) / 1e6
            }
            else -> {
                kanat += 2.0 * (w + h) / 1000.0
                adet += 1
                if (y.dolgu.kapiMi() && y.leaf.kapiKayitli) {
                    kayit += w / 1000.0
                    val ustH = h * y.leaf.kapiKayitOrani
                    val altH = (h - ustH).coerceAtLeast(0.0)
                    if (y.leaf.kapiUstDolgu == Dolgu.PANEL) panel += w * ustH / 1e6
                    else cam += maxOf(0.0, w - camPay) * maxOf(0.0, ustH - camPay) / 1e6
                    if (y.leaf.kapiAltDolgu == Dolgu.PANEL) panel += w * altH / 1e6
                    else cam += maxOf(0.0, w - camPay) * maxOf(0.0, altH - camPay) / 1e6
                } else {
                    cam += maxOf(0.0, w - camPay) * maxOf(0.0, h - camPay) / 1e6
                }
            }
        }
    }
    return Hesap(2.0 * (k.gen + k.yuk) / 1000.0, kayit, kanat, cam, panel, adet, k.gen * k.yuk / 1e6)
}

fun birimFiyat(h: Hesap, renk: Renk, a: Ayar): Double {
    val profilM = h.kasa + h.kayit + h.kanat
    val carpan = if (renk == Renk.BEYAZ) 1.0 else 1.0 + a.renkFarki / 100.0
    return profilM * a.profil * carpan + h.cam * a.cam + h.panel * a.panel + h.kanatAdedi * a.aksesuar
}

// ------------------------------ Çizim & Kayıt ----------------------------------

class CizimDuzeni(val ox: Float, val oy: Float, val olcek: Float)

fun cizimKenar(cw: Float, ch: Float): Float = (minOf(cw, ch) / 26f).coerceIn(11f, 40f) * 3f

fun cizimDuzeni(cw: Float, ch: Float, gen: Int, yuk: Int, kenar: Float): CizimDuzeni {
    val aw = maxOf(cw - 2f * kenar, 1f)
    val ah = maxOf(ch - 2f * kenar, 1f)
    val s = minOf(aw / gen, ah / yuk)
    return CizimDuzeni((cw - gen * s) / 2f, (ch - yuk * s) / 2f, s)
}

fun dugumYaz(n: Node): String = when (n) {
    is Leaf -> {
        val base = "L${n.id}.${n.dolgu.name}"
        if (n.kapiKayitli) "$base@K${(n.kapiKayitOrani * 100).roundToInt()}.${n.kapiUstDolgu.name}.${n.kapiAltDolgu.name}" else base
    }
    is Split -> "${if (n.dikey) 'V' else 'H'}${n.ilk}[${dugumYaz(n.a)},${dugumYaz(n.b)}]"
}

private class DugumOkuyucu(val s: String) {
    var i = 0
    fun sayi(): Int {
        val b = i
        while (i < s.length && s[i].isDigit()) i++
        return s.substring(b, i).toInt()
    }
    fun bekle(c: Char) { require(i < s.length && s[i] == c); i++ }
    fun oku(): Node = when (s[i++]) {
        'L' -> {
            val id = sayi(); bekle('.')
            val b = i
            while (i < s.length && (s[i].isLetterOrDigit() || s[i] == '_')) i++
            val dolgu = Dolgu.valueOf(s.substring(b, i))
            var kayitli = false; var oran = 0.55f; var ust = Dolgu.SABIT; var alt = Dolgu.PANEL
            if (i < s.length && s[i] == '@') {
                i++; bekle('K'); val pct = sayi()
                oran = (pct / 100f).coerceIn(0.08f, 0.92f)
                bekle('.')
                val p1s = i
                while (i < s.length && (s[i].isLetterOrDigit() || s[i] == '_')) i++
                val p1 = Dolgu.valueOf(s.substring(p1s, i))
                if (i < s.length && s[i] == '.') {
                    i++; val p2s = i
                    while (i < s.length && (s[i].isLetterOrDigit() || s[i] == '_')) i++
                    ust = p1; alt = Dolgu.valueOf(s.substring(p2s, i))
                } else { ust = Dolgu.SABIT; alt = p1 }
                kayitli = true
            }
            Leaf(id, dolgu, kayitli, oran, ust, alt)
        }
        'V', 'H' -> {
            val c = s[i - 1]; val ilk = sayi(); bekle('['); val a = oku(); bekle(','); val b = oku(); bekle(']')
            Split(c == 'V', ilk, a, b)
        }
        else -> throw IllegalArgumentException("bad node")
    }
}

fun dugumOku(s: String): Node? = try {
    val o = DugumOkuyucu(s); val n = o.oku(); if (o.i == s.length) n else null
} catch (_: Exception) { null }

fun kalemYaz(k: Kalem): String = listOf(
    k.id.toString(), URLEncoder.encode(k.ad, "UTF-8"), k.sistem.name,
    k.gen.toString(), k.yuk.toString(), k.renk.name, k.adet.toString(),
    dugumYaz(k.kok), k.musteriId.toString()
).joinToString("|")

fun kalemOku(satir: String): Kalem? = try {
    val p = satir.split("|"); val kok = dugumOku(p[7]) ?: return null
    Kalem(
        p[0].toLong(), URLDecoder.decode(p[1], "UTF-8"), Sistem.valueOf(p[2]),
        p[3].toInt(), p[4].toInt(), Renk.valueOf(p[5]), p[6].toInt(),
        kok, p.getOrNull(8)?.toLongOrNull() ?: 0L
    )
} catch (_: Exception) { null }

fun kalemleriYaz(l: List<Kalem>): String = l.joinToString("\n") { kalemYaz(it) }
fun kalemleriOku(s: String): List<Kalem> = s.split("\n").filter { it.isNotBlank() }.mapNotNull { kalemOku(it) }

fun ayarYaz(a: Ayar): String = listOf(
    a.profil.toString(), a.cam.toString(), a.panel.toString(),
    a.aksesuar.toString(), a.renkFarki.toString(), a.solMentese.toString(),
    URLEncoder.encode(a.firmaAdi, "UTF-8"),
    URLEncoder.encode(a.telefon, "UTF-8"),
    URLEncoder.encode(a.adres, "UTF-8"),
    URLEncoder.encode(a.logoYolu, "UTF-8")
).joinToString("|")

fun ayarOku(s: String?): Ayar {
    if (s.isNullOrBlank()) return Ayar()
    return try {
        val p = s.split("|")
        Ayar(
            profil = p.getOrNull(0)?.toDoubleOrNull() ?: 150.0,
            cam = p.getOrNull(1)?.toDoubleOrNull() ?: 900.0,
            panel = p.getOrNull(2)?.toDoubleOrNull() ?: 700.0,
            aksesuar = p.getOrNull(3)?.toDoubleOrNull() ?: 350.0,
            renkFarki = p.getOrNull(4)?.toDoubleOrNull() ?: 20.0,
            solMentese = p.getOrNull(5)?.toBooleanStrictOrNull() ?: true,
            firmaAdi = p.getOrNull(6)?.let { URLDecoder.decode(it, "UTF-8") } ?: "Aydeniz Metal",
            telefon = p.getOrNull(7)?.let { URLDecoder.decode(it, "UTF-8") } ?: "",
            adres = p.getOrNull(8)?.let { URLDecoder.decode(it, "UTF-8") } ?: "İzmir",
            logoYolu = p.getOrNull(9)?.let { URLDecoder.decode(it, "UTF-8") } ?: ""
        )
    } catch (_: Exception) { Ayar() }
}

// ------------------------------ Müşteriler -------------------------------------

data class Musteri(val id: Long, val ad: String)

fun musterileriYaz(l: List<Musteri>): String =
    l.joinToString("\n") { "${it.id}|${URLEncoder.encode(it.ad, "UTF-8")}" }

fun musterileriOku(s: String): List<Musteri> =
    s.split("\n").filter { it.isNotBlank() }.mapNotNull { satir ->
        try {
            val p = satir.split("|")
            Musteri(p[0].toLong(), URLDecoder.decode(p[1], "UTF-8"))
        } catch (_: Exception) { null }
    }

fun pozNumarala(l: List<Kalem>): List<Kalem> {
    val sayac = HashMap<Long, Int>()
    return l.map { k ->
        val n = (sayac[k.musteriId] ?: 0) + 1
        sayac[k.musteriId] = n
        k.copy(ad = "Poz $n")
    }
}

class GocSonucu(val musteriler: List<Musteri>, val kalemler: List<Kalem>, val degisti: Boolean)

fun eskiVeriyiTasi(musteriler: List<Musteri>, kalemler: List<Kalem>, eskiAd: String, yeniId: Long): GocSonucu {
    val sahipsiz = kalemler.filter { k -> musteriler.none { it.id == k.musteriId } }
    if (sahipsiz.isEmpty()) return GocSonucu(musteriler, kalemler, false)
    val liste = if (musteriler.isEmpty()) listOf(Musteri(yeniId, eskiAd.trim().ifBlank { "Müşteri 1" })) else musteriler
    val hedef = liste[0].id
    return GocSonucu(liste, kalemler.map { k -> if (liste.none { it.id == k.musteriId }) k.copy(musteriId = hedef) else k }, true)
}

// ===================================================================================
// RENK PALETİ VE ÇİZİM
// ===================================================================================

class Palet(val ana: Color, val acik: Color, val koyu: Color, val cizgi: Color, val ahsap: Boolean)

fun palet(r: Renk): Palet = when (r) {
    Renk.BEYAZ -> Palet(Color(0xFFF4F5F2), Color(0xFFFFFFFF), Color(0xFFC9CED3), Color(0xFF2B3440), false)
    Renk.ANTRASIT -> Palet(Color(0xFF3B4248), Color(0xFF5B656D), Color(0xFF22272B), Color(0xFF0B0E10), false)
    Renk.ALTIN_MESE -> Palet(Color(0xFFB8803F), Color(0xFFD9A766), Color(0xFF8A5A24), Color(0xFF3D2408), true)
    Renk.VIZON -> Palet(Color(0xFF8E7F73), Color(0xFFAB9E93), Color(0xFF6B5D52), Color(0xFF2E2620), false)
}

class CizimSecenek(
    val olculer: Boolean,
    val etiketler: Boolean,
    val secili: Int?,
    val hedef: Int?,
    val solMentese: Boolean,
    val duzenIsareti: Boolean = false,
    val hedefUstteMi: Boolean? = null
)

private fun DrawScope.profilRam(l: Float, t: Float, r: Float, b: Float, kal: Float, pal: Palet, lw: Float) {
    val w = r - l; val h = b - t
    if (w <= 0f || h <= 0f) return
    if (w < 2f * kal + 1f || h < 2f * kal + 1f) {
        drawRect(pal.ana, Offset(l, t), Size(w, h))
        drawRect(pal.cizgi, Offset(l, t), Size(w, h), style = Stroke(lw))
        return
    }
    fun parca(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, x4: Float, y4: Float, c1: Color, c2: Color, g0: Offset, g1: Offset) {
        val p = Path().apply { moveTo(x1, y1); lineTo(x2, y2); lineTo(x3, y3); lineTo(x4, y4); close() }
        drawPath(p, Brush.linearGradient(listOf(c1, c2), g0, g1))
        drawPath(p, pal.cizgi, style = Stroke(lw))
    }
    parca(l, t, r, t, r - kal, t + kal, l + kal, t + kal, pal.acik, pal.ana, Offset(l, t), Offset(l, t + kal))
    parca(l, b, r, b, r - kal, b - kal, l + kal, b - kal, pal.ana, pal.koyu, Offset(l, b - kal), Offset(l, b))
    parca(l, t, l, b, l + kal, b - kal, l + kal, t + kal, pal.acik, pal.ana, Offset(l, t), Offset(l + kal, t))
    parca(r, t, r, b, r - kal, b - kal, r - kal, t + kal, pal.ana, pal.koyu, Offset(r - kal, t), Offset(r, t))
}

private fun DrawScope.cizCam(l: Float, t: Float, r: Float, b: Float, lw: Float, cizgi: Color) {
    val w = r - l; val h = b - t
    if (w <= 1f || h <= 1f) return
    drawRect(Brush.linearGradient(listOf(Color(0xFFE6F4FE), Color(0xFFA9D2F5), Color(0xFF7DB6E8)), Offset(l, t), Offset(r, b)), Offset(l, t), Size(w, h))
    val p = Path().apply { moveTo(l + w * 0.14f, b); lineTo(l + w * 0.50f, t); lineTo(l + w * 0.68f, t); lineTo(l + w * 0.32f, b); close() }
    drawPath(p, Color.White.copy(alpha = 0.28f))
    drawRect(cizgi, Offset(l, t), Size(w, h), style = Stroke(lw))
}

private fun DrawScope.cizPanel(l: Float, t: Float, r: Float, b: Float, pal: Palet, lw: Float) {
    val w = r - l; val h = b - t
    if (w <= 1f || h <= 1f) return
    drawRect(pal.ana, Offset(l, t), Size(w, h))
    drawRect(pal.cizgi, Offset(l, t), Size(w, h), style = Stroke(lw))
}

private fun DrawScope.cizKanat(l: Float, t: Float, r: Float, b: Float, pal: Palet, lw: Float, s: Float) {
    val kal = Olcu.KANAT * s; val ic = (Olcu.KANAT - Olcu.CAM_BINDIRME) * s
    cizCam(l + ic, t + ic, r - ic, b - ic, lw, pal.cizgi)
    profilRam(l, t, r, b, kal, pal, lw)
}

private fun DrawScope.cizKulp(x: Float, y: Float, s: Float, lw: Float, yatay: Boolean) {
    val uzun = maxOf(12f, 130f * s); val kisa = maxOf(4f, 28f * s)
    val kw = if (yatay) uzun else kisa; val kh = if (yatay) kisa else uzun
    val rad = minOf(kw, kh) / 2f
    drawRoundRect(Color(0xFFCBD5E1), Offset(x - kw / 2f, y - kh / 2f), Size(kw, kh), CornerRadius(rad, rad))
    drawRoundRect(Color(0xFF334155), Offset(x - kw / 2f, y - kh / 2f), Size(kw, kh), CornerRadius(rad, rad), style = Stroke(maxOf(1.2f, lw * 0.7f)))
}

private fun DrawScope.cizSembol(dolgu: Dolgu, l: Float, t: Float, r: Float, b: Float, lw: Float, solMentese: Boolean, s: Float) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(lw * 4f, lw * 3f), 0f)
    val renk = Color(0xFF0F172A); val cx = (l + r) / 2f; val cy = (t + b) / 2f
    val solda = dolgu.menteseSolda(solMentese); val yarim = Olcu.KANAT * s * 0.5f
    if (solda != null) {
        val mx = if (solda) l else r; val kx = if (solda) r else l
        drawLine(renk, Offset(mx, t), Offset(kx, cy), lw, pathEffect = dash)
        drawLine(renk, Offset(mx, b), Offset(kx, cy), lw, pathEffect = dash)
        cizKulp(if (dolgu.kapiMi()) (if (solda) r - yarim * 1.4f else l + yarim * 1.4f) else (if (solda) r - yarim else l + yarim), cy, s, lw, dolgu.kapiMi())
    }
    if (dolgu.vasistasli()) {
        drawLine(renk, Offset(l, b), Offset(cx, t), lw, pathEffect = dash)
        drawLine(renk, Offset(r, b), Offset(cx, t), lw, pathEffect = dash)
        if (solda == null) cizKulp(cx, t + yarim, s, lw, true)
    }
}

private fun DrawScope.cizOk(cx: Float, cy: Float, uzunluk: Float, saga: Boolean, lw: Float) {
    if (uzunluk <= 2f) return
    val renk = Color(0xFF0F172A); val h = uzunluk / 2f; val dir = if (saga) 1f else -1f
    drawLine(renk, Offset(cx - dir * h, cy), Offset(cx + dir * h, cy), lw * 1.6f)
    val ah = maxOf(6f, h * 0.45f)
    val p = Path().apply { moveTo(cx + dir * h, cy); lineTo(cx + dir * h - dir * ah, cy - ah * 0.6f); lineTo(cx + dir * h - dir * ah, cy + ah * 0.6f); close() }
    drawPath(p, renk)
}

fun DrawScope.cizPencere(k: Kalem, d: CizimDuzeni, sec: CizimSecenek) {
    val pal = palet(k.renk); val s = d.olcek; val lw = (s * 14f).coerceIn(1f, 4f)
    fun px(mm: Int): Float = d.ox + mm * s
    fun py(mm: Int): Float = d.oy + mm * s
    val l0 = px(0); val t0 = py(0); val r0 = px(k.gen); val b0 = py(k.yuk)
    val ic = k.icAlan(); val liste = yapraklar(k.kok, ic)

    drawRect(Color.Black.copy(alpha = 0.16f), Offset(l0 + lw * 2f, t0 + lw * 2.5f), Size(r0 - l0, b0 - t0))
    drawRect(pal.koyu, Offset(l0, t0), Size(r0 - l0, b0 - t0))

    for (y in liste) {
        val l = px(y.r.x); val t = py(y.r.y); val r = px(y.r.sag); val b = py(y.r.alt)
        val n = y.dolgu.surmeAdedi()
        when {
            y.dolgu == Dolgu.PANEL -> cizPanel(l, t, r, b, pal, lw)
            y.dolgu == Dolgu.SABIT -> cizCam(l, t, r, b, lw, pal.cizgi)
            n > 0 -> {
                val wn = (y.r.w + (n - 1) * Olcu.SURME_BINDIRME) / n.toFloat()
                for (i in 0 until n) {
                    val sx = y.r.x + i * (wn - Olcu.SURME_BINDIRME)
                    val kl = d.ox + sx * s; val kr = d.ox + (sx + wn) * s
                    cizKanat(kl, t, kr, b, pal, lw, s)
                    cizOk((kl + kr) / 2f, (t + b) / 2f, minOf((kr - kl) * 0.45f, (b - t) * 0.3f), i % 2 == 0, lw)
                }
            }
            y.dolgu.kapiMi() && y.leaf.kapiKayitli -> {
                val kal = Olcu.KANAT * s; val kayitKalin = maxOf(6f, Olcu.KAYIT * s * 0.55f)
                val kayitY = t + (b - t) * y.leaf.kapiKayitOrani
                val icSol = (l + kal).coerceAtMost(r); val icSag = (r - kal).coerceAtLeast(icSol)
                cizKanat(l, t, r, b, pal, lw, s)
                val ustAlt = (kayitY - kayitKalin / 2f).coerceAtLeast(t + kal)
                if (icSag - icSol > 2f && ustAlt - (t + kal) > 2f && y.leaf.kapiUstDolgu == Dolgu.PANEL) cizPanel(icSol, t + kal, icSag, ustAlt, pal, lw)
                val altUst = kayitY + kayitKalin / 2f; val altAlt = (b - kal).coerceAtLeast(altUst)
                if (icSag - icSol > 2f && altAlt - altUst > 2f) {
                    if (y.leaf.kapiAltDolgu == Dolgu.PANEL) cizPanel(icSol, altUst, icSag, altAlt, pal, lw)
                    else cizCam(icSol, altUst, icSag, altAlt, lw, pal.cizgi)
                }
                if (icSag - icSol > 2f) {
                    val renkler = listOf(pal.acik, pal.ana, pal.koyu)
                    drawRect(Brush.verticalGradient(renkler, kayitY - kayitKalin / 2f, kayitY + kayitKalin / 2f), Offset(icSol, kayitY - kayitKalin / 2f), Size(icSag - icSol, kayitKalin))
                    drawRect(pal.cizgi, Offset(icSol, kayitY - kayitKalin / 2f), Size(icSag - icSol, kayitKalin), style = Stroke(lw))
                }
                cizSembol(y.dolgu, l, t, r, b, lw, sec.solMentese, s)
            }
            else -> { cizKanat(l, t, r, b, pal, lw, s); cizSembol(y.dolgu, l, t, r, b, lw, sec.solMentese, s) }
        }
    }

    for (kb in kayitlar(k.kok, ic)) {
        val l = px(kb.r.x); val t = py(kb.r.y); val r = px(kb.r.sag); val b = py(kb.r.alt)
        val renkler = listOf(pal.acik, pal.ana, pal.koyu)
        val br = if (kb.dikey) Brush.horizontalGradient(renkler, l, r) else Brush.verticalGradient(renkler, t, b)
        drawRect(br, Offset(l, t), Size(r - l, b - t))
        drawRect(pal.cizgi, Offset(l, t), Size(r - l, b - t), style = Stroke(lw))
    }

    profilRam(l0, t0, r0, b0, Olcu.KASA * s, pal, lw)

    fun vurgula(id: Int?, renk: Color, dolu: Float, ustteMi: Boolean? = null) {
        if (id == null) return
        val y = liste.firstOrNull { it.id == id } ?: return
        val l = px(y.r.x); val t = py(y.r.y); val w = px(y.r.sag) - l; val h = py(y.r.alt) - t
        if (y.dolgu.kapiMi() && y.leaf.kapiKayitli && ustteMi != null) {
            val kayitY = t + h * y.leaf.kapiKayitOrani
            val rectTop = if (ustteMi) t else kayitY
            val rectH = if (ustteMi) (kayitY - t).coerceAtLeast(0f) else (t + h - kayitY).coerceAtLeast(0f)
            drawRect(renk.copy(alpha = dolu), Offset(l, rectTop), Size(w, rectH))
            drawRect(renk, Offset(l, rectTop), Size(w, rectH), style = Stroke(lw * 1.8f))
        } else {
            drawRect(renk.copy(alpha = dolu), Offset(l, t), Size(w, h))
            drawRect(renk, Offset(l, t), Size(w, h), style = Stroke(lw * 1.8f))
        }
    }
    vurgula(sec.secili, Color(0xFF2563EB), 0.18f)
    vurgula(sec.hedef, Color(0xFFEA580C), 0.30f, sec.hedefUstteMi)

    if (sec.etiketler || sec.olculer) {
        val ts = (minOf(size.width, size.height) / 26f).coerceIn(11f, 40f)
        val nc = drawContext.canvas.nativeCanvas
        val boya = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply { textAlign = AndroidPaint.Align.CENTER }
        if (sec.etiketler) {
            boya.textSize = ts * 0.8f; boya.color = AndroidColor.rgb(15, 23, 42)
            for (y in liste) {
                val cw = y.r.w * s; val ch = y.r.h * s
                if (cw > ts * 4.5f && ch > ts * 3f) nc.drawText("${y.r.w}×${y.r.h}", px(y.r.x) + cw / 2f, py(y.r.y) + ch * 0.84f, boya)
            }
        }
        if (sec.olculer) {
            boya.textSize = ts; boya.color = AndroidColor.rgb(30, 58, 138)
            val cr = Color(0xFF1E3A8A)
            val oy2 = t0 - ts * 1.4f
            drawLine(cr, Offset(l0, oy2), Offset(r0, oy2), lw)
            nc.drawText(k.gen.toString(), (l0 + r0) / 2f, oy2 - ts * 0.35f, boya)
            val ox2 = l0 - ts * 1.4f
            drawLine(cr, Offset(ox2, t0), Offset(ox2, b0), lw)
            nc.save(); nc.rotate(-90f, ox2 - ts * 0.35f, (t0 + b0) / 2f)
            nc.drawText(k.yuk.toString(), ox2 - ts * 0.35f, (t0 + b0) / 2f, boya); nc.restore()
        }
    }
}

enum class Arac(val ad: String, val kisa: String, val dolgu: Dolgu?) {
    DIKEY("Dikey Kayıt", "Dikey", null), YATAY("Yatay Kayıt", "Yatay", null), SIL("Kayıt Sil", "Kayıt Sil", null),
    KAPI_SOL("Sol Kapı", "Sol Kapı", Dolgu.KAPI_SOL), KAPI_SAG("Sağ Kapı", "Sağ Kapı", Dolgu.KAPI_SAG),
    SABIT("Sabit Cam", "Sabit", Dolgu.SABIT), SOL("Sol Açılır", "Sol", Dolgu.SOL_ACILIR), SAG("Sağ Açılır", "Sağ", Dolgu.SAG_ACILIR),
    VASISTAS("Vasistas", "Vasistas", Dolgu.VASISTAS), SOL_CIFT("Sol Çift Açılım", "Sol Çift", Dolgu.SOL_CIFT),
    SAG_CIFT("Sağ Çift Açılım", "Sağ Çift", Dolgu.SAG_CIFT), SURME2("2'li Sürme", "2'li", Dolgu.SURME2),
    SURME3("3'lü Sürme", "3'lü", Dolgu.SURME3), SURME4("4'lü Sürme", "4'lü", Dolgu.SURME4), PANEL("Panel", "Panel", Dolgu.PANEL)
}

@Composable
fun AracSimge(arac: Arac, solMentese: Boolean, modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width; val h = size.height; val lw = maxOf(1f, w / 22f)
        val l = w * 0.1f; val t = h * 0.1f; val r = w * 0.9f; val b = h * 0.9f
        val pal = palet(Renk.BEYAZ); val kal = w * 0.11f; val s = w / 170f
        when (arac) {
            Arac.DIKEY -> { cizCam(l, t, r, b, lw, pal.cizgi); drawRect(pal.ana, Offset(w / 2f - kal / 2f, t), Size(kal, b - t)) }
            Arac.YATAY -> { cizCam(l, t, r, b, lw, pal.cizgi); drawRect(pal.ana, Offset(l, h / 2f - kal / 2f), Size(r - l, kal)) }
            Arac.SIL -> { cizCam(l, t, r, b, lw, pal.cizgi); drawLine(Color(0xFFDC2626), Offset(l, t), Offset(r, b), lw * 1.6f); drawLine(Color(0xFFDC2626), Offset(r, t), Offset(l, b), lw * 1.6f) }
            Arac.SABIT -> cizCam(l, t, r, b, lw, pal.cizgi)
            Arac.PANEL -> cizPanel(l, t, r, b, pal, lw)
            else -> {
                val dolgu = arac.dolgu ?: Dolgu.SABIT; val n = dolgu.surmeAdedi()
                if (n > 0) {
                    val bw = (r - l) / n
                    for (i in 0 until n) cizCam(l + i * bw, t, l + (i + 1) * bw, b, lw, pal.cizgi)
                    cizOk((l + r) / 2f, (t + b) / 2f, (r - l) * 0.6f, true, lw)
                } else { cizCam(l, t, r, b, lw, pal.cizgi); profilRam(l, t, r, b, kal * 0.8f, pal, lw); cizSembol(dolgu, l, t, r, b, lw * 0.8f, solMentese, s) }
            }
        }
    }
}

@Composable
fun KalemOnizleme(k: Kalem, ayar: Ayar, modifier: Modifier) {
    Canvas(modifier) {
        val d = cizimDuzeni(size.width, size.height, k.gen, k.yuk, 4f)
        cizPencere(k, d, CizimSecenek(false, false, null, null, ayar.solMentese))
    }
}

fun fmt(v: Double, d: Int = 2): String = String.format(java.util.Locale("tr", "TR"), "%.${d}f", v)
fun para(v: Double): String = String.format(java.util.Locale("tr", "TR"), "%,.0f", v)
fun ondalik(v: Double): String = if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
fun String.sayi(varsayilan: Double): Double = this.replace(',', '.').toDoubleOrNull() ?: varsayilan

private fun decodeLogoBitmap(path: String, maxPx: Int = 512): Bitmap? {
    if (path.isBlank()) return null
    val f = File(path)
    if (!f.exists()) return null
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, opts)
    var sample = 1
    while (opts.outWidth / sample > maxPx || opts.outHeight / sample > maxPx) sample *= 2
    return BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
}

// ===================================================================================
// DEPO
// ===================================================================================

class Depo(private val ctx: Context) {
    private val pref = ctx.getSharedPreferences("prowindoor_v2", Context.MODE_PRIVATE)
    var musteriler by mutableStateOf<List<Musteri>>(emptyList()); private set
    var kalemler by mutableStateOf<List<Kalem>>(emptyList()); private set
    var ayar by mutableStateOf(ayarOku(pref.getString("ayar", null))); private set

    init {
        val m0 = musterileriOku(pref.getString("musteriler", "") ?: "")
        val k0 = kalemleriOku(pref.getString("kalemler", "") ?: "")
        val goc = eskiVeriyiTasi(m0, k0, pref.getString("musteri", "") ?: "", System.currentTimeMillis())
        musteriler = goc.musteriler; kalemler = pozNumarala(goc.kalemler)
        if (goc.degisti) { musterileriDiske(); kalemleriDiske() }
    }

    private fun musterileriDiske() = pref.edit().putString("musteriler", musterileriYaz(musteriler)).apply()
    private fun kalemleriDiske() = pref.edit().putString("kalemler", kalemleriYaz(kalemler)).apply()
    private fun kalemleriKaydet(l: List<Kalem>) { kalemler = pozNumarala(l); kalemleriDiske() }

    fun kalemlerOf(musteriId: Long): List<Kalem> = kalemler.filter { it.musteriId == musteriId }
    fun musteriEkle(ad: String): Long { val m = Musteri(System.currentTimeMillis(), ad); musteriler = musteriler + m; musterileriDiske(); return m.id }
    fun musteriAdDegistir(id: Long, ad: String) { musteriler = musteriler.map { if (it.id == id) it.copy(ad = ad) else it }; musterileriDiske() }
    fun musteriSil(id: Long) { musteriler = musteriler.filter { it.id != id }; musterileriDiske(); kalemleriKaydet(kalemler.filter { it.musteriId != id }) }
    fun kalemEkle(k: Kalem) = kalemleriKaydet(kalemler + k)
    fun kalemGuncelle(k: Kalem) = kalemleriKaydet(kalemler.map { if (it.id == k.id) k else it })
    fun kalemSil(id: Long) = kalemleriKaydet(kalemler.filter { it.id != id })
    fun kalemKopyala(id: Long) { val k = kalemler.firstOrNull { it.id == id } ?: return; kalemleriKaydet(kalemler + k.copy(id = System.currentTimeMillis())) }
    fun ayarKaydet(a: Ayar) { ayar = a; pref.edit().putString("ayar", ayarYaz(a)).apply() }

    fun logoIceriAl(uri: Uri): String? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > 800 || bounds.outHeight / sample > 800) sample *= 2
        val bmp = ctx.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null
        val hedef = File(ctx.filesDir, "firma_logo.png")
        FileOutputStream(hedef).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 95, out) }
        bmp.recycle()
        hedef.absolutePath
    } catch (_: Exception) { null }

    fun logoSil() {
        val yol = ayar.logoYolu
        if (yol.isNotBlank()) runCatching { File(yol).delete() }
        ayarKaydet(ayar.copy(logoYolu = ""))
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize().systemBarsPadding(), color = Color(0xFFE2E8F0)) {
                    ProWindoorApp()
                }
            }
        }
    }
}

@Composable
fun ProWindoorApp() {
    val ctx = LocalContext.current
    val depo = remember { Depo(ctx.applicationContext) }
    var ekran by rememberSaveable { mutableStateOf("musteriler") }
    var musteriId by rememberSaveable { mutableStateOf(0L) }
    var duzenlenenId by rememberSaveable { mutableStateOf(0L) }
    val musteri = depo.musteriler.firstOrNull { it.id == musteriId }
    val kalem = depo.kalemler.firstOrNull { it.id == duzenlenenId && it.musteriId == musteriId }
    if (ekran == "editor" && kalem != null && musteri != null) {
        BackHandler { ekran = "liste" }
        EditorEkrani(
            kalem = kalem, ayar = depo.ayar,
            onDegis = { depo.kalemGuncelle(it) }, onGeri = { ekran = "liste" },
            onYeniPoz = { sistem, g, y, renk, adet ->
                val yeni = yeniKalem(System.currentTimeMillis(), "Poz", sistem, g, y, renk, adet, musteri.id)
                depo.kalemEkle(yeni)
                Toast.makeText(ctx, "${kalem.ad} kaydedildi. Yeni poz açıldı.", Toast.LENGTH_SHORT).show()
                duzenlenenId = yeni.id
            }
        )
    } else if (ekran != "musteriler" && musteri != null) {
        BackHandler { ekran = "musteriler" }
        ListeEkrani(depo = depo, musteri = musteri, onGeri = { ekran = "musteriler" }, onAc = { id -> duzenlenenId = id; ekran = "editor" })
    } else {
        MusteriEkrani(depo = depo, onAc = { id -> musteriId = id; ekran = "liste" })
    }
}

// ===================================================================================
// ORTAK BİLEŞENLER VE AYARLAR (LOGO EKLE + FİRMA)
// ===================================================================================

@Composable
fun SecimChip(etiket: String, secili: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clickable { onClick() }
            .background(if (secili) Color(0xFFDBEAFE) else Color.White, RoundedCornerShape(16.dp))
            .border(if (secili) 1.5.dp else 1.dp, if (secili) Color(0xFF2563EB) else Color(0xFFCBD5E1), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) { Text(etiket, fontSize = 12.sp, maxLines = 1, fontWeight = if (secili) FontWeight.Bold else FontWeight.Normal, color = Color(0xFF0F172A)) }
}

@Composable
fun RenkSecici(secili: Renk, onSec: (Renk) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Renk.entries.forEach { r ->
            val p = palet(r); val sec = r == secili
            Row(
                Modifier.clickable { onSec(r) }.background(if (sec) Color(0xFFDBEAFE) else Color.White, RoundedCornerShape(14.dp))
                    .border(if (sec) 1.5.dp else 1.dp, if (sec) Color(0xFF2563EB) else Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(14.dp).background(p.ana, CircleShape).border(1.dp, Color(0xFF64748B), CircleShape))
                Spacer(Modifier.width(5.dp))
                Text(r.ad, fontSize = 11.sp, maxLines = 1, fontWeight = if (sec) FontWeight.Bold else FontWeight.Normal, color = Color(0xFF0F172A))
            }
        }
    }
}

@Composable
fun AdetKutusu(adet: Int, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clickable { onClick() }.background(Color.White, RoundedCornerShape(10.dp)).border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp)).padding(vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Adet", fontSize = 10.sp, color = Color(0xFF475569)); Text("$adet ✎", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
    }
}

@Composable
fun RenkKutusu(r: Renk, secili: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val p = palet(r)
    Column(modifier.clickable { onClick() }.background(if (secili) Color(0xFFDBEAFE) else Color.White, RoundedCornerShape(10.dp)).border(if (secili) 2.dp else 1.dp, if (secili) Color(0xFF2563EB) else Color(0xFFCBD5E1), RoundedCornerShape(10.dp)).padding(vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(20.dp).background(p.ana, CircleShape).border(1.dp, Color(0xFF64748B), CircleShape))
        Spacer(Modifier.height(2.dp))
        Text(r.ad, fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip, fontWeight = if (secili) FontWeight.Bold else FontWeight.Normal, color = Color(0xFF0F172A))
    }
}

@Composable
fun SayiAlani(etiket: String, deger: String, onDeger: (String) -> Unit) {
    OutlinedTextField(
        value = deger, onValueChange = { onDeger(it.filter { c -> c.isDigit() || c == '.' || c == ',' }) },
        label = { Text(etiket) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true, modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun SayiDialog(baslik: String, ilk: Int, ipucu: String, onTamam: (Int) -> Unit, onIptal: () -> Unit) {
    var t by remember { mutableStateOf(ilk.toString()) }
    AlertDialog(
        onDismissRequest = onIptal, title = { Text(baslik, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(ipucu, fontSize = 12.sp, color = Color(0xFF475569))
                OutlinedTextField(value = t, onValueChange = { t = it.filter { c -> c.isDigit() } }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { onTamam(t.toIntOrNull() ?: ilk) }) { Text("Uygula") } },
        dismissButton = { TextButton(onClick = onIptal) { Text("İptal") } }
    )
}

@Composable
fun YeniKalemDialog(onTamam: (Sistem, Int, Int, Renk, Int) -> Unit, onIptal: () -> Unit, ilkSistem: Sistem = Sistem.ACILIR, ilkRenk: Renk = Renk.BEYAZ) {
    var sistem by remember { mutableStateOf(ilkSistem) }
    var genT by remember { mutableStateOf("") }
    var yukT by remember { mutableStateOf("") }
    var renk by remember { mutableStateOf(ilkRenk) }
    var adetT by remember { mutableStateOf("1") }
    AlertDialog(
        onDismissRequest = onIptal, title = { Text("Yeni kalem", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Sistem.entries.forEach { s -> SecimChip(s.ad, s == sistem) { sistem = s } } }
                OutlinedTextField(value = genT, onValueChange = { genT = it.filter { c -> c.isDigit() } }, label = { Text("Genişlik (mm)") }, placeholder = { Text(sistem.genVarsayilan.toString()) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = yukT, onValueChange = { yukT = it.filter { c -> c.isDigit() } }, label = { Text("Yükseklik (mm)") }, placeholder = { Text(sistem.yukVarsayilan.toString()) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = adetT, onValueChange = { adetT = it.filter { c -> c.isDigit() } }, label = { Text("Adet") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(Modifier.horizontalScroll(rememberScrollState())) { RenkSecici(renk) { renk = it } }
            }
        },
        confirmButton = { Button(onClick = { onTamam(sistem, genT.toIntOrNull() ?: sistem.genVarsayilan, yukT.toIntOrNull() ?: sistem.yukVarsayilan, renk, adetT.toIntOrNull() ?: 1) }) { Text("Oluştur ve çiz") } },
        dismissButton = { TextButton(onClick = onIptal) { Text("İptal") } }
    )
}

@Composable
fun AyarDialog(depo: Depo, onKaydet: (Ayar) -> Unit, onIptal: () -> Unit) {
    val ctx = LocalContext.current
    val ayar = depo.ayar
    var profil by remember { mutableStateOf(ondalik(ayar.profil)) }
    var cam by remember { mutableStateOf(ondalik(ayar.cam)) }
    var panel by remember { mutableStateOf(ondalik(ayar.panel)) }
    var aksesuar by remember { mutableStateOf(ondalik(ayar.aksesuar)) }
    var renkFarki by remember { mutableStateOf(ondalik(ayar.renkFarki)) }
    var firmaAdi by remember { mutableStateOf(ayar.firmaAdi) }
    var telefon by remember { mutableStateOf(ayar.telefon) }
    var adres by remember { mutableStateOf(ayar.adres) }
    var logoYolu by remember { mutableStateOf(ayar.logoYolu) }
    var logoSurum by remember { mutableIntStateOf(0) }
    var sol by remember { mutableStateOf(ayar.solMentese) }

    val logoSecici = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val kaydedilen = depo.logoIceriAl(uri)
            if (kaydedilen != null) {
                logoYolu = kaydedilen
                logoSurum++
                Toast.makeText(ctx, "Logo eklendi. Çıktıların sol üstünde görünecek.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(ctx, "Logo yüklenemedi.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onIptal,
        title = { Text("Ayarlar", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Logo ekle (PDF / JPG / PNG sol üst)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A365D))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            val bmp = remember(logoYolu, logoSurum) { decodeLogoBitmap(logoYolu, 240) }
                            Box(
                                Modifier.size(56.dp).background(Color.White, RoundedCornerShape(8.dp))
                                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (bmp != null) {
                                    Image(bitmap = bmp.asImageBitmap(), contentDescription = "Firma logosu", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(4.dp))
                                } else {
                                    Text("Logo\nYok", fontSize = 10.sp, textAlign = TextAlign.Center, color = Color(0xFF64748B))
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(onClick = { logoSecici.launch("image/*") }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                                    Text(if (logoYolu.isBlank()) "Logo ekle" else "Logoyu değiştir", fontSize = 12.sp)
                                }
                                if (logoYolu.isNotBlank()) {
                                    TextButton(onClick = { depo.logoSil(); logoYolu = ""; logoSurum++ }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                                        Text("Logoyu kaldır", fontSize = 11.sp, color = Color(0xFFDC2626))
                                    }
                                }
                            }
                        }
                    }
                }

                Text("Firma Bilgileri", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A365D))
                OutlinedTextField(value = firmaAdi, onValueChange = { firmaAdi = it }, label = { Text("Firma adı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = telefon, onValueChange = { telefon = it }, label = { Text("Telefon") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = adres, onValueChange = { adres = it }, label = { Text("Adres / şehir") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text("Birim Fiyatlar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A365D))
                SayiAlani("Profil (₺ / metre)", profil) { profil = it }
                SayiAlani("Cam (₺ / m²)", cam) { cam = it }
                SayiAlani("Panel (₺ / m²)", panel) { panel = it }
                SayiAlani("Aksesuar (₺ / hareketli kanat)", aksesuar) { aksesuar = it }
                SayiAlani("Beyaz dışı renk farkı (% profil)", renkFarki) { renkFarki = it }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = sol, onCheckedChange = { sol = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Sol kanatta menteşe solda, kol sağda çizilsin.", fontSize = 11.sp, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onKaydet(
                    Ayar(
                        profil = profil.sayi(ayar.profil), cam = cam.sayi(ayar.cam), panel = panel.sayi(ayar.panel),
                        aksesuar = aksesuar.sayi(ayar.aksesuar), renkFarki = renkFarki.sayi(ayar.renkFarki),
                        solMentese = sol, firmaAdi = firmaAdi.trim().ifBlank { "Aydeniz Metal" },
                        telefon = telefon.trim(), adres = adres.trim(), logoYolu = logoYolu
                    )
                )
            }) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onIptal) { Text("İptal") } }
    )
}

// ===================================================================================
// MÜŞTERİ, LİSTE VE EDİTÖR EKRANLARI
// ===================================================================================

@Composable
fun MusteriAdDialog(baslik: String, ilk: String, onTamam: (String) -> Unit, onIptal: () -> Unit) {
    var t by remember { mutableStateOf(ilk) }
    AlertDialog(
        onDismissRequest = onIptal, title = { Text(baslik, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = { OutlinedTextField(value = t, onValueChange = { t = it }, label = { Text("Müşteri adı / iş yeri") }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
        confirmButton = { Button(onClick = { onTamam(t.trim()) }, enabled = t.isNotBlank()) { Text("Kaydet") } },
        dismissButton = { TextButton(onClick = onIptal) { Text("İptal") } }
    )
}

@Composable
fun MusteriEkrani(depo: Depo, onAc: (Long) -> Unit) {
    var yeniDialog by remember { mutableStateOf(false) }
    var ayarDialog by remember { mutableStateOf(false) }
    var adDegisecek by remember { mutableStateOf<Musteri?>(null) }
    var silinecek by remember { mutableStateOf<Musteri?>(null) }
    val ayar = depo.ayar

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF1A365D)).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(ayar.firmaAdi.ifBlank { "Aydeniz Metal" }, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Müşteriler", color = Color(0xFFBEE3F8), fontSize = 11.sp)
            }
            TextButton(onClick = { ayarDialog = true }) { Text("⚙ Ayarlar", color = Color(0xFFFBD38D)) }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            depo.musteriler.forEach { m ->
                val ks = depo.kalemlerOf(m.id)
                val toplam = ks.sumOf { birimFiyat(hesapla(it), it.renk, ayar) * it.adet }
                Card(Modifier.fillMaxWidth().clickable { onAc(m.id) }, colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(m.ad, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${ks.size} kalem", fontSize = 12.sp, color = Color(0xFF475569))
                            Text("${para(toplam)} ₺", fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            TextButton(onClick = { adDegisecek = m }) { Text("Adı değiştir", fontSize = 12.sp) }
                            TextButton(onClick = { silinecek = m }) { Text("Sil", fontSize = 12.sp, color = Color(0xFFDC2626)) }
                        }
                    }
                }
            }
        }
        Surface(shadowElevation = 8.dp, color = Color.White) {
            Column(Modifier.fillMaxWidth().padding(10.dp)) { Button(onClick = { yeniDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("＋ Yeni müşteri") } }
        }
    }

    if (yeniDialog) MusteriAdDialog("Yeni müşteri", "", { ad -> val id = depo.musteriEkle(ad); yeniDialog = false; onAc(id) }, { yeniDialog = false })
    adDegisecek?.let { m -> MusteriAdDialog("Müşteri adı", m.ad, { ad -> depo.musteriAdDegistir(m.id, ad); adDegisecek = null }, { adDegisecek = null }) }
    silinecek?.let { m ->
        AlertDialog(onDismissRequest = { silinecek = null }, title = { Text("Müşteri silinsin mi?") }, text = { Text("${m.ad} silinecek.") },
            confirmButton = { Button(onClick = { depo.musteriSil(m.id); silinecek = null }) { Text("Sil") } },
            dismissButton = { TextButton(onClick = { silinecek = null }) { Text("Vazgeç") } })
    }
    if (ayarDialog) AyarDialog(depo = depo, onKaydet = { depo.ayarKaydet(it); ayarDialog = false }, onIptal = { ayarDialog = false })
}

@Composable
fun ListeEkrani(depo: Depo, musteri: Musteri, onGeri: () -> Unit, onAc: (Long) -> Unit) {
    val ctx = LocalContext.current
    var yeniDialog by remember { mutableStateOf(false) }
    var ayarDialog by remember { mutableStateOf(false) }
    var silinecek by remember { mutableStateOf<Kalem?>(null) }
    val ayar = depo.ayar
    val kalemler = depo.kalemlerOf(musteri.id)
    val genelToplam = kalemler.sumOf { birimFiyat(hesapla(it), it.renk, ayar) * it.adet }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF1A365D)).padding(horizontal = 6.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onGeri) { Text("← Müşteriler", color = Color.White, fontSize = 13.sp) }
            Column(Modifier.weight(1f)) {
                Text(musteri.ad, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(ayar.firmaAdi.ifBlank { "Aydeniz Metal" }, color = Color(0xFFBEE3F8), fontSize = 11.sp)
            }
            TextButton(onClick = { ayarDialog = true }) { Text("⚙", color = Color(0xFFFBD38D), fontSize = 18.sp) }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            kalemler.forEach { k ->
                val h = hesapla(k); val fiyat = birimFiyat(h, k.renk, ayar) * k.adet
                Card(Modifier.fillMaxWidth().clickable { onAc(k.id) }, colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        KalemOnizleme(k, ayar, Modifier.size(96.dp)); Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${k.ad} • ${k.sistem.ad}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${k.renk.ad} • ${k.gen}×${k.yuk} mm • ${k.adet} adet", fontSize = 12.sp, color = Color(0xFF475569))
                            Text("${para(fiyat)} ₺", fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            TextButton(onClick = { depo.kalemKopyala(k.id) }) { Text("Kopyala", fontSize = 12.sp) }
                            TextButton(onClick = { silinecek = k }) { Text("Sil", fontSize = 12.sp, color = Color(0xFFDC2626)) }
                        }
                    }
                }
            }
        }
        Surface(shadowElevation = 8.dp, color = Color.White) {
            Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${musteri.ad} toplamı: ${para(genelToplam)} ₺ (${kalemler.size} kalem)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { yeniDialog = true }, modifier = Modifier.weight(1.25f)) { Text("＋ Yeni kalem") }
                    OutlinedButton(onClick = {
                        if (kalemler.isEmpty()) Toast.makeText(ctx, "Önce bir kalem ekleyin.", Toast.LENGTH_SHORT).show()
                        else pdfOlustur(ctx, musteri.ad, kalemler, ayar)?.let {
                            Toast.makeText(ctx, "PDF kaydedildi.", Toast.LENGTH_LONG).show(); paylas(ctx, it, "application/pdf")
                        }
                    }, modifier = Modifier.weight(0.85f)) { Text("PDF") }
                    OutlinedButton(onClick = {
                        if (kalemler.isEmpty()) Toast.makeText(ctx, "Önce bir kalem ekleyin.", Toast.LENGTH_SHORT).show()
                        else Toast.makeText(ctx, "JPG kaydedildi (${jpgOlustur(ctx, musteri.ad, kalemler, ayar)}).", Toast.LENGTH_LONG).show()
                    }, modifier = Modifier.weight(0.85f)) { Text("JPG") }
                    OutlinedButton(onClick = {
                        if (kalemler.isEmpty()) Toast.makeText(ctx, "Önce bir kalem ekleyin.", Toast.LENGTH_SHORT).show()
                        else Toast.makeText(ctx, "PNG kaydedildi (${pngOlustur(ctx, musteri.ad, kalemler, ayar)}).", Toast.LENGTH_LONG).show()
                    }, modifier = Modifier.weight(0.85f)) { Text("PNG") }
                }
            }
        }
    }
    if (yeniDialog) YeniKalemDialog({ s, g, y, r, a -> val k = yeniKalem(System.currentTimeMillis(), "Poz", s, g, y, r, a, musteri.id); depo.kalemEkle(k); yeniDialog = false; onAc(k.id) }, { yeniDialog = false })
    if (ayarDialog) AyarDialog(depo = depo, onKaydet = { depo.ayarKaydet(it); ayarDialog = false }, onIptal = { ayarDialog = false })
    silinecek?.let { k -> AlertDialog(onDismissRequest = { silinecek = null }, title = { Text("Kalem silinsin mi?") }, text = { Text("${k.ad} silinecek.") }, confirmButton = { Button(onClick = { depo.kalemSil(k.id); silinecek = null }) { Text("Sil") } }, dismissButton = { TextButton(onClick = { silinecek = null }) { Text("Vazgeç") } }) }
}

@Composable
fun AracChip(arac: Arac, solMentese: Boolean, modifier: Modifier, onTap: () -> Unit, onBasla: (Offset) -> Unit, onSurukle: (Offset) -> Unit, onBitir: () -> Unit, onIptal: () -> Unit) {
    var koord by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val tapSon by rememberUpdatedState(onTap); val baslaSon by rememberUpdatedState(onBasla); val surukleSon by rememberUpdatedState(onSurukle); val bitirSon by rememberUpdatedState(onBitir); val iptalSon by rememberUpdatedState(onIptal)
    Column(
        modifier = modifier.onGloballyPositioned { koord = it }.pointerInput(arac) { detectTapGestures(onTap = { tapSon() }) }
            .pointerInput(arac) { detectDragGestures(onDragStart = { o -> koord?.takeIf { it.isAttached }?.let { baslaSon(it.localToWindow(o)) } }, onDrag = { c, _ -> c.consume(); koord?.takeIf { it.isAttached }?.let { surukleSon(it.localToWindow(c.position)) } }, onDragEnd = { bitirSon() }, onDragCancel = { iptalSon() }) }
            .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp)).border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(8.dp)).padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AracSimge(arac, solMentese, Modifier.size(34.dp))
        Text(arac.kisa, fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip, color = Color(0xFF0F172A))
    }
}

@Composable
fun EditorEkrani(kalem: Kalem, ayar: Ayar, onDegis: (Kalem) -> Unit, onGeri: () -> Unit, onYeniPoz: (Sistem, Int, Int, Renk, Int) -> Unit) {
    val ctx = LocalContext.current
    var gecmis by remember(kalem.id) { mutableStateOf<List<Kalem>>(emptyList()) }
    var ileri by remember(kalem.id) { mutableStateOf<List<Kalem>>(emptyList()) }
    var secili by remember(kalem.id) { mutableStateOf<Int?>(null) }
    var hedef by remember { mutableStateOf<Int?>(null) }
    var hedefUstteMi by remember { mutableStateOf<Boolean?>(null) }
    var suruklenen by remember { mutableStateOf<Arac?>(null) }
    var surukPos by remember { mutableStateOf(Offset.Zero) }
    var cizimKoord by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var kokKoord by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var dialog by remember { mutableStateOf<String?>(null) }
    val kalemSon = rememberUpdatedState(kalem)

    val yaprakListe = yapraklar(kalem.kok, kalem.icAlan())
    val gecerliSecili: Int? = secili?.takeIf { id -> yaprakListe.any { it.id == id } } ?: yaprakListe.singleOrNull()?.id
    val seciliKutu = yaprakListe.firstOrNull { it.id == gecerliSecili }

    fun uygula(yeni: Kalem) { gecmis = (gecmis + kalemSon.value).takeLast(60); ileri = emptyList(); onDegis(yeni) }
    fun aracUygula(arac: Arac, id: Int, ustteMi: Boolean? = null) {
        val k = kalemSon.value
        when (arac) {
            Arac.DIKEY -> dikeyEsitBol(k.kok, k.icAlan(), id, enBuyukId(k.kok) + 1, Dolgu.SABIT)?.let { uygula(k.copy(kok = it)); secili = id } ?: Toast.makeText(ctx, "Küçük göz.", Toast.LENGTH_SHORT).show()
            Arac.YATAY -> {
                val kutu = yapraklar(k.kok, k.icAlan()).firstOrNull { it.id == id }
                if (kutu != null && kutu.dolgu.kapiMi() && !kutu.leaf.kapiKayitli) {
                    uygula(k.copy(kok = kapiKayitGuncelle(k.kok, id, kapiKayitli = true, kapiKayitOrani = kapiKayitOraniYerden(k.yuk), kapiUstDolgu = Dolgu.SABIT, kapiAltDolgu = Dolgu.PANEL))); secili = id
                } else bol(k.kok, k.icAlan(), id, false, enBuyukId(k.kok) + 1, Dolgu.SABIT)?.let { uygula(k.copy(kok = it)); secili = id } ?: Toast.makeText(ctx, "Küçük göz.", Toast.LENGTH_SHORT).show()
            }
            Arac.SIL -> kayitSil(k.kok, id)?.let { uygula(k.copy(kok = it)); secili = id } ?: Toast.makeText(ctx, "Kayıt yok.", Toast.LENGTH_SHORT).show()
            else -> arac.dolgu?.let { uygula(k.copy(kok = dolguAta(k.kok, id, it, ustteMi))); secili = id }
        }
    }
    fun gozBul(p: Offset): Int? {
        val k = kalemSon.value; val boy = cizimKoord?.size ?: return null
        val d = cizimDuzeni(boy.width.toFloat(), boy.height.toFloat(), k.gen, k.yuk, cizimKenar(boy.width.toFloat(), boy.height.toFloat()))
        return yaprakBul(k.kok, k.icAlan(), ((p.x - d.ox) / d.olcek).coerceIn(0f, k.gen.toFloat() - 0.1f), ((p.y - d.oy) / d.olcek).coerceIn(0f, k.yuk.toFloat() - 0.1f))
    }
    fun kapiBolgeBul(p: Offset, id: Int): Boolean? {
        val k = kalemSon.value; val boy = cizimKoord?.size ?: return null
        val d = cizimDuzeni(boy.width.toFloat(), boy.height.toFloat(), k.gen, k.yuk, cizimKenar(boy.width.toFloat(), boy.height.toFloat()))
        val kutu = yapraklar(k.kok, k.icAlan()).firstOrNull { it.id == id } ?: return null
        if (!kutu.dolgu.kapiMi() || !kutu.leaf.kapiKayitli) return null
        val t = d.oy + kutu.r.y * d.olcek; val b = d.oy + kutu.r.alt * d.olcek
        return p.y <= t + (b - t) * kutu.leaf.kapiKayitOrani
    }
    fun surukle(win: Offset) {
        surukPos = kokKoord?.takeIf { it.isAttached }?.windowToLocal(win) ?: win
        val local = cizimKoord?.takeIf { it.isAttached }?.windowToLocal(win)
        hedef = local?.let { gozBul(it) }
        hedefUstteMi = if (local != null && hedef != null) kapiBolgeBul(local, hedef!!) else null
    }

    val araclar = if (kalem.sistem == Sistem.SURME) listOf(Arac.DIKEY, Arac.YATAY, Arac.SIL, Arac.KAPI_SOL, Arac.KAPI_SAG, Arac.SABIT, Arac.SURME2, Arac.SURME3, Arac.SURME4, Arac.PANEL)
    else listOf(Arac.DIKEY, Arac.YATAY, Arac.SIL, Arac.KAPI_SOL, Arac.KAPI_SAG, Arac.SABIT, Arac.SOL, Arac.SAG, Arac.VASISTAS, Arac.SOL_CIFT, Arac.SAG_CIFT, Arac.PANEL)

    Box(Modifier.fillMaxSize().onGloballyPositioned { kokKoord = it }) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().background(Color(0xFF1A365D)).padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onGeri) { Text("← Liste", color = Color.White, fontSize = 13.sp) }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${kalem.ad} • ${kalem.sistem.ad} • ${kalem.renk.ad}", color = Color(0xFFBEE3F8), fontSize = 10.sp)
                    Button(onClick = { dialog = "yeniPoz" }, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp), modifier = Modifier.height(32.dp)) { Text("＋ Poz Ekle", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                }
                OutlinedButton(onClick = { gecmis.lastOrNull()?.let { ileri = ileri + kalemSon.value; gecmis = gecmis.dropLast(1); onDegis(it) } }, enabled = gecmis.isNotEmpty(), modifier = Modifier.height(30.dp)) { Text("↩", fontSize = 12.sp) }
                Spacer(Modifier.width(4.dp))
                OutlinedButton(onClick = { ileri.lastOrNull()?.let { gecmis = gecmis + kalemSon.value; ileri = ileri.dropLast(1); onDegis(it) } }, enabled = ileri.isNotEmpty(), modifier = Modifier.height(30.dp)) { Text("↪", fontSize = 12.sp) }
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFFF8FAFC)).padding(horizontal = 6.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                AdetKutusu(kalem.adet, Modifier.weight(1f)) { dialog = "adet" }
                Renk.entries.forEach { r -> RenkKutusu(r, r == kalem.renk, Modifier.weight(1f)) { if (r != kalemSon.value.renk) uygula(kalemSon.value.copy(renk = r)) } }
            }
            Surface(shadowElevation = 4.dp, color = Color.White) {
                Column(Modifier.fillMaxWidth().padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    araclar.chunked(5).forEach { satir ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            satir.forEach { a ->
                                AracChip(a, ayar.solMentese, Modifier.weight(1f),
                                    onTap = { gecerliSecili?.let { aracUygula(a, it) } ?: Toast.makeText(ctx, "Göze dokunun.", Toast.LENGTH_SHORT).show() },
                                    onBasla = { suruklenen = a; surukle(it) }, onSurukle = { surukle(it) },
                                    onBitir = { val aa = suruklenen; val hh = hedef; if (aa != null && hh != null) aracUygula(aa, hh, hedefUstteMi); suruklenen = null; hedef = null; hedefUstteMi = null },
                                    onIptal = { suruklenen = null; hedef = null; hedefUstteMi = null })
                            }
                            repeat(5 - satir.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            if (seciliKutu != null && seciliKutu.dolgu.kapiMi()) {
                val leaf = seciliKutu.leaf
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SecimChip(if (leaf.kapiKayitli) "Kayıt Var" else "+ Kayıt At", leaf.kapiKayitli) {
                        uygula(kalemSon.value.copy(kok = kapiKayitGuncelle(kalemSon.value.kok, seciliKutu.id, kapiKayitli = true, kapiKayitOrani = if (leaf.kapiKayitli) leaf.kapiKayitOrani else kapiKayitOraniYerden(kalemSon.value.yuk))))
                    }
                    if (leaf.kapiKayitli) {
                        SecimChip("Kayıt Yük. ✎", false) { dialog = "kapiKayitOran" }
                        SecimChip("Kaydı Kaldır", false) { uygula(kalemSon.value.copy(kok = kapiKayitGuncelle(kalemSon.value.kok, seciliKutu.id, kapiKayitli = false))) }
                    }
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Canvas(Modifier.fillMaxSize().onGloballyPositioned { cizimKoord = it }.pointerInput(kalem.id, kalem.gen, kalem.yuk, kalem.kok) {
                    detectTapGestures { p -> gozBul(p)?.let { secili = it } }
                }) {
                    val d = cizimDuzeni(size.width, size.height, kalem.gen, kalem.yuk, cizimKenar(size.width, size.height))
                    cizPencere(kalem, d, CizimSecenek(true, true, gecerliSecili, hedef, ayar.solMentese, true, hedefUstteMi))
                }
            }
            val h = hesapla(kalem); val bf = birimFiyat(h, kalem.renk, ayar)
            Surface(color = Color.White, shadowElevation = 6.dp) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text("Birim ${para(bf)} ₺ • ${kalem.adet} adet = ${para(bf * kalem.adet)} ₺", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                }
            }
        }
        suruklenen?.let { a ->
            Box(Modifier.offset { IntOffset(surukPos.x.roundToInt() - 70, surukPos.y.roundToInt() - 150) }.background(Color(0xFF1E40AF), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(a.ad, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }

    when (dialog) {
        "yeniPoz" -> YeniKalemDialog({ s, g, y, r, ad -> dialog = null; onYeniPoz(s, g, y, r, ad) }, { dialog = null }, kalemSon.value.sistem, kalemSon.value.renk)
        "adet" -> SayiDialog("Adet", kalem.adet, "Üretim adedi", { uygula(kalemSon.value.copy(adet = it.coerceIn(1, 999))); dialog = null }, { dialog = null })
        "kapiKayitOran" -> {
            val kutu = seciliKutu
            if (kutu == null) dialog = null
            else {
                val ilkYerden = ((1f - kutu.leaf.kapiKayitOrani) * kutu.r.h).roundToInt().coerceIn(150, (kutu.r.h - 150).coerceAtLeast(150))
                SayiDialog("Kapı kayıt yerden yüksekliği (mm)", ilkYerden, "Örn: 900 veya 1900 mm", { v ->
                    uygula(kalemSon.value.copy(kok = kapiKayitGuncelle(kalemSon.value.kok, kutu.id, kapiKayitli = true, kapiKayitOrani = kapiKayitOraniYerden(kutu.r.h, v))))
                    dialog = null
                }, { dialog = null })
            }
        }
    }
}

// ===================================================================================
// RAPOR (PDF, JPG, PNG) — SOL ÜST KÖŞEDE LOGO + FİRMA BİLGİLERİ
// ===================================================================================

private const val SAYFA_W = 595
private const val SAYFA_H = 842
private const val SAYFA_SUTUN = 2
private const val SAYFA_SATIR = 4
private const val SAYFA_KALEM = SAYFA_SUTUN * SAYFA_SATIR

private fun pencereBitmap(k: Kalem, ayar: Ayar, w: Int, h: Int): Bitmap {
    val ib = ImageBitmap(w, h)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, androidx.compose.ui.graphics.Canvas(ib), Size(w.toFloat(), h.toFloat())) {
        drawRect(Color.White)
        cizPencere(k, cizimDuzeni(size.width, size.height, k.gen, k.yuk, cizimKenar(size.width, size.height)), CizimSecenek(true, true, null, null, ayar.solMentese))
    }
    return ib.asAndroidBitmap()
}

private fun raporSayfalari(musteri: String, kalemler: List<Kalem>, ayar: Ayar): List<(AndroidCanvas) -> Unit> {
    val sayfaSayisi = maxOf(1, (kalemler.size + SAYFA_KALEM - 1) / SAYFA_KALEM)
    val genelToplam = kalemler.sumOf { birimFiyat(hesapla(it), it.renk, ayar) * it.adet }
    val tarih = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale("tr", "TR")).format(java.util.Date())
    val marjX = 20f; val gridTop = 62f; val altAlan = 36f; val boslukX = 8f; val boslukY = 8f
    val kartW = (SAYFA_W - 2f * marjX - (SAYFA_SUTUN - 1) * boslukX) / SAYFA_SUTUN
    val kartH = (SAYFA_H - gridTop - altAlan - (SAYFA_SATIR - 1) * boslukY) / SAYFA_SATIR
    val firma = ayar.firmaAdi.ifBlank { "Aydeniz Metal" }
    val altFirma = listOfNotNull(ayar.telefon.takeIf { it.isNotBlank() }, ayar.adres.takeIf { it.isNotBlank() }).joinToString(" • ")

    return (0 until sayfaSayisi).map { sayfa ->
        { c: AndroidCanvas ->
            c.drawColor(AndroidColor.WHITE)
            val baslik = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.rgb(26, 54, 93); textSize = 13f; typeface = android.graphics.Typeface.DEFAULT_BOLD }
            val metin = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.rgb(30, 41, 59); textSize = 8.2f }
            val kalin = AndroidPaint(metin).apply { typeface = android.graphics.Typeface.DEFAULT_BOLD }
            val sag = AndroidPaint(metin).apply { textAlign = AndroidPaint.Align.RIGHT }
            val cerceve = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.rgb(203, 213, 225); style = AndroidPaint.Style.STROKE; strokeWidth = 0.9f }
            val resim = AndroidPaint(AndroidPaint.FILTER_BITMAP_FLAG)

            // Sol üst köşede logo (en/boy oranı korunarak)
            var textX = marjX
            decodeLogoBitmap(ayar.logoYolu, 320)?.let { logo ->
                val ratio = logo.width.toFloat() / logo.height.coerceAtLeast(1).toFloat()
                val logoH = 36f
                val logoW = (logoH * ratio).coerceIn(20f, 76f)
                c.drawBitmap(logo, null, RectF(marjX, 12f, marjX + logoW, 12f + logoH), resim)
                logo.recycle()
                textX = marjX + logoW + 10f
            }
            c.drawText("$firma • ${musteri.ifBlank { "-" }}", textX, 26f, baslik)
            if (altFirma.isNotBlank()) c.drawText(altFirma, textX, 40f, metin)
            c.drawText(tarih, SAYFA_W - marjX, 26f, sag)

            for (j in 0 until SAYFA_KALEM) {
                val idx = sayfa * SAYFA_KALEM + j
                if (idx >= kalemler.size) break
                val k = kalemler[idx]; val h = hesapla(k)
                val x0 = marjX + (j % SAYFA_SUTUN) * (kartW + boslukX)
                val y0 = gridTop + (j / SAYFA_SUTUN) * (kartH + boslukY)
                c.drawRoundRect(RectF(x0, y0, x0 + kartW, y0 + kartH), 4f, 4f, cerceve)
                val cizimW = kartW * 0.54f
                val bmp = pencereBitmap(k, ayar, 320, 320)
                c.drawBitmap(bmp, null, RectF(x0 + 5f, y0 + 6f, x0 + 5f + cizimW, y0 + kartH - 6f), resim)
                bmp.recycle()
                val tx = x0 + 10f + cizimW; var ty = y0 + 20f
                c.drawText("${k.ad} • ${k.sistem.ad}".take(28), tx, ty, kalin); ty += 16f
                c.drawText("Renk: ${k.renk.ad}", tx, ty, metin); ty += 15f
                c.drawText("Cam alanı: ${fmt(h.cam)} m²", tx, ty, metin); ty += 15f
                c.drawText("Ölçü: ${k.gen}×${k.yuk} mm", tx, ty, metin); ty += 15f
                c.drawText("Adet: ${k.adet}", tx, ty, kalin)
            }

            val altY = (SAYFA_H - 14).toFloat()
            if (sayfa == sayfaSayisi - 1) {
                val toplamBoya = AndroidPaint(baslik).apply { textSize = 10.5f; textAlign = AndroidPaint.Align.RIGHT }
                c.drawText("GENEL TOPLAM: ${para(genelToplam)} TL", SAYFA_W - marjX, altY - 14f, toplamBoya)
            }
            c.drawText("Sayfa ${sayfa + 1}/$sayfaSayisi", SAYFA_W - marjX, altY, sag)
        }
    }
}

private fun guvenliAd(s: String): String =
    s.replace(Regex("[^A-Za-z0-9ğüşıöçĞÜŞİÖÇ_-]+"), "_").trim('_').ifBlank { "Musteri" }

private fun disaAktar(ctx: Context, ad: String, mime: String, klasor: String, yaz: (java.io.OutputStream) -> Unit): Uri? {
    val resolver = ctx.contentResolver
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resim = mime.startsWith("image")
        val degerler = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, ad)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, if (resim) "Pictures/$klasor" else "Download/$klasor")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val koleksiyon = if (resim) MediaStore.Images.Media.EXTERNAL_CONTENT_URI else MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val uri = resolver.insert(koleksiyon, degerler) ?: return null
        return try {
            resolver.openOutputStream(uri)?.use { yaz(it) } ?: run { resolver.delete(uri, null, null); return null }
            degerler.clear(); degerler.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, degerler, null, null)
            uri
        } catch (_: Exception) { resolver.delete(uri, null, null); null }
    } else {
        val f = File(ctx.getExternalFilesDir(null) ?: return null, ad)
        return try { f.outputStream().use { yaz(it) }; Uri.fromFile(f) } catch (_: Exception) { null }
    }
}

fun pdfOlustur(ctx: Context, musteri: String, kalemler: List<Kalem>, ayar: Ayar): Uri? {
    val doc = PdfDocument()
    return try {
        raporSayfalari(musteri, kalemler, ayar).forEachIndexed { i, ciz ->
            val sayfa = doc.startPage(PdfDocument.PageInfo.Builder(SAYFA_W, SAYFA_H, i + 1).create())
            ciz(sayfa.canvas); doc.finishPage(sayfa)
        }
        val klasor = guvenliAd(ayar.firmaAdi.ifBlank { "Aydeniz_Metal" })
        disaAktar(ctx, "${klasor}_${guvenliAd(musteri)}_${System.currentTimeMillis()}.pdf", "application/pdf", klasor) { doc.writeTo(it) }
    } catch (_: Exception) { null } finally { doc.close() }
}

fun resimOlustur(ctx: Context, musteri: String, kalemler: List<Kalem>, ayar: Ayar, png: Boolean): Int {
    var kaydedilen = 0
    val klasor = guvenliAd(ayar.firmaAdi.ifBlank { "Aydeniz_Metal" })
    val taban = "${klasor}_${guvenliAd(musteri)}_${System.currentTimeMillis()}"
    val uzanti = if (png) ".png" else ".jpg"
    val mime = if (png) "image/png" else "image/jpeg"
    val format = if (png) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
    raporSayfalari(musteri, kalemler, ayar).forEachIndexed { i, ciz ->
        val bmp = Bitmap.createBitmap(SAYFA_W * 2, SAYFA_H * 2, Bitmap.Config.ARGB_8888)
        AndroidCanvas(bmp).apply { scale(2f, 2f); ciz(this) }
        val uri = disaAktar(ctx, "$taban${i + 1}$uzanti", mime, klasor) { bmp.compress(format, 92, it) }
        if (uri != null) kaydedilen++
        bmp.recycle()
    }
    return kaydedilen
}

fun jpgOlustur(ctx: Context, musteri: String, kalemler: List<Kalem>, ayar: Ayar): Int = resimOlustur(ctx, musteri, kalemler, ayar, false)
fun pngOlustur(ctx: Context, musteri: String, kalemler: List<Kalem>, ayar: Ayar): Int = resimOlustur(ctx, musteri, kalemler, ayar, true)

fun paylas(ctx: Context, uri: Uri, mime: String) {
    if (uri.scheme != "content") return
    runCatching {
        val i = Intent(Intent.ACTION_SEND).apply {
            type = mime; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(i, "Paylaş").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
