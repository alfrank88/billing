package com.alijaya.billing.domain

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.alijaya.billing.data.local.CustomerEntity
import com.alijaya.billing.data.local.PackageEntity
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong
import kotlin.random.Random

data class ComputedInvoiceMeta(
    val finalAmount: Long,
    val note: String,
    val usedPromo: Boolean,
    val promoCyclesUsedAfter: Int
)

object BillingEngine {

    private val numberLocale = Locale.US
    private val safeChars = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

    fun formatRupiah(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(numberLocale)
        return "Rp ${nf.format(amount)}"
    }

    fun formatRupiahShort(amount: Long): String {
        return when {
            amount >= 1_000_000_000L -> String.format(Locale.US, "Rp %.1fB", amount / 1_000_000_000.0)
            amount >= 1_000_000L -> String.format(Locale.US, "Rp %.1fM", amount / 1_000_000.0)
            else -> formatRupiah(amount)
        }
    }

    fun nowTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return sdf.format(Date())
    }

    fun todayDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun currentMonthYear(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return (cal.get(Calendar.MONTH) + 1) to cal.get(Calendar.YEAR)
    }

    fun monthLabel(month: Int, year: Int): String {
        val names = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        val idx = (month - 1).coerceIn(0, 11)
        return "${names[idx]} $year"
    }

    /**
     * Exact port of services/billingService.js promo + first-invoice prorata + VAT/PPN + USO logic.
     */
    fun computeInvoiceAmountAndMeta(
        customer: CustomerEntity,
        pkg: PackageEntity,
        existingInvoicesCount: Int,
        periodMonth: Int,
        periodYear: Int
    ): ComputedInvoiceMeta {
        var amount = pkg.price.toDouble()
        val notes = mutableListOf<String>()
        var usedPromo = false
        var nextPromoCycles = customer.promoCyclesUsed

        if (pkg.promoPrice != null && pkg.promoPrice > 0 && pkg.promoCycles > 0 && customer.promoCyclesUsed < pkg.promoCycles) {
            amount = pkg.promoPrice.toDouble()
            nextPromoCycles = customer.promoCyclesUsed + 1
            usedPromo = true
            notes.add("AUTO: Promo Price Cycle $nextPromoCycles/${pkg.promoCycles}")
        }

        val parsedInstall = parseYearMonthDay(customer.installDate)
        if (pkg.prorateFirstInvoice && existingInvoicesCount == 0 && parsedInstall != null) {
            val (instYear, instMonth, instDay) = parsedInstall
            if (instYear == periodYear && instMonth == periodMonth) {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, periodYear)
                    set(Calendar.MONTH, periodMonth - 1)
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val billableDays = min(daysInMonth, max(1, daysInMonth - instDay + 1))
                if (billableDays in 1 until daysInMonth) {
                    amount = (amount * billableDays / daysInMonth.toDouble()).roundToLong().toDouble()
                    notes.add("AUTO: Prorated $billableDays/$daysInMonth days (installed ${customer.installDate})")
                }
            }
        }

        val baseAmount = amount.roundToLong()
        var taxTotal = 0L
        if (pkg.usePpn && pkg.ppnPercentage > 0) {
            val ppn = (baseAmount * pkg.ppnPercentage / 100.0).roundToLong()
            taxTotal += ppn
            notes.add("VAT ${pkg.ppnPercentage}%")
        }
        if (pkg.useUso && pkg.usoPercentage > 0) {
            val uso = (baseAmount * pkg.usoPercentage / 100.0).roundToLong()
            taxTotal += uso
            notes.add("USO ${pkg.usoPercentage}%")
        }

        return ComputedInvoiceMeta(
            finalAmount = baseAmount + taxTotal,
            note = notes.joinToString(" | "),
            usedPromo = usedPromo,
            promoCyclesUsedAfter = nextPromoCycles
        )
    }

    private fun parseYearMonthDay(dateStr: String): Triple<Int, Int, Int>? {
        val parts = dateStr.trim().split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        return Triple(y, m, d)
    }

    fun generateVoucherCodes(count: Int, prefix: String, loginMode: String): List<Pair<String, String>> {
        val cleanPrefix = prefix.trim().uppercase().take(4).ifEmpty { "VC" }
        val results = mutableListOf<Pair<String, String>>()
        val used = HashSet<String>()
        repeat(count.coerceIn(1, 200)) {
            var code: String
            do {
                val suffix = (1..5).map { safeChars[Random.nextInt(safeChars.length)] }.joinToString("")
                code = "$cleanPrefix$suffix"
            } while (!used.add(code))
            val password = if (loginMode == "member") {
                (1..6).map { safeChars[Random.nextInt(safeChars.length)] }.joinToString("")
            } else {
                code
            }
            results.add(code to password)
        }
        return results
    }

    fun buildQrisPayload(invoiceNo: String, totalAmount: Long, merchantName: String): String {
        val cleanMerchant = merchantName.uppercase().replace("[^A-Z0-9 ]".toRegex(), "").take(24)
        return "00020101021226580016ID.CO.ALINET.WWW01189360091100000123450215$invoiceNo" +
            "5204481453033605406${totalAmount}5802ID5914$cleanMerchant" +
            "6005BATAM62180114$invoiceNo" + "6304ALJY"
    }

    fun generateQrBitmap(payload: String, sizePx: Int = 512): ImageBitmap? {
        return try {
            val hints = mapOf(EncodeHintType.MARGIN to 1)
            val bitMatrix = MultiFormatWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE
                }
            }
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
            bitmap.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}
