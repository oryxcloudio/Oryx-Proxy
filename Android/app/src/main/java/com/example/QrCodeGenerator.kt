package com.example

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.example.ui.theme.LocalCosmicPalette
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object QrCodeGenerator {
    private data class Spec(val totalDc: Int, val ecPerBlock: Int, val nb1: Int, val dc1: Int, val nb2: Int, val dc2: Int, val aligns: IntArray)
    private val SPECS = arrayOf(
        Spec(19, 7, 1, 19, 0, 0, intArrayOf()),
        Spec(34, 10, 1, 34, 0, 0, intArrayOf(6, 18)),
        Spec(55, 15, 1, 55, 0, 0, intArrayOf(6, 22)),
        Spec(80, 20, 1, 80, 0, 0, intArrayOf(6, 26)),
        Spec(108, 26, 1, 108, 0, 0, intArrayOf(6, 30)),
        Spec(136, 18, 2, 68, 0, 0, intArrayOf(6, 34)),
        Spec(156, 20, 2, 78, 0, 0, intArrayOf(6, 22, 38)),
        Spec(194, 24, 2, 97, 0, 0, intArrayOf(6, 24, 42)),
        Spec(232, 30, 2, 116, 0, 0, intArrayOf(6, 26, 46)),
        Spec(274, 18, 2, 68, 2, 69, intArrayOf(6, 28, 50))
    )
    private val VERSION_INFO = mapOf(7 to 0x07C94, 8 to 0x085BC, 9 to 0x09A99, 10 to 0x0A4D3)

    private fun gfMul(aIn: Int, bIn: Int): Int {
        var a = aIn; var b = bIn; var res = 0
        while (b > 0) {
            if ((b and 1) != 0) res = res xor a
            a = a shl 1
            if ((a and 0x100) != 0) a = a xor 0x11D
            b = b ushr 1
        }
        return res
    }
    private fun rsGenerator(degree: Int): IntArray {
        var poly = intArrayOf(1); var root = 1
        repeat(degree) {
            val nxt = IntArray(poly.size + 1)
            for (i in poly.indices) { nxt[i] = nxt[i] xor poly[i]; nxt[i + 1] = nxt[i + 1] xor gfMul(poly[i], root) }
            poly = nxt; root = gfMul(root, 2)
        }
        return poly
    }
    private fun rsRemainder(data: IntArray, degree: Int): IntArray {
        val gen = rsGenerator(degree); val rem = IntArray(degree)
        for (b in data) {
            val factor = b xor rem[0]
            for (i in 0 until degree - 1) rem[i] = rem[i + 1]
            rem[degree - 1] = 0
            if (factor != 0) for (i in 0 until degree) rem[i] = rem[i] xor gfMul(gen[i + 1], factor)
        }
        return rem
    }

    fun encode(text: String): Array<BooleanArray> {
        var raw = text.toByteArray(Charsets.UTF_8)
        var ver = 10
        for (v in 1..10) {
            val cap = SPECS[v - 1].totalDc
            val hdr = 4 + if (v <= 9) 8 else 16
            if (hdr + raw.size * 8 <= cap * 8) { ver = v; break }
        }
        if (raw.size > 270) raw = raw.copyOf(270)
        val spec = SPECS[ver - 1]
        val bits = ArrayList<Int>(spec.totalDc * 8)
        fun push(value: Int, len: Int) { for (i in len - 1 downTo 0) bits.add((value ushr i) and 1) }
        push(0b0100, 4); push(raw.size, if (ver <= 9) 8 else 16)
        for (b in raw) push(b.toInt() and 0xFF, 8)
        push(0, min(4, max(0, spec.totalDc * 8 - bits.size)))
        while (bits.size % 8 != 0) bits.add(0)

        val dataCw = ArrayList<Int>(spec.totalDc)
        var i = 0
        while (i < bits.size) { var v = 0; for (j in 0 until 8) v = (v shl 1) or bits[i + j]; dataCw.add(v); i += 8 }
        val pad = intArrayOf(0xEC, 0x11); var pi = 0
        while (dataCw.size < spec.totalDc) { dataCw.add(pad[pi and 1]); pi++ }

        val blocks = ArrayList<IntArray>(); val ecs = ArrayList<IntArray>(); var pos = 0
        repeat(spec.nb1) { val blk = IntArray(spec.dc1) { dataCw[pos + it] }; pos += spec.dc1; blocks.add(blk); ecs.add(rsRemainder(blk, spec.ecPerBlock)) }
        repeat(spec.nb2) { val blk = IntArray(spec.dc2) { dataCw[pos + it] }; pos += spec.dc2; blocks.add(blk); ecs.add(rsRemainder(blk, spec.ecPerBlock)) }

        val finalCw = ArrayList<Int>()
        for (c in 0 until blocks.maxOf { it.size }) for (b in blocks) if (c < b.size) finalCw.add(b[c])
        for (c in 0 until spec.ecPerBlock) for (e in ecs) finalCw.add(e[c])

        val size = ver * 4 + 17
        val mat = Array(size) { BooleanArray(size) }
        val func = Array(size) { BooleanArray(size) }
        fun setFunc(r: Int, c: Int, dark: Boolean) { if (r in 0 until size && c in 0 until size) { mat[r][c] = dark; func[r][c] = true } }

        for ((fr, fc) in arrayOf(0 to 0, 0 to (size - 7), (size - 7) to 0)) {
            for (dr in -1..7) for (dc in -1..7) {
                val dark = (dr in 0..6 && dc in 0..6) && (dr == 0 || dr == 6 || dc == 0 || dc == 6 || (dr in 2..4 && dc in 2..4))
                setFunc(fr + dr, fc + dc, dark)
            }
        }
        for (k in 8 until size - 8) { setFunc(6, k, k % 2 == 0); setFunc(k, 6, k % 2 == 0) }
        val aligns = spec.aligns
        for (r0 in aligns) for (c0 in aligns) {
            if ((r0 == 6 && c0 == 6) || (r0 == 6 && c0 == aligns.last()) || (r0 == aligns.last() && c0 == 6)) continue
            for (dr in -2..2) for (dc in -2..2) setFunc(r0 + dr, c0 + dc, max(abs(dr), abs(dc)) != 1)
        }
        for (k in 0..8) if (k != 6) { setFunc(8, k, false); setFunc(k, 8, false) }
        for (k in 0..7) { setFunc(8, size - 1 - k, false); setFunc(size - 1 - k, 8, false) }
        setFunc(size - 8, 8, true)

        if (ver >= 7) {
            val vi = VERSION_INFO[ver] ?: 0
            for (k in 0 until 18) {
                val bit = ((vi ushr k) and 1) == 1
                val a = size - 11 + (k % 3); val b = k / 3
                setFunc(a, b, bit); setFunc(b, a, bit)
            }
        }

        var bitIdx = 0; val totalBits = finalCw.size * 8; var up = true; var col = size - 1
        while (col > 0) {
            if (col == 6) col--
            val rows = if (up) (size - 1 downTo 0) else (0 until size)
            for (r in rows) for (c in intArrayOf(col, col - 1)) {
                if (!func[r][c]) {
                    var dark = false
                    if (bitIdx < totalBits) { dark = ((finalCw[bitIdx ushr 3] ushr (7 - (bitIdx and 7))) and 1) == 1; bitIdx++ }
                    if ((r + c) % 2 == 0) dark = !dark
                    mat[r][c] = dark
                }
            }
            col -= 2; up = !up
        }

        val fmt = 0x77C4
        for (k in 0 until 6) mat[8][k] = ((fmt ushr (14 - k)) and 1) == 1
        mat[8][7] = ((fmt ushr 8) and 1) == 1; mat[8][8] = ((fmt ushr 7) and 1) == 1; mat[7][8] = ((fmt ushr 6) and 1) == 1
        for (k in 0 until 6) mat[5 - k][8] = ((fmt ushr (5 - k)) and 1) == 1
        for (k in 0 until 7) mat[size - 1 - k][8] = ((fmt ushr (14 - k)) and 1) == 1
        for (k in 0 until 8) mat[8][size - 8 + k] = ((fmt ushr (7 - k)) and 1) == 1
        return mat
    }

    fun renderShareCardBitmap(proxy: ProxyItem): Bitmap {
        val w = 720; val h = 920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint().apply { color = 0xFF040B16.toInt() })
        canvas.drawRoundRect(RectF(24f, 24f, w - 24f, h - 24f), 42f, 42f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF27C8FF.toInt(); style = Paint.Style.STROKE; strokeWidth = 6f
        })
        canvas.drawText("Oryx Proxy", w / 2f, 118f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF27C8FF.toInt(); textSize = 54f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); textAlign = Paint.Align.CENTER
        })
        val pingStr = if (proxy.isAlive && proxy.ping > 0) "${proxy.ping} ms • ONLINE" else "MTPROTO PROXY"
        canvas.drawText(pingStr, w / 2f, 168f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFCFEFFF.toInt(); textSize = 28f; textAlign = Paint.Align.CENTER })
        val qrSize = 480f; val qrLeft = (w - qrSize) / 2f; val qrTop = 215f
        canvas.drawRoundRect(RectF(qrLeft, qrTop, qrLeft + qrSize, qrTop + qrSize), 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        val mat = encode(proxy.link); val modules = mat.size; val quiet = 4; val cell = qrSize / (modules + quiet * 2)
        val darkPaint = Paint().apply { color = 0xFF040B16.toInt() }
        for (r in 0 until modules) for (c in 0 until modules) if (mat[r][c]) {
            val x = qrLeft + (c + quiet) * cell; val y = qrTop + (r + quiet) * cell
            canvas.drawRect(x, y, x + cell + 0.5f, y + cell + 0.5f, darkPaint)
        }
        canvas.drawText("${proxy.server}:${proxy.port}", w / 2f, 760f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF94A3B8.toInt(); textSize = 24f; typeface = Typeface.MONOSPACE; textAlign = Paint.Align.CENTER
        })
        canvas.drawText("t.me/Oryxpln  •  @OryxCloud", w / 2f, 835f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF19E6D2.toInt(); textSize = 26f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); textAlign = Paint.Align.CENTER
        })
        return bmp
    }

    fun shareProxyCard(context: Context, proxy: ProxyItem) {
        try {
            val bmp = renderShareCardBitmap(proxy)
            val cacheDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val outFile = File(cacheDir, "oryx_proxy_${proxy.id}.png")
            FileOutputStream(outFile).use { bmp.compress(Bitmap.CompressFormat.PNG, 95, it) }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "Oryx Proxy (${proxy.ping} ms)\n${proxy.link}\n@Oryxpln")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Oryx Proxy Card"))
        } catch (_: Exception) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Oryx Proxy (${proxy.ping} ms)\n${proxy.link}\n@Oryxpln")
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share Proxy"))
        }
    }
}

@Composable
fun ProxyQrDialog(proxy: ProxyItem, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val accent = LocalCosmicPalette.current
    val matrix = remember(proxy.link) { QrCodeGenerator.encode(proxy.link) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF071324),
            border = BorderStroke(1.5.dp, accent.primary.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Oryx Proxy QR", fontSize = 18.sp, fontWeight = FontWeight.Black, color = accent.primary)
                Box(modifier = Modifier.size(230.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(12.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val n = matrix.size; val cell = size.width / n
                        for (r in 0 until n) for (c in 0 until n) if (matrix[r][c]) {
                            drawRect(Color(0xFF040B16), Offset(c * cell, r * cell), Size(cell + 0.6f, cell + 0.6f))
                        }
                    }
                }
                Text("${proxy.server}:${proxy.port}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFFCFEFFF), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { QrCodeGenerator.shareProxyCard(context, proxy) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, accent.secondary.copy(alpha = 0.6f))) {
                        Text("Share Card", color = accent.secondary, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = accent.primary)) {
                        Text("Close", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
