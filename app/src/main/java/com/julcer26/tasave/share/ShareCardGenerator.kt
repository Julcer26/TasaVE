package com.julcer26.tasave.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.julcer26.tasave.R
import com.julcer26.tasave.ui.VeNumberFormat
import com.julcer26.tasave.ultra.CartItem
import com.julcer26.tasave.ultra.CartSummary
import com.julcer26.tasave.ultra.PaymentMethodProfile
import com.julcer26.tasave.ultra.PaymentMethodType
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object ShareCardGenerator {

    const val WEB_URL = "https://tasave.net"
    const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.julcer26.tasave"
    const val CUSTOM_BRAND_LOGO_FILENAME = "custom_brand_logo.png"

    fun buildDownloadLinksBlock(): String = buildString {
        appendLine("Descarga Tasa VE:")
        appendLine("Web: $WEB_URL")
        append("Google Play: $PLAY_STORE_URL")
    }

    fun getCustomBrandLogoFile(context: Context): File? {
        val file = File(context.filesDir, CUSTOM_BRAND_LOGO_FILENAME)
        return if (file.exists() && file.length() > 0L) file else null
    }

    fun deleteCustomBrandLogo(context: Context): Boolean {
        val file = File(context.filesDir, CUSTOM_BRAND_LOGO_FILENAME)
        return !file.exists() || file.delete()
    }

    fun importCustomBrandLogo(context: Context, uri: Uri): Boolean {
        return runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return false

            var sampleSize = 1
            while ((srcW / sampleSize) > 1024 && (srcH / sampleSize) > 1024) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return false

            val normalized = cropAndScaleSquareBitmap(decoded, targetSize = 512)
            if (normalized !== decoded) {
                decoded.recycle()
            }

            val outFile = File(context.filesDir, CUSTOM_BRAND_LOGO_FILENAME)
            FileOutputStream(outFile).use { fos ->
                normalized.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            normalized.recycle()
            outFile.exists() && outFile.length() > 0L
        }.getOrDefault(false)
    }

    internal fun cropAndScaleSquareBitmap(source: Bitmap, targetSize: Int = 512): Bitmap {
        val size = minOf(source.width, source.height).coerceAtLeast(1)
        val x = ((source.width - size) / 2).coerceAtLeast(0)
        val y = ((source.height - size) / 2).coerceAtLeast(0)
        val cropped = if (source.width == source.height) {
            source
        } else {
            Bitmap.createBitmap(source, x, y, size, size)
        }
        if (cropped.width == targetSize && cropped.height == targetSize) {
            return cropped
        }
        val scaled = Bitmap.createScaledBitmap(cropped, targetSize, targetSize, true)
        if (cropped !== source && cropped !== scaled) {
            cropped.recycle()
        }
        return scaled
    }

    internal fun extractBrandInitials(brandName: String): String {
        val parts = brandName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "TV"
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
            else -> "${parts[0].first()}${parts[1].first()}".uppercase(Locale.getDefault())
        }
    }

    fun shareCalculationCard(
        context: Context,
        isDark: Boolean,
        inputLabel: String,
        inputDisplay: String,
        outputLabel: String,
        outputDisplay: String,
        rateLabel: String,
        rateDisplay: String,
        updatedAt: String?,
        modifierText: String?,
        adjustedTotalText: String?,
        equivalences: List<Pair<String, String>>,
        isTomorrowBcv: Boolean
    ) {
        com.julcer26.tasave.analytics.AnalyticsTracker.logShareCard(context, "calculation", false)
        runCatching {
            val width = 1080
            val hasModifier = !modifierText.isNullOrBlank() && !adjustedTotalText.isNullOrBlank()
            val modHeight = if (hasModifier) 168 else 0
            val eqHeight = if (equivalences.isNotEmpty()) 96 + equivalences.size * 66 else 0
            val height = 804 + modHeight + eqHeight

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val bgTop = if (isDark) Color.parseColor("#0A0A0D") else Color.parseColor("#F8FAFC")
            val bgBottom = if (isDark) Color.parseColor("#13151B") else Color.parseColor("#E2E8F0")
            val cardBg = if (isDark) Color.parseColor("#181920") else Color.WHITE
            val subCardBg = if (isDark) Color.parseColor("#21232C") else Color.parseColor("#F1F5F9")
            val textPrimary = if (isDark) Color.WHITE else Color.parseColor("#0F172A")
            val textSecondary = if (isDark) Color.parseColor("#94A3B8") else Color.parseColor("#475569")
            val emerald = Color.parseColor("#10B981")
            val emeraldLight = if (isDark) Color.parseColor("#34D399") else Color.parseColor("#047857")
            val amber = Color.parseColor("#F59E0B")

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, 0f, height.toFloat(), bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            // Outer Container Card
            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBg }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDark) Color.parseColor("#2634D399") else Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            val outerRect = RectF(56f, 56f, width - 56f, height - 56f)
            canvas.drawRoundRect(outerRect, 48f, 48f, cardPaint)
            canvas.drawRoundRect(outerRect, 48f, 48f, borderPaint)

            // Prominent Centered Brand Header + Status Pill + Rate Subtitle
            val badgeLabel = if (isTomorrowBcv) "PRÓXIMA BCV" else "CONVERSIÓN EN VIVO"
            val rateLine = "$rateLabel: $rateDisplay" + (updatedAt?.let { " • $it" } ?: "")
            drawCenteredBrandHeader(
                context = context,
                canvas = canvas,
                width = width,
                isDark = isDark,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                pillText = badgeLabel,
                pillTextColor = if (isTomorrowBcv) amber else emeraldLight,
                pillBgColor = if (isTomorrowBcv) Color.parseColor("#2EF59E0B") else Color.parseColor("#2410B981"),
                subtitle = rateLine
            )

            // Input / Output Box
            val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = subCardBg }
            val boxRect = RectF(104f, 326f, width - 104f, 640f)
            canvas.drawRoundRect(boxRect, 34f, 34f, innerPaint)

            val smallLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondary
                textSize = 26f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val valueBigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 54f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val outputBigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emeraldLight
                textSize = 62f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            val maxContentTextW = (width - 296).toFloat()
            fitTextSize(valueBigPaint, inputDisplay, maxContentTextW, minSize = 28f)
            fitTextSize(outputBigPaint, outputDisplay, maxContentTextW, minSize = 30f)

            canvas.drawText(inputLabel.uppercase(Locale.getDefault()), 148f, 386f, smallLabelPaint)
            canvas.drawText(inputDisplay, 148f, 452f, valueBigPaint)

            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDark) Color.parseColor("#22FFFFFF") else Color.parseColor("#CBD5E1")
                strokeWidth = 2f
            }
            canvas.drawLine(148f, 488f, width - 148f, 488f, dividerPaint)

            canvas.drawText(outputLabel.uppercase(Locale.getDefault()), 148f, 536f, smallLabelPaint)
            canvas.drawText(outputDisplay, 148f, 608f, outputBigPaint)

            var nextY = 678f
            if (hasModifier) {
                val modRect = RectF(104f, nextY, width - 104f, nextY + 132f)
                val modBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#22F59E0B")
                }
                canvas.drawRoundRect(modRect, 28f, 28f, modBg)
                val modTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = amber
                    textSize = 26f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val modValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    textSize = 36f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                canvas.drawText("AJUSTE APLICADO ($modifierText)", 148f, nextY + 48f, modTitlePaint)
                canvas.drawText("Total Final: $adjustedTotalText", 148f, nextY + 102f, modValPaint)
                nextY += 168f
            }

            if (equivalences.isNotEmpty()) {
                val eqHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = emerald
                    textSize = 26f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                canvas.drawText("EQUIVALENCIAS EN OTRAS TASAS", 104f, nextY + 24f, eqHeaderPaint)
                nextY += 52f

                val eqRect = RectF(104f, nextY, width - 104f, nextY + (equivalences.size * 66f) + 32f)
                canvas.drawRoundRect(eqRect, 28f, 28f, innerPaint)

                val eqNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textSecondary
                    textSize = 30f
                }
                val eqValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    textSize = 32f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.RIGHT
                }
                equivalences.forEachIndexed { idx, (k, v) ->
                    val rowY = nextY + 60f + idx * 66f
                    canvas.drawText(k, 148f, rowY, eqNamePaint)
                    canvas.drawText(v, width - 148f, rowY, eqValPaint)
                }
            }

            // Footer
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondary
                textSize = 26f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Calculado con Tasa VE • https://tasave.net", width / 2f, height - 92f, footerPaint)

            val caption = buildString {
                appendLine("*Tasa VE • Conversión*")
                appendLine("$inputDisplay = $outputDisplay")
                appendLine("Tasa ($rateLabel): $rateDisplay")
                if (hasModifier) {
                    appendLine("Ajuste ($modifierText): $adjustedTotalText")
                }
            }.trim()

            shareBitmap(context, bitmap, caption)
        }.onFailure {
            Toast.makeText(context, "No se pudo generar la tarjeta visual", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareCheckoutCard(
        context: Context,
        isDark: Boolean,
        totalUsd: Double,
        totalVes: Double,
        rateLabel: String,
        rateValue: Double,
        paidUsd: Double,
        paidVes: Double,
        statusTitle: String,
        statusUsd: Double,
        statusVes: Double,
        profile: PaymentMethodProfile?,
        captionText: String? = null,
        customBrandName: String? = null,
        customBrandLogoFile: File? = null,
        paidSummaryOverride: String? = null,
        basketItems: List<Triple<String, Int, Double>> = emptyList()
    ) {
        com.julcer26.tasave.analytics.AnalyticsTracker.logShareCard(
            context,
            "checkout",
            !customBrandName.isNullOrBlank() || customBrandLogoFile != null
        )
        runCatching {
            val hasTotal = totalUsd > 0.005
            val visibleBasket = basketItems.take(12)
            val hiddenBasketCount = (basketItems.size - visibleBasket.size).coerceAtLeast(0)
            val hasBasket = visibleBasket.isNotEmpty()
            val paidLine = when {
                !paidSummaryOverride.isNullOrBlank() -> paidSummaryOverride
                paidUsd > 0.0 || paidVes > 0.0 ->
                    "$${VeNumberFormat.formatMoney(paidUsd)} + Bs. ${VeNumberFormat.formatMoney(paidVes)}"
                else -> null
            }
            val hasPaid = paidLine != null
            val profileLines = buildProfileLines(profile)
            val width = 1080

            // Dynamic height calculation so nothing ever clips
            val basketBoxHeight = if (hasBasket) {
                104 + visibleBasket.size * 72 + (if (hiddenBasketCount > 0) 44 else 0)
            } else 0
            val gapAfterBasket = if (hasBasket && (hasTotal || profileLines.isNotEmpty())) 28 else 0
            val summaryBoxHeight = if (hasTotal) (if (hasPaid) 432 else 348) else 0
            val gapAfterSummary = if (hasTotal && profileLines.isNotEmpty()) 28 else 0
            val profileBoxHeight = if (profileLines.isNotEmpty()) 96 + profileLines.size * 54 else 0
            val height = maxOf(
                840,
                510 + basketBoxHeight + gapAfterBasket + summaryBoxHeight + gapAfterSummary + profileBoxHeight
            )

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // ═══ TASA VE 2.0 LIQUID GLASS OBSIDIAN PALETTE ═══
            val bgTop = if (isDark) Color.parseColor("#050911") else Color.parseColor("#F4F6F3")
            val bgBottom = if (isDark) Color.parseColor("#0B131F") else Color.parseColor("#E6ECE9")
            val cardBg = if (isDark) Color.parseColor("#0D1522") else Color.WHITE
            val wellBg = if (isDark) Color.parseColor("#09101B") else Color.parseColor("#F1F5F9")
            val wellStrokeColor = if (isDark) Color.parseColor("#1EFFFFFF") else Color.parseColor("#CBD5E1")
            val textPrimary = if (isDark) Color.parseColor("#ECF0FE") else Color.parseColor("#0B1220")
            val textSecondary = if (isDark) Color.parseColor("#94A3B8") else Color.parseColor("#475569")
            val emeraldGlow = if (isDark) Color.parseColor("#34D399") else Color.parseColor("#047857")
            val amberGlow = if (isDark) Color.parseColor("#FBBF24") else Color.parseColor("#B45309")
            val isChangeCard = statusTitle.contains("VUELTO", ignoreCase = true)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            // Subtle dual ambient horizon glow (Amber top-left + Emerald top-right)
            if (isDark) {
                val auraLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = android.graphics.RadialGradient(
                        180f, 140f, 460f,
                        Color.parseColor("#24F59E0B"), Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                val auraRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = android.graphics.RadialGradient(
                        width - 180f, 220f, 520f,
                        Color.parseColor("#2A10B981"), Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), auraLeft)
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), auraRight)
            }

            // Main Obsidian Glass Card with Amber → Emerald Luminous Frame
            val outerRect = RectF(48f, 48f, width - 48f, height - 48f)
            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBg }
            val frameBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    outerRect.left, outerRect.top, outerRect.right, outerRect.bottom,
                    intArrayOf(
                        Color.parseColor(if (isDark) "#B8F59E0B" else "#88D97706"),
                        Color.parseColor(if (isDark) "#AA10B981" else "#88047857")
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                style = Paint.Style.STROKE
                strokeWidth = 3.5f
            }
            canvas.drawRoundRect(outerRect, 52f, 52f, cardPaint)
            canvas.drawRoundRect(outerRect, 52f, 52f, frameBorderPaint)

            val customLogoBitmap = runCatching {
                customBrandLogoFile?.takeIf { it.exists() && it.length() > 0L }?.let {
                    BitmapFactory.decodeFile(it.absolutePath)
                }
            }.getOrNull()

            val rateDecimals = if (rateLabel.contains("USDT", ignoreCase = true)) 2 else 4
            val pillLabel = when {
                hasBasket -> "DETALLE DE VENTA"
                hasTotal -> "INSTRUCCIONES DE PAGO"
                else -> "DATOS DE COBRO"
            }
            try {
                drawCenteredBrandHeader(
                    context = context,
                    canvas = canvas,
                    width = width,
                    isDark = isDark,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    pillText = pillLabel,
                    pillTextColor = emeraldGlow,
                    pillBgColor = Color.parseColor(if (isDark) "#2210B981" else "#18047857"),
                    subtitle = "$rateLabel: Bs. ${VeNumberFormat.formatRate(rateValue, rateDecimals)}",
                    customBrandName = customBrandName,
                    customBrandLogo = customLogoBitmap,
                    largeBrand = true
                )
            } finally {
                customLogoBitmap?.recycle()
            }

            val wellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = wellBg }
            val wellStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = wellStrokeColor
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            val hairlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDark) Color.parseColor("#18FFFFFF") else Color.parseColor("#CBD5E1")
                strokeWidth = 1.8f
            }
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondary
                textSize = 23f
                letterSpacing = 0.08f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            var currentY = 362f

            // 1. DETALLE DE PRODUCTOS DE LA CESTA (si hay ítems)
            if (hasBasket) {
                val bRect = RectF(96f, currentY, width - 96f, currentY + basketBoxHeight.toFloat())
                canvas.drawRoundRect(bRect, 34f, 34f, wellPaint)
                canvas.drawRoundRect(bRect, 34f, 34f, wellStroke)

                val totalQty = basketItems.sumOf { it.second }
                canvas.drawText(
                    "DETALLE DE LA CESTA · $totalQty ${if (totalQty == 1) "ÍTEM" else "ÍTEMS"}",
                    136f,
                    currentY + 52f,
                    labelPaint
                )

                val itemNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    textSize = 29f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val itemUsdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = emeraldGlow
                    textSize = 29f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.RIGHT
                }
                val itemVesPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textSecondary
                    textSize = 22f
                    textAlign = Paint.Align.RIGHT
                }

                var rowY = currentY + 86f
                visibleBasket.forEachIndexed { idx, (name, qty, lineUsd) ->
                    canvas.drawLine(136f, rowY - 12f, width - 136f, rowY - 12f, hairlinePaint)
                    val lineVes = lineUsd * rateValue
                    val usdStr = "$${VeNumberFormat.formatMoney(lineUsd)}"
                    val vesStr = "Bs. ${VeNumberFormat.formatMoney(lineVes)}"
                    val rightReserve = maxOf(itemUsdPaint.measureText(usdStr), itemVesPaint.measureText(vesStr)) + 32f
                    val maxNameW = (width - 272f) - rightReserve
                    var dispName = "${qty}× $name"
                    while (itemNamePaint.measureText(dispName) > maxNameW && dispName.length > 6) {
                        dispName = dispName.dropLast(2).trimEnd() + "…"
                    }
                    canvas.drawText(dispName, 136f, rowY + 30f, itemNamePaint)
                    canvas.drawText(usdStr, width - 136f, rowY + 22f, itemUsdPaint)
                    canvas.drawText(vesStr, width - 136f, rowY + 50f, itemVesPaint)
                    rowY += 72f
                }

                if (hiddenBasketCount > 0) {
                    val morePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textSecondary
                        textSize = 23f
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText("+ $hiddenBasketCount productos adicionales", width / 2f, rowY + 18f, morePaint)
                }

                currentY += basketBoxHeight + gapAfterBasket
            }

            // 2. TOTAL, ABONOS Y RESTANTE / VUELTO
            if (hasTotal) {
                val summaryRect = RectF(96f, currentY, width - 96f, currentY + summaryBoxHeight.toFloat())
                canvas.drawRoundRect(summaryRect, 34f, 34f, wellPaint)
                canvas.drawRoundRect(summaryRect, 34f, 34f, wellStroke)

                val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    textSize = 42f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isChangeCard) amberGlow else emeraldGlow
                    textSize = 50f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }

                val maxSummaryW = (width - 280).toFloat()
                val totalText = "$${VeNumberFormat.formatMoney(totalUsd)}  •  Bs. ${VeNumberFormat.formatMoney(totalVes)}"
                fitTextSize(totalPaint, totalText, maxSummaryW, minSize = 26f)

                canvas.drawText("TOTAL DE LA CUENTA", 136f, currentY + 56f, labelPaint)
                canvas.drawText(totalText, 136f, currentY + 114f, totalPaint)

                var divY = currentY + 150f
                if (paidLine != null) {
                    val paidPillRect = RectF(132f, currentY + 138f, width - 132f, currentY + 206f)
                    val paidBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor(if (isDark) "#1CF59E0B" else "#16B45309")
                    }
                    val paidStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor(if (isDark) "#4DF59E0B" else "#44B45309")
                        style = Paint.Style.STROKE
                        strokeWidth = 1.8f
                    }
                    canvas.drawRoundRect(paidPillRect, 20f, 20f, paidBg)
                    canvas.drawRoundRect(paidPillRect, 20f, 20f, paidStroke)

                    val paidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = amberGlow
                        textSize = 27f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val fullPaidText = "Abonado: $paidLine"
                    fitTextSize(paidPaint, fullPaidText, maxSummaryW - 24f, minSize = 19f)
                    canvas.drawText(fullPaidText, 154f, currentY + 182f, paidPaint)
                    divY = currentY + 234f
                }

                canvas.drawLine(136f, divY, width - 136f, divY, hairlinePaint)

                val statusLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isChangeCard) amberGlow else emeraldGlow
                    textSize = 23f
                    letterSpacing = 0.08f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val statusLine = "$${VeNumberFormat.formatMoney(statusUsd)}  /  Bs. ${VeNumberFormat.formatMoney(statusVes)}"
                fitTextSize(highlightPaint, statusLine, maxSummaryW, minSize = 28f)
                canvas.drawText(statusTitle.uppercase(Locale.getDefault()), 136f, divY + 50f, statusLabelPaint)
                canvas.drawText(statusLine, 136f, divY + 120f, highlightPaint)

                currentY += summaryBoxHeight + gapAfterSummary
            }

            // 3. DATOS DE COBRO (PAGO MÓVIL / ZELLE / BINANCE)
            if (profileLines.isNotEmpty()) {
                val pRect = RectF(96f, currentY, width - 96f, currentY + profileBoxHeight.toFloat())
                canvas.drawRoundRect(pRect, 34f, 34f, wellPaint)
                canvas.drawRoundRect(pRect, 34f, 34f, wellStroke)

                val lineLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textSecondary
                    textSize = 27f
                }
                val lineValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    textSize = 30f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = emeraldGlow
                    textSize = 26f
                    letterSpacing = 0.06f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                profileLines.forEachIndexed { idx, line ->
                    val y = currentY + 58f + idx * 54f
                    if (idx == 0) {
                        canvas.drawText(line, 136f, y, headPaint)
                    } else {
                        val colonIdx = line.indexOf(':')
                        if (colonIdx in 1 until line.length - 1) {
                            val labelPart = line.substring(0, colonIdx + 1) + " "
                            val valPart = line.substring(colonIdx + 1).trim()
                            canvas.drawText(labelPart, 136f, y, lineLabelPaint)
                            val offset = lineLabelPaint.measureText(labelPart)
                            canvas.drawText(valPart, 136f + offset, y, lineValuePaint)
                        } else {
                            canvas.drawText(line, 136f, y, lineValuePaint)
                        }
                    }
                }
            }

            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondary
                textSize = 24f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Ficha informativa · Tasa VE • tasave.net", width / 2f, height - 84f, footerPaint)

            // Text caption carries ONLY the quick bank copy-paste details (full breakdown is inside the PNG)
            val fallbackCaption = buildString {
                if (profileLines.isNotEmpty()) {
                    profileLines.forEach { appendLine(it) }
                }
            }.trim()

            shareBitmap(
                context,
                bitmap,
                captionText?.takeIf { it.isNotBlank() } ?: fallbackCaption
            )
        }.onFailure {
            Toast.makeText(context, "No se pudo compartir la tarjeta", Toast.LENGTH_SHORT).show()
        }
    }

    fun formatCartQuoteText(
        items: List<CartItem>,
        summary: CartSummary,
        usdRate: Double,
        applyIva: Boolean,
        applyIgtf: Boolean,
        profile: PaymentMethodProfile? = null,
        customBrandName: String? = null
    ): String {
        val brandHeader = customBrandName?.trim()?.takeIf { it.isNotBlank() } ?: "Tasa VE"
        val profileLines = buildProfileLines(profile)
        return buildString {
            appendLine("*$brandHeader • Presupuesto / Pedido*")
            items.forEachIndexed { idx, item ->
                val lineUsd = item.unitPriceUsd * item.quantity
                val lineVes = lineUsd * usdRate
                appendLine(
                    "${idx + 1}. ${item.quantity}x ${item.name}: $${VeNumberFormat.formatMoney(lineUsd)} (Bs. ${VeNumberFormat.formatMoney(lineVes)})"
                )
            }
            appendLine()
            if (applyIva || applyIgtf) {
                appendLine("Subtotal: $${VeNumberFormat.formatMoney(summary.subtotalUsd)} • Bs. ${VeNumberFormat.formatMoney(summary.subtotalUsd * usdRate)}")
                if (applyIva) {
                    appendLine("IVA (16%): $${VeNumberFormat.formatMoney(summary.ivaUsd)} • Bs. ${VeNumberFormat.formatMoney(summary.ivaUsd * usdRate)}")
                }
                if (applyIgtf) {
                    appendLine("IGTF (3%): $${VeNumberFormat.formatMoney(summary.igtfUsd)} • Bs. ${VeNumberFormat.formatMoney(summary.igtfUsd * usdRate)}")
                }
            }
            appendLine("*Total a pagar: $${VeNumberFormat.formatMoney(summary.totalUsd)} • Bs. ${VeNumberFormat.formatMoney(summary.totalVes)}*")
            if (usdRate > 0.0) {
                appendLine("Tasa (Dólar BCV): Bs. ${VeNumberFormat.formatRate(usdRate, 4)}")
            }
            if (profileLines.isNotEmpty()) {
                appendLine()
                profileLines.forEach { appendLine(it) }
            }
        }.trim()
    }

    fun shareCartQuoteCard(
        context: Context,
        isDark: Boolean,
        items: List<CartItem>,
        summary: CartSummary,
        usdRate: Double,
        applyIva: Boolean,
        applyIgtf: Boolean,
        profile: PaymentMethodProfile? = null,
        captionText: String? = null,
        customBrandName: String? = null,
        customBrandLogoFile: File? = null
    ) {
        if (items.isEmpty()) return
        com.julcer26.tasave.analytics.AnalyticsTracker.logShareCard(
            context,
            "cart_quote",
            !customBrandName.isNullOrBlank() || customBrandLogoFile != null
        )
        runCatching {
            val visibleItems = items.take(7)
            val hiddenCount = (items.size - visibleItems.size).coerceAtLeast(0)
            val itemRowCount = visibleItems.size + if (hiddenCount > 0) 1 else 0
            val taxLinesCount = (if (applyIva || applyIgtf) 1 else 0) +
                (if (applyIva) 1 else 0) +
                (if (applyIgtf) 1 else 0)
            val profileLines = buildProfileLines(profile)

            val width = 1080
            val itemsBoxHeight = 92 + itemRowCount * 62
            val totalsBoxHeight = 224 + taxLinesCount * 48
            val profileBoxHeight = if (profileLines.isNotEmpty()) 96 + profileLines.size * 54 else 0
            val gapProfile = if (profileLines.isNotEmpty()) 32 else 0
            val height = 480 + itemsBoxHeight + 32 + totalsBoxHeight + gapProfile + profileBoxHeight

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val bgTop = if (isDark) Color.parseColor("#0A0A0D") else Color.parseColor("#F8FAFC")
            val bgBottom = if (isDark) Color.parseColor("#13151B") else Color.parseColor("#E2E8F0")
            val cardBg = if (isDark) Color.parseColor("#181920") else Color.WHITE
            val subCardBg = if (isDark) Color.parseColor("#21232C") else Color.parseColor("#F1F5F9")
            val textPrimary = if (isDark) Color.WHITE else Color.parseColor("#0F172A")
            val textSecondary = if (isDark) Color.parseColor("#94A3B8") else Color.parseColor("#475569")
            val emeraldLight = if (isDark) Color.parseColor("#34D399") else Color.parseColor("#047857")

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, 0f, height.toFloat(), bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBg }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDark) Color.parseColor("#2634D399") else Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            val outerRect = RectF(56f, 56f, width - 56f, height - 56f)
            canvas.drawRoundRect(outerRect, 48f, 48f, cardPaint)
            canvas.drawRoundRect(outerRect, 48f, 48f, borderPaint)

            val customLogoBitmap = runCatching {
                customBrandLogoFile?.takeIf { it.exists() && it.length() > 0L }?.let {
                    BitmapFactory.decodeFile(it.absolutePath)
                }
            }.getOrNull()

            val totalUnits = items.sumOf { it.quantity }
            val subtitleText = "Dólar BCV: Bs. ${VeNumberFormat.formatRate(usdRate, 4)} • $totalUnits art."
            try {
                drawCenteredBrandHeader(
                    context = context,
                    canvas = canvas,
                    width = width,
                    isDark = isDark,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    pillText = "PRESUPUESTO / PEDIDO",
                    pillTextColor = emeraldLight,
                    pillBgColor = Color.parseColor("#2410B981"),
                    subtitle = subtitleText,
                    customBrandName = customBrandName,
                    customBrandLogo = customLogoBitmap
                )
            } finally {
                customLogoBitmap?.recycle()
            }

            val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = subCardBg }
            var currentY = 326f

            // 1. Items Box
            val itemsBottom = currentY + itemsBoxHeight
            canvas.drawRoundRect(RectF(104f, currentY, width - 104f, itemsBottom), 34f, 34f, innerPaint)

            val sectionLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondary
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val itemNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val itemPricePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emeraldLight
                textSize = 27f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }

            canvas.drawText("DETALLE DE PRODUCTOS", 148f, currentY + 52f, sectionLabelPaint)

            visibleItems.forEachIndexed { idx, item ->
                val rowY = currentY + 108f + idx * 62f
                val lineUsd = item.unitPriceUsd * item.quantity
                val lineVes = lineUsd * usdRate
                var title = "${item.quantity}x ${item.name.trim()}"
                if (title.length > 26) {
                    title = title.take(25).trimEnd() + "…"
                }
                val rightPrice = "$${VeNumberFormat.formatMoney(lineUsd)}  •  Bs. ${VeNumberFormat.formatMoney(lineVes)}"
                canvas.drawText(title, 148f, rowY, itemNamePaint)
                canvas.drawText(rightPrice, width - 148f, rowY, itemPricePaint)
            }

            if (hiddenCount > 0) {
                val hiddenItems = items.drop(visibleItems.size)
                val hiddenUsd = hiddenItems.sumOf { it.unitPriceUsd * it.quantity }
                val hiddenVes = hiddenUsd * usdRate
                val rowY = currentY + 108f + visibleItems.size * 62f
                canvas.drawText("+$hiddenCount producto(s) más", 148f, rowY, sectionLabelPaint)
                canvas.drawText(
                    "$${VeNumberFormat.formatMoney(hiddenUsd)}  •  Bs. ${VeNumberFormat.formatMoney(hiddenVes)}",
                    width - 148f,
                    rowY,
                    itemPricePaint
                )
            }

            currentY = itemsBottom + 32f

            // 2. Totals Box
            val totalsBottom = currentY + totalsBoxHeight
            canvas.drawRoundRect(RectF(104f, currentY, width - 104f, totalsBottom), 34f, 34f, innerPaint)

            var rowCursorY = currentY + 54f
            val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondary
                textSize = 27f
            }
            val subValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 27f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }

            if (applyIva || applyIgtf) {
                canvas.drawText("Subtotal", 148f, rowCursorY, subTextPaint)
                canvas.drawText(
                    "$${VeNumberFormat.formatMoney(summary.subtotalUsd)}  •  Bs. ${VeNumberFormat.formatMoney(summary.subtotalUsd * usdRate)}",
                    width - 148f,
                    rowCursorY,
                    subValPaint
                )
                rowCursorY += 48f
                if (applyIva) {
                    canvas.drawText("IVA (16%)", 148f, rowCursorY, subTextPaint)
                    canvas.drawText(
                        "$${VeNumberFormat.formatMoney(summary.ivaUsd)}  •  Bs. ${VeNumberFormat.formatMoney(summary.ivaUsd * usdRate)}",
                        width - 148f,
                        rowCursorY,
                        subValPaint
                    )
                    rowCursorY += 48f
                }
                if (applyIgtf) {
                    canvas.drawText("IGTF (3%)", 148f, rowCursorY, subTextPaint)
                    canvas.drawText(
                        "$${VeNumberFormat.formatMoney(summary.igtfUsd)}  •  Bs. ${VeNumberFormat.formatMoney(summary.igtfUsd * usdRate)}",
                        width - 148f,
                        rowCursorY,
                        subValPaint
                    )
                    rowCursorY += 48f
                }

                val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isDark) Color.parseColor("#22FFFFFF") else Color.parseColor("#CBD5E1")
                    strokeWidth = 2f
                }
                canvas.drawLine(148f, rowCursorY - 18f, width - 148f, rowCursorY - 18f, divPaint)
                rowCursorY += 20f
            }

            canvas.drawText("TOTAL A PAGAR", 148f, rowCursorY, sectionLabelPaint)
            val bigTotalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emeraldLight
                textSize = 48f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val grandTotalLine = "$${VeNumberFormat.formatMoney(summary.totalUsd)}  •  Bs. ${VeNumberFormat.formatMoney(summary.totalVes)}"
            fitTextSize(bigTotalPaint, grandTotalLine, (width - 296).toFloat(), minSize = 26f)
            canvas.drawText(
                grandTotalLine,
                148f,
                rowCursorY + 62f,
                bigTotalPaint
            )
            canvas.drawText(
                "Equivalente: € ${VeNumberFormat.formatMoney(summary.totalEur)}  •  USDT ${VeNumberFormat.formatMoney(summary.totalUsdt)}",
                148f,
                rowCursorY + 108f,
                subTextPaint
            )

            currentY = totalsBottom + 32f

            // 3. Optional Active Payment Profile Box
            if (profileLines.isNotEmpty()) {
                val pBottom = currentY + 66f + profileLines.size * 54f
                canvas.drawRoundRect(RectF(104f, currentY, width - 104f, pBottom), 34f, 34f, innerPaint)
                val lineLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textSecondary
                    textSize = 27f
                }
                val lineValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = emeraldLight
                    textSize = 31f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = emeraldLight
                    textSize = 30f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                profileLines.forEachIndexed { idx, line ->
                    val y = currentY + 60f + idx * 54f
                    if (idx == 0) {
                        canvas.drawText(line, 148f, y, headPaint)
                    } else {
                        val colonIdx = line.indexOf(':')
                        if (colonIdx in 1 until line.length - 1) {
                            val labelPart = line.substring(0, colonIdx + 1) + " "
                            val valPart = line.substring(colonIdx + 1).trim()
                            canvas.drawText(labelPart, 148f, y, lineLabelPaint)
                            val offset = lineLabelPaint.measureText(labelPart)
                            canvas.drawText(valPart, 148f + offset, y, lineValuePaint)
                        } else {
                            canvas.drawText(line, 148f, y, lineValuePaint)
                        }
                    }
                }
            }

            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondary
                textSize = 26f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Generado con Tasa VE • https://tasave.net", width / 2f, height - 92f, footerPaint)

            val fallbackCaption = formatCartQuoteText(
                items = items,
                summary = summary,
                usdRate = usdRate,
                applyIva = applyIva,
                applyIgtf = applyIgtf,
                profile = profile,
                customBrandName = customBrandName
            )

            shareBitmap(
                context,
                bitmap,
                captionText?.takeIf { it.isNotBlank() } ?: fallbackCaption
            )
        }.onFailure {
            Toast.makeText(context, "No se pudo generar la tarjeta del carrito", Toast.LENGTH_SHORT).show()
        }
    }

    private fun drawCenteredBrandHeader(
        context: Context,
        canvas: Canvas,
        width: Int,
        isDark: Boolean,
        textPrimary: Int,
        textSecondary: Int,
        pillText: String,
        pillTextColor: Int,
        pillBgColor: Int,
        subtitle: String,
        customBrandName: String? = null,
        customBrandLogo: Bitmap? = null,
        largeBrand: Boolean = false
    ) {
        val cleanedName = customBrandName?.trim().orEmpty()
        val hasCustomBrand = customBrandLogo != null || cleanedName.isNotEmpty()

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = if (largeBrand) 54f else 50f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val iconSize = when {
            largeBrand && hasCustomBrand && cleanedName.isEmpty() -> 124f
            largeBrand -> 102f
            hasCustomBrand && cleanedName.isEmpty() -> 86f
            else -> 76f
        }
        val gap = if (largeBrand) 22f else 18f
        val iconTop = when {
            largeBrand && hasCustomBrand && cleanedName.isEmpty() -> 78f
            largeBrand -> 86f
            hasCustomBrand && cleanedName.isEmpty() -> 84f
            else -> 88f
        }
        val cornerR = if (largeBrand) 26f else 20f
        val maxTextWidth = width - 220f - iconSize - gap

        if (!hasCustomBrand) {
            val textWidth = brandPaint.measureText("Tasa VE")
            val lockupWidth = iconSize + gap + textWidth
            val startX = (width - lockupWidth) / 2f

            // Deep Obsidian Rounded App Icon Tile
            val tileRect = RectF(startX, iconTop, startX + iconSize, iconTop + iconSize)
            val tileFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#070C16") }
            val tileStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#6610B981")
                style = Paint.Style.STROKE
                strokeWidth = 2.8f
            }
            canvas.drawRoundRect(tileRect, cornerR, cornerR, tileFill)
            canvas.drawRoundRect(tileRect, cornerR, cornerR, tileStroke)

            // Canonical Tasa VE Folded-V + Dollar Vector Mark (ic_brand_mark.xml)
            ContextCompat.getDrawable(context, R.drawable.ic_brand_mark)?.let { mark ->
                val inset = if (largeBrand) 10 else 6
                mark.setBounds(
                    startX.toInt() + inset,
                    iconTop.toInt() + inset,
                    (startX + iconSize).toInt() - inset,
                    (iconTop + iconSize).toInt() - inset
                )
                mark.draw(canvas)
            }

            // Bold "Tasa VE" Wordmark centered vertically with emblem
            val textY = tileRect.centerY() - ((brandPaint.descent() + brandPaint.ascent()) / 2f)
            canvas.drawText("Tasa VE", startX + iconSize + gap, textY, brandPaint)
        } else {
            // Fit custom business name smoothly so long names never overflow
            var fittedName = cleanedName
            if (fittedName.isNotEmpty()) {
                var size = if (largeBrand) 52f else 48f
                brandPaint.textSize = size
                while (brandPaint.measureText(fittedName) > maxTextWidth && size > 30f) {
                    size -= 2f
                    brandPaint.textSize = size
                }
                while (brandPaint.measureText(fittedName) > maxTextWidth && fittedName.length > 4) {
                    fittedName = fittedName.dropLast(2).trimEnd() + "…"
                }
            }

            val textWidth = if (fittedName.isNotEmpty()) brandPaint.measureText(fittedName) else 0f
            val lockupWidth = if (fittedName.isNotEmpty()) iconSize + gap + textWidth else iconSize
            val startX = (width - lockupWidth) / 2f
            val tileRect = RectF(startX, iconTop, startX + iconSize, iconTop + iconSize)

            if (customBrandLogo != null) {
                val tileFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isDark) Color.parseColor("#0F172A") else Color.parseColor("#F8FAFC")
                }
                canvas.drawRoundRect(tileRect, cornerR, cornerR, tileFill)

                val saveCount = canvas.save()
                val clipPath = Path().apply {
                    addRoundRect(tileRect, cornerR, cornerR, Path.Direction.CW)
                }
                canvas.clipPath(clipPath)
                val srcRect = Rect(0, 0, customBrandLogo.width, customBrandLogo.height)
                val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(customBrandLogo, srcRect, tileRect, imgPaint)
                canvas.restoreToCount(saveCount)

                val tileStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isDark) Color.parseColor("#6610B981") else Color.parseColor("#CBD5E1")
                    style = Paint.Style.STROKE
                    strokeWidth = 2.5f
                }
                canvas.drawRoundRect(tileRect, cornerR, cornerR, tileStroke)
            } else {
                // Monogram tile when the business sets only a custom name
                val tileFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#070C16") }
                val tileStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#6610B981")
                    style = Paint.Style.STROKE
                    strokeWidth = 2.8f
                }
                canvas.drawRoundRect(tileRect, cornerR, cornerR, tileFill)
                canvas.drawRoundRect(tileRect, cornerR, cornerR, tileStroke)

                val initials = extractBrandInitials(cleanedName)
                val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#34D399")
                    textSize = if (largeBrand) 38f else 29f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                val baselineY = tileRect.centerY() - ((monoPaint.descent() + monoPaint.ascent()) / 2f)
                canvas.drawText(initials, tileRect.centerX(), baselineY, monoPaint)
            }

            if (fittedName.isNotEmpty()) {
                val textY = tileRect.centerY() - ((brandPaint.descent() + brandPaint.ascent()) / 2f)
                canvas.drawText(fittedName, startX + iconSize + gap, textY, brandPaint)
            }
        }

        val yShift = if (largeBrand) 30f else 0f

        // Subtle Header Divider
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isDark) Color.parseColor("#1AFFFFFF") else Color.parseColor("#E2E8F0")
            strokeWidth = 2f
        }
        canvas.drawLine(96f, 188f + yShift, width - 96f, 188f + yShift, divPaint)

        // Centered Status Pill
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pillBgColor }
        val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pillTextColor
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val pillW = pillTextPaint.measureText(pillText) + 50f
        val pillLeft = (width - pillW) / 2f
        val pillRect = RectF(pillLeft, 206f + yShift, pillLeft + pillW, 252f + yShift)
        canvas.drawRoundRect(pillRect, 23f, 23f, pillPaint)
        canvas.drawText(pillText, pillLeft + 25f, 238f + yShift, pillTextPaint)

        // Centered Rate / Date Subtitle
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 27f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(subtitle, width / 2f, 296f + yShift, subPaint)
    }

    private fun fitTextSize(paint: Paint, text: String, maxWidth: Float, minSize: Float) {
        var currentSize = paint.textSize
        while (paint.measureText(text) > maxWidth && currentSize > minSize) {
            currentSize -= 2f
            paint.textSize = currentSize
        }
    }

    private fun buildProfileLines(profile: PaymentMethodProfile?): List<String> {
        if (profile == null) return emptyList()
        return buildList {
            val aliasTag = if (profile.alias.isNotBlank()) " • ${profile.alias}" else ""
            when (profile.type) {
                PaymentMethodType.PAGO_MOVIL -> {
                    add("DATOS PAGO MÓVIL$aliasTag")
                    add("Banco: ${profile.formattedBank()}")
                    if (profile.docNumber.isNotBlank()) add("CI/RIF: ${profile.formattedDoc()}")
                    if (profile.phoneNumber.isNotBlank()) add("Teléfono: ${profile.formattedPhone()}")
                }
                PaymentMethodType.BANK_ACCOUNT -> {
                    add("CUENTA BANCARIA$aliasTag")
                    add("Banco: ${profile.formattedBank()}")
                    if (profile.accountNumber.isNotBlank()) add("Cuenta: ${profile.accountNumber}")
                    if (profile.docNumber.isNotBlank()) add("CI/RIF: ${profile.formattedDoc()}")
                    if (profile.accountHolder.isNotBlank()) add("Titular: ${profile.accountHolder}")
                }
                PaymentMethodType.ZELLE -> {
                    add("DATOS ZELLE$aliasTag")
                    if (profile.digitalIdentifier.isNotBlank()) add("Correo / Tel: ${profile.digitalIdentifier}")
                    if (profile.accountHolder.isNotBlank()) add("Titular: ${profile.accountHolder}")
                }
                PaymentMethodType.BINANCE -> {
                    add("DATOS BINANCE PAY$aliasTag")
                    if (profile.digitalIdentifier.isNotBlank()) add("Pay ID / Correo: ${profile.digitalIdentifier}")
                    if (profile.accountHolder.isNotBlank()) add("Alias / Titular: ${profile.accountHolder}")
                }
            }
        }
    }

    fun shareSplitBillCard(
        context: Context,
        isDark: Boolean,
        peopleCount: Int,
        currencyCode: String,
        perPersonPrimary: String,
        perPersonConversion: String,
        totalPrimary: String,
        totalConversion: String,
        rateSubtitle: String
    ) {
        com.julcer26.tasave.analytics.AnalyticsTracker.logShareCard(context, "split_bill", false)
        runCatching {
            val width = 1080
            val height = 820

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val bgTop = if (isDark) Color.parseColor("#0A0A0D") else Color.parseColor("#F8FAFC")
            val bgBottom = if (isDark) Color.parseColor("#13151B") else Color.parseColor("#E2E8F0")
            val cardBg = if (isDark) Color.parseColor("#181920") else Color.WHITE
            val subCardBg = if (isDark) Color.parseColor("#21232C") else Color.parseColor("#F1F5F9")
            val textPrimary = if (isDark) Color.WHITE else Color.parseColor("#0F172A")
            val textSecondary = if (isDark) Color.parseColor("#94A3B8") else Color.parseColor("#475569")
            val emeraldLight = if (isDark) Color.parseColor("#34D399") else Color.parseColor("#047857")

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, 0f, height.toFloat(), bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBg }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDark) Color.parseColor("#2634D399") else Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            val outerRect = RectF(56f, 56f, width - 56f, height - 56f)
            canvas.drawRoundRect(outerRect, 48f, 48f, cardPaint)
            canvas.drawRoundRect(outerRect, 48f, 48f, borderPaint)

            drawCenteredBrandHeader(
                context = context,
                canvas = canvas,
                width = width,
                isDark = isDark,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                pillText = "¿DIVIDIMOS LA CUENTA?",
                pillTextColor = emeraldLight,
                pillBgColor = Color.parseColor("#2410B981"),
                subtitle = "$peopleCount personas • $rateSubtitle"
            )

            // Main per-person highlight box
            val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDark) Color.parseColor("#1810B981") else Color.parseColor("#ECFDF5")
            }
            val highlightBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#4D10B981")
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
            }
            val mainRect = RectF(104f, 326f, width - 104f, 560f)
            canvas.drawRoundRect(mainRect, 34f, 34f, highlightPaint)
            canvas.drawRoundRect(mainRect, 34f, 34f, highlightBorder)

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emeraldLight
                textSize = 25f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val primaryValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 60f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val convValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emeraldLight
                textSize = 42f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            val maxW = (width - 296).toFloat()
            fitTextSize(primaryValPaint, perPersonPrimary, maxW, minSize = 30f)
            fitTextSize(convValPaint, perPersonConversion, maxW, minSize = 24f)

            canvas.drawText("POR PERSONA ($peopleCount PERS. • $currencyCode)", 148f, 382f, labelPaint)
            canvas.drawText(perPersonPrimary, 148f, 460f, primaryValPaint)
            canvas.drawText(perPersonConversion, 148f, 526f, convValPaint)

            // Total bill box
            val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = subCardBg }
            val totalRect = RectF(104f, 588f, width - 104f, 700f)
            canvas.drawRoundRect(totalRect, 28f, 28f, innerPaint)

            val subLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondary
                textSize = 23f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val totalValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 32f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val totalLine = "$totalPrimary  •  $totalConversion"
            fitTextSize(totalValPaint, totalLine, maxW, minSize = 20f)

            canvas.drawText("CUENTA TOTAL", 148f, 632f, subLabelPaint)
            canvas.drawText(totalLine, 148f, 678f, totalValPaint)

            val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondary
                textSize = 22f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Generado con Tasa VE", width / 2f, height - 80f, footPaint)

            val caption = "Cuenta dividida ($peopleCount personas): $perPersonPrimary ($perPersonConversion) por persona. Total: $totalPrimary ($totalConversion)."
            shareBitmap(context, bitmap, caption)
        }.onFailure {
            Toast.makeText(context, "No se pudo generar la imagen", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Generates a clean, editorial fintech PNG card displaying the daily rates
     * (USD BCV, EUR BCV, USDT) with official logo, spread indicator, and date.
     * Shares image-only (no extra text caption).
     */
    fun shareDailyRatesCard(
        context: Context,
        isDark: Boolean,
        usdBcv: Double,
        eurBcv: Double,
        usdt: Double,
        dateLabel: String,
        isTomorrowPreview: Boolean = false,
        customBrandName: String = "",
        isUltra: Boolean = false
    ) {
        runCatching {
            val width = 1080
            val height = 1180
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val bgTop = if (isDark) Color.parseColor("#060B12") else Color.parseColor("#F4FAF7")
            val bgBottom = if (isDark) Color.parseColor("#0D1926") else Color.parseColor("#E3F3EB")
            val cardBg = if (isDark) Color.parseColor("#111B27") else Color.WHITE
            val pillBg = if (isDark) Color.parseColor("#182636") else Color.parseColor("#E2F2EA")
            val textPrimary = if (isDark) Color.WHITE else Color.parseColor("#0F172A")
            val textSecondary = if (isDark) Color.parseColor("#94A3B8") else Color.parseColor("#475569")
            val emerald = Color.parseColor("#10B981")
            val emeraldLight = Color.parseColor("#34D399")
            val amber = Color.parseColor("#F59E0B")
            val sky = Color.parseColor("#38BDF8")

            // Background gradient + subtle ambient emerald glow top-right
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = android.graphics.RadialGradient(
                    width * 0.85f, 120f, 460f,
                    Color.argb(if (isDark) 52 else 36, 16, 185, 129),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)

            // Top Brand Header with official vector icon (or custom Ultra logo)
            val logoBoxRect = RectF(76f, 72f, 172f, 168f)
            val logoBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (isDark) Color.parseColor("#111E2D") else Color.WHITE }
            val logoBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = Color.argb(120, 16, 185, 129)
            }
            canvas.drawRoundRect(logoBoxRect, 26f, 26f, logoBoxPaint)
            canvas.drawRoundRect(logoBoxRect, 26f, 26f, logoBorderPaint)

            val customLogo = if (isUltra) getCustomBrandLogoFile(context)?.let {
                runCatching { BitmapFactory.decodeFile(it.absolutePath) }.getOrNull()
            } else null
            if (customLogo != null) {
                val dest = RectF(88f, 84f, 160f, 156f)
                val clipPath = Path().apply { addRoundRect(dest, 18f, 18f, Path.Direction.CW) }
                canvas.save()
                canvas.clipPath(clipPath)
                canvas.drawBitmap(customLogo, null, dest, Paint(Paint.ANTI_ALIAS_FLAG))
                canvas.restore()
                customLogo.recycle()
            } else {
                ContextCompat.getDrawable(context, R.drawable.ic_brand_mark)?.let { dr ->
                    dr.setBounds(90, 86, 158, 154)
                    dr.draw(canvas)
                }
            }

            val headerTitle = if (isUltra && customBrandName.isNotBlank()) customBrandName.trim() else "Tasa VE"
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 48f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isTomorrowPreview) amber else emeraldLight
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(headerTitle, 196f, 118f, titlePaint)
            canvas.drawText(
                if (isTomorrowPreview) "TASAS PRÓXIMO DÍA HÁBIL" else "TASAS DEL DÍA • VENEZUELA",
                196f,
                156f,
                subPaint
            )

            // Date pill on top right
            val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val dateTextW = datePaint.measureText(dateLabel)
            val pillW = (dateTextW + 44f).coerceAtLeast(160f)
            val pillRect = RectF(width - 76f - pillW, 92f, width - 76f, 150f)
            canvas.drawRoundRect(pillRect, 29f, 29f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pillBg })
            canvas.drawRoundRect(pillRect, 29f, 29f, logoBorderPaint)
            canvas.drawText(dateLabel, pillRect.centerX() - dateTextW / 2f, 130f, datePaint)

            // 3 Premium Rate Cards
            data class RowSpec(val symbol: String, val title: String, val tag: String, val value: String, val accent: Int)
            val rows = listOf(
                RowSpec("$", "Dólar BCV", "OFICIAL BCV", "Bs. ${VeNumberFormat.formatRate(usdBcv, 4)}", emerald),
                RowSpec("€", "Euro BCV", "OFICIAL BCV", "Bs. ${VeNumberFormat.formatRate(eurBcv, 4)}", sky),
                RowSpec("₮", "USDT", "REFERENCIA", "Bs. ${VeNumberFormat.formatRate(usdt, 2)}", amber)
            )

            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBg }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
            }
            val symPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 46f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondary
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 68f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            var topY = 224f
            rows.forEach { row ->
                val rect = RectF(76f, topY, width - 76f, topY + 236f)
                canvas.drawRoundRect(rect, 38f, 38f, cardPaint)
                borderPaint.color = Color.argb(95, Color.red(row.accent), Color.green(row.accent), Color.blue(row.accent))
                canvas.drawRoundRect(rect, 38f, 38f, borderPaint)

                // Circular currency emblem on left
                val cx = 156f
                val cy = topY + 118f
                canvas.drawCircle(
                    cx, cy, 46f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.argb(38, Color.red(row.accent), Color.green(row.accent), Color.blue(row.accent))
                    }
                )
                symPaint.color = row.accent
                canvas.drawText(row.symbol, cx, cy + 16f, symPaint)

                canvas.drawText(row.title, 232f, topY + 78f, labelPaint)

                // Tag pill top-right inside card
                tagPaint.color = row.accent
                val tw = tagPaint.measureText(row.tag)
                val tRect = RectF(width - 116f - tw - 28f, topY + 46f, width - 116f, topY + 86f)
                canvas.drawRoundRect(
                    tRect, 20f, 20f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.argb(30, Color.red(row.accent), Color.green(row.accent), Color.blue(row.accent))
                    }
                )
                canvas.drawText(row.tag, tRect.left + 14f, topY + 73f, tagPaint)

                valPaint.textSize = 68f
                fitTextSize(valPaint, row.value, width - 350f, minSize = 38f)
                canvas.drawText(row.value, 232f, topY + 178f, valPaint)
                topY += 264f
            }

            // Clean Spread Summary Strip + Discreet Footer
            if (usdBcv > 0.0 && usdt > 0.0) {
                val spreadPct = ((usdt - usdBcv) / usdBcv) * 100.0
                val spreadSign = if (spreadPct >= 0) "+" else ""
                val stripRect = RectF(76f, topY + 4f, width - 76f, topY + 74f)
                canvas.drawRoundRect(stripRect, 22f, 22f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pillBg })
                val stripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textSecondary
                    textSize = 24f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                canvas.drawText(
                    "Diferencia USDT vs. Dólar BCV:  $spreadSign${VeNumberFormat.formatMoney(spreadPct)}%",
                    width / 2f,
                    topY + 48f,
                    stripPaint
                )
            }

            val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondary
                textSize = 24f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val footerText = if (isUltra && customBrandName.isNotBlank()) {
                "${customBrandName.trim()} • Tasas referenciales"
            } else {
                "tasave.net"
            }
            canvas.drawText(footerText, width / 2f, height - 34f, footPaint)

            // Share image ONLY — zero extra text caption
            shareBitmap(context, bitmap, caption = "")
        }.onFailure {
            Toast.makeText(context, "No se pudo generar la tarjeta de tasas", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareBitmap(context: Context, bitmap: Bitmap, caption: String) {
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        // Clean previous temporary share cards to keep cache tiny
        dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(3)?.forEach { it.delete() }

        val outFile = File(dir, "tasave_card_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            if (caption.isNotBlank()) {
                putExtra(Intent.EXTRA_TEXT, caption)
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir tasas"))
    }
}
