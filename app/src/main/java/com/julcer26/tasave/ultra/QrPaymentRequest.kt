package com.julcer26.tasave.ultra

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import com.julcer26.tasave.ui.GlassTokens
import com.julcer26.tasave.ui.amberEmeraldFrame
import com.julcer26.tasave.ui.glassBtn3d
import com.julcer26.tasave.ui.glassBtn3dEmerald
import com.julcer26.tasave.ui.glassWell
import com.julcer26.tasave.ui.theme.InterFont
import com.julcer26.tasave.ui.theme.PlusJakartaSans
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.julcer26.tasave.ui.VeNumberFormat
import com.julcer26.tasave.ui.VenezuelanNumberVisualTransformation
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class QrAmountCurrency(val chipLabel: String, val symbol: String) {
    USD_BCV("USD BCV", "$"),
    EUR_BCV("EUR BCV", "€"),
    USDT("USDT", "₮"),
    VES("Bs.", "Bs.")
}

object BankQrStorage {
    private fun qrFile(context: Context, profileId: Long): File =
        File(context.filesDir, "bank_qr_$profileId.png")

    fun loadBitmap(context: Context, profileId: Long): Bitmap? {
        val file = qrFile(context, profileId)
        if (!file.exists() || file.length() <= 0L) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    fun importFromUri(context: Context, profileId: Long, uri: Uri): Boolean {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false
            var sample = 1
            while ((bounds.outWidth / sample) > 1280 || (bounds.outHeight / sample) > 1280) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return false

            val outFile = qrFile(context, profileId)
            FileOutputStream(outFile).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            bmp.recycle()
            outFile.exists() && outFile.length() > 0L
        }.getOrDefault(false)
    }

    fun delete(context: Context, profileId: Long): Boolean {
        val file = qrFile(context, profileId)
        return !file.exists() || file.delete()
    }
}

fun filterTodaySales(sales: List<DailySaleRecord>): List<DailySaleRecord> {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val today = fmt.format(Date())
    return sales.filter { fmt.format(Date(it.timestampMs)) == today }
}

@Composable
fun QrPaymentRequestDialog(
    isDark: Boolean,
    paymentProfiles: List<PaymentMethodProfile>,
    initialProfileId: Long?,
    initialAmountUsd: Double?,
    initialConcept: String = "",
    initialItemsCount: Int = 1,
    usdBcv: Double,
    eurBcv: Double,
    usdt: Double,
    customBrandName: String,
    onSaleRegistered: (amountVes: Double, amountUsd: Double, summary: String, itemsCount: Int, profileLabel: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dialogBg = if (isDark) Color(0xFF07090D) else Color(0xFFF8FAFC)
    val cardBg = if (isDark) Color(0xFF0F141D) else Color.White
    val subBg = if (isDark) Color(0xFF171C25) else Color(0xFFF1F5F9)
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0x1CFFFFFF) else Color(0x1F475569)
    val emerald = GlassTokens.EmeraldAccent
    val emeraldLight = GlassTokens.EmeraldAccent

    val pagoMovilProfiles = remember(paymentProfiles) {
        paymentProfiles.filter { it.type == PaymentMethodType.PAGO_MOVIL }
    }
    var selectedProfileId by remember(pagoMovilProfiles, initialProfileId) {
        mutableStateOf(
            pagoMovilProfiles.firstOrNull { it.id == initialProfileId }?.id
                ?: pagoMovilProfiles.firstOrNull()?.id
        )
    }
    val selectedProfile = pagoMovilProfiles.firstOrNull { it.id == selectedProfileId }

    var qrRevision by remember { mutableIntStateOf(0) }
    val bankQrBitmap = remember(selectedProfile?.id, qrRevision) {
        selectedProfile?.let { BankQrStorage.loadBitmap(context, it.id)?.asImageBitmap() }
    }

    val qrPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val prof = selectedProfile
        if (uri != null && prof != null) {
            val ok = BankQrStorage.importFromUri(context, prof.id, uri)
            if (ok) {
                qrRevision += 1
                Toast.makeText(context, "QR bancario guardado en ${prof.displayTitle()}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "No se pudo cargar esa imagen.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    var currency by remember { mutableStateOf(QrAmountCurrency.USD_BCV) }
    var amountText by remember {
        mutableStateOf(
            if (initialAmountUsd != null && initialAmountUsd > 0.005) {
                VeNumberFormat.toCanonicalFixed(initialAmountUsd, 2)
            } else ""
        )
    }
    var concept by remember { mutableStateOf(initialConcept) }

    val parsedAmount = VeNumberFormat.parseFlexibleDouble(amountText) ?: 0.0
    val activeRate = when (currency) {
        QrAmountCurrency.USD_BCV -> usdBcv
        QrAmountCurrency.EUR_BCV -> eurBcv
        QrAmountCurrency.USDT -> usdt
        QrAmountCurrency.VES -> 1.0
    }
    val calculatedVes = when {
        parsedAmount <= 0.0 -> null
        currency == QrAmountCurrency.VES -> parsedAmount
        activeRate > 0.0 -> parsedAmount * activeRate
        else -> null
    }
    val calculatedUsd = when {
        parsedAmount <= 0.0 -> 0.0
        currency == QrAmountCurrency.USD_BCV -> parsedAmount
        currency == QrAmountCurrency.USDT -> parsedAmount
        currency == QrAmountCurrency.EUR_BCV -> if (usdBcv > 0.0 && eurBcv > 0.0) (parsedAmount * eurBcv) / usdBcv else parsedAmount
        else -> if (usdBcv > 0.0) parsedAmount / usdBcv else 0.0
    }
    val foreignSubtitle = if (parsedAmount > 0.0 && currency != QrAmountCurrency.VES) {
        "${currency.symbol}${VeNumberFormat.formatMoney(parsedAmount)} (${currency.chipLabel})"
    } else null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .border(1.dp, borderCol, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = dialogBg)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cobro con Pago Móvil",
                            fontFamily = PlusJakartaSans,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "Muestra esta pantalla al cliente",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .glassBtn3d(isDark = isDark, shape = CircleShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = textSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                if (selectedProfile == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardBg)
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = emeraldLight,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Primero agrega un perfil de Pago Móvil",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Guarda tu banco en Cuentas → Mis Perfiles para mostrar tu QR oficial en caja.",
                            fontSize = 11.sp,
                            color = textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    if (pagoMovilProfiles.size > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pagoMovilProfiles.forEach { prof ->
                                val isSel = prof.id == selectedProfile.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSel) emerald.copy(alpha = 0.20f) else subBg)
                                        .border(
                                            1.dp,
                                            if (isSel) emerald else borderCol,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedProfileId = prof.id }
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = prof.displayTitle(),
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSel) emeraldLight else textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Hero Amount Block (Frameless, huge emerald Bs.)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (customBrandName.isNotBlank()) {
                            Text(
                                text = customBrandName,
                                fontFamily = PlusJakartaSans,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Monto exacto a pagar",
                            fontFamily = InterFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = textSecondary
                        )
                        if (calculatedVes != null) {
                            Text(
                                text = "Bs. ${VeNumberFormat.formatMoney(calculatedVes)}",
                                fontFamily = PlusJakartaSans,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.8).sp,
                                color = emerald,
                                maxLines = 1
                            )
                            val pillSubtitle = buildString {
                                if (foreignSubtitle != null) append(foreignSubtitle)
                                if (initialItemsCount > 1) {
                                    if (isNotEmpty()) append(" · ")
                                    append("$initialItemsCount ítems")
                                }
                            }
                            if (pillSubtitle.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .glassWell(isDark = isDark)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = pillSubtitle,
                                        fontFamily = InterFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = textSecondary
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Escribe el monto abajo para mostrarlo en grande",
                                fontFamily = InterFont,
                                fontSize = 11.sp,
                                color = textSecondary
                            )
                        }
                    }

                    // Counter display card: Official Bank QR inside Stitch Amber-to-Emerald Frame
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .amberEmeraldFrame(isDark = isDark, shape = RoundedCornerShape(22.dp))
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (bankQrBitmap != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = bankQrBitmap,
                                    contentDescription = "QR oficial del banco",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(215.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .clip(CircleShape)
                                        .background(Color(0xCC0F172A))
                                        .clickable {
                                            qrPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .padding(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Cambiar QR",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassWell(isDark = isDark, shape = RoundedCornerShape(16.dp))
                                    .clickable {
                                        qrPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .padding(horizontal = 16.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = emerald,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "Cargar QR oficial de tu banco",
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Sube una sola vez la imagen de \"Mi QR\" (Suiche 7B / Banesco / BDV / Mercantil) para que tus clientes escaneen directo desde su banco.",
                                    fontFamily = InterFont,
                                    fontSize = 11.sp,
                                    color = textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(emerald)
                            )
                            Text(
                                text = "QR oficial · ${selectedProfile.formattedBank()}",
                                fontFamily = InterFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Copyable Bank Details Strip inside Sunken Glass-Well
                    val bankCopySummary = "${selectedProfile.formattedBank()} · ${selectedProfile.formattedDoc()} · ${selectedProfile.formattedPhone()}"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassWell(isDark = isDark)
                            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = bankCopySummary,
                            fontFamily = InterFont,
                            fontSize = 11.sp,
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .glassBtn3d(isDark = isDark, shape = CircleShape)
                                .clickable {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Pago Móvil", bankCopySummary))
                                    Toast.makeText(context, "Datos copiados", Toast.LENGTH_SHORT).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copiar datos",
                                tint = emerald,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Currency selector inside sunken glass-well
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassWell(isDark = isDark)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        QrAmountCurrency.entries.forEach { cur ->
                            val isSel = currency == cur
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (isSel) Modifier.glassBtn3dEmerald(isDark = isDark)
                                        else Modifier.clip(RoundedCornerShape(999.dp))
                                    )
                                    .clickable { currency = cur }
                                    .padding(vertical = 7.dp, horizontal = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cur.chipLabel,
                                    fontFamily = InterFont,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) (if (isDark) GlassTokens.EmeraldGlowText else Color.White) else textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { raw ->
                                VeNumberFormat.sanitizeEditableInput(raw, amountText, maxIntDigits = 10)?.let {
                                    amountText = it
                                }
                            },
                            visualTransformation = VenezuelanNumberVisualTransformation,
                            label = { Text("Monto (${currency.symbol})", maxLines = 1) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = concept,
                            onValueChange = { concept = it.take(80) },
                            label = { Text("Detalle", maxLines = 1) },
                            placeholder = { Text("Opcional") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Twin CTAs inside Sunken Crystal Tray (Registrar venta + Compartir)
                    val canRegister = calculatedVes != null && calculatedVes > 0.005
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassWell(isDark = isDark)
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1.4f)
                                .then(
                                    if (canRegister) Modifier.glassBtn3dEmerald(isDark = isDark)
                                    else Modifier.glassBtn3d(isDark = isDark)
                                )
                                .clickable(enabled = canRegister) {
                                    val ves = calculatedVes ?: return@clickable
                                    val summaryText = concept.trim().ifBlank {
                                        if (initialItemsCount > 1) "$initialItemsCount productos" else "Venta en caja"
                                    }
                                    onSaleRegistered(
                                        ves,
                                        calculatedUsd,
                                        summaryText,
                                        initialItemsCount,
                                        selectedProfile.displayTitle()
                                    )
                                    Toast.makeText(context, "Venta registrada en tu resumen de hoy", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                }
                                .padding(vertical = 11.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (canRegister) (if (isDark) GlassTokens.EmeraldGlowText else Color.White) else textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Registrar venta",
                                fontFamily = PlusJakartaSans,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (canRegister) (if (isDark) GlassTokens.EmeraldGlowText else Color.White) else textSecondary,
                                maxLines = 1
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .glassBtn3d(isDark = isDark)
                                .clickable {
                                    val shareMsg = buildString {
                                        appendLine("*Datos de Pago Móvil*")
                                        appendLine("Banco: ${selectedProfile.formattedBank()}")
                                        appendLine("CI/RIF: ${selectedProfile.formattedDoc()}")
                                        appendLine("Teléfono: ${selectedProfile.formattedPhone()}")
                                        if (calculatedVes != null) {
                                            appendLine("Monto: Bs. ${VeNumberFormat.formatMoney(calculatedVes)}")
                                        }
                                    }.trim()
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareMsg)
                                    }
                                    context.startActivity(Intent.createChooser(send, "Compartir datos de cobro"))
                                }
                                .padding(vertical = 11.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = null,
                                tint = textPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Compartir",
                                fontFamily = PlusJakartaSans,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailySalesSummaryStrip(
    isDark: Boolean,
    todaySales: List<DailySaleRecord>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (todaySales.isEmpty()) return
    val totalUsd = todaySales.sumOf { it.amountUsd }
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val hairline = if (isDark) GlassTokens.HairlineDark else GlassTokens.HairlineLight

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(GlassTokens.EmeraldAccent)
                )
                Text(
                    text = "Hoy · ${todaySales.size} ${if (todaySales.size == 1) "venta" else "ventas"}",
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary,
                    maxLines = 1
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "$ ${VeNumberFormat.formatMoney(totalUsd)}",
                    fontFamily = PlusJakartaSans,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = GlassTokens.EmeraldAccent,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .glassBtn3d(isDark = isDark)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Registro",
                        fontFamily = InterFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = hairline)
    }
}

@Composable
fun DailySalesLogDialog(
    isDark: Boolean,
    todaySales: List<DailySaleRecord>,
    onDeleteSale: (Long) -> Unit,
    onClearToday: () -> Unit,
    onDismiss: () -> Unit
) {
    val dialogBg = if (isDark) Color(0xFF0E1117) else Color(0xFFF8FAFC)
    val cardBg = if (isDark) Color(0xFF161B24) else Color.White
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0x2694A3B8) else Color(0x1F475569)
    val emeraldLight = Color(0xFF34D399)

    val totalVes = todaySales.sumOf { it.amountVes }
    val totalUsd = todaySales.sumOf { it.amountUsd }
    val timeFmt = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .border(1.dp, borderCol, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = dialogBg)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Registro de ventas de hoy",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "${todaySales.size} venta${if (todaySales.size == 1) "" else "s"} registrada${if (todaySales.size == 1) "" else "s"}",
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textSecondary)
                    }
                }

                // Total del día
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(cardBg)
                        .border(1.dp, borderCol, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total hoy (Bs.)", fontSize = 10.sp, color = textSecondary)
                        Text(
                            text = "Bs. ${VeNumberFormat.formatMoney(totalVes)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = emeraldLight
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Equiv. USD", fontSize = 10.sp, color = textSecondary)
                        Text(
                            text = "$${VeNumberFormat.formatMoney(totalUsd)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }
                }

                if (todaySales.isEmpty()) {
                    Text(
                        text = "Aún no has registrado ventas hoy.",
                        fontSize = 12.sp,
                        color = textSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    todaySales.forEach { sale ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(cardBg)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sale.itemsSummary.ifBlank { "Venta en caja" },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${timeFmt.format(Date(sale.timestampMs))}${if (sale.profileLabel.isNotBlank()) " • ${sale.profileLabel}" else ""}",
                                    fontSize = 10.sp,
                                    color = textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Bs. ${VeNumberFormat.formatMoney(sale.amountVes)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = emeraldLight
                                )
                                Text(
                                    text = "$${VeNumberFormat.formatMoney(sale.amountUsd)}",
                                    fontSize = 10.sp,
                                    color = textSecondary
                                )
                            }
                            IconButton(
                                onClick = { onDeleteSale(sale.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Eliminar",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onClearToday) {
                            Text("Limpiar día", color = Color(0xFFEF4444), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
