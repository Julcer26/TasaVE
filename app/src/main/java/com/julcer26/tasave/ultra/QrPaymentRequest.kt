package com.julcer26.tasave.ultra

import android.content.Context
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
    val dialogBg = if (isDark) Color(0xFF0E1117) else Color(0xFFF8FAFC)
    val cardBg = if (isDark) Color(0xFF161B24) else Color.White
    val subBg = if (isDark) Color(0xFF1D2330) else Color(0xFFF1F5F9)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0x2694A3B8) else Color(0x1F475569)
    val emerald = Color(0xFF10B981)
    val emeraldLight = Color(0xFF34D399)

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
                            text = "Mostrar QR en caja",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "Tu QR oficial del banco + monto exacto en Bs.",
                            fontSize = 10.5.sp,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textSecondary)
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

                    // Counter display card (Official Bank QR + Big Amount)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (customBrandName.isNotBlank()) {
                            Text(
                                text = customBrandName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (bankQrBitmap != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = bankQrBitmap,
                                    contentDescription = "QR oficial del banco",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(225.dp)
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
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(subBg)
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
                                    tint = emeraldLight,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "Cargar QR oficial de tu banco",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Sube una sola vez la imagen de \"Mi QR\" (Suiche 7B / Banesco / BDV / Mercantil) para que tus clientes escaneen directo desde su banco.",
                                    fontSize = 10.5.sp,
                                    color = textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        if (calculatedVes != null) {
                            Text(
                                text = "Bs. ${VeNumberFormat.formatMoney(calculatedVes)}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = emeraldLight,
                                maxLines = 1
                            )
                            if (foreignSubtitle != null) {
                                Text(
                                    text = foreignSubtitle,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textSecondary
                                )
                            }
                        } else {
                            Text(
                                text = "Escribe el monto abajo para mostrarlo en grande",
                                fontSize = 11.sp,
                                color = textSecondary
                            )
                        }

                        Text(
                            text = "${selectedProfile.formattedBank()} • ${selectedProfile.formattedDoc()} • ${selectedProfile.formattedPhone()}",
                            fontSize = 10.5.sp,
                            color = textSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Currency selector + Amount & Concept inputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QrAmountCurrency.entries.forEach { cur ->
                            val isSel = currency == cur
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) emerald.copy(alpha = 0.18f) else subBg)
                                    .border(
                                        1.dp,
                                        if (isSel) emerald else borderCol,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { currency = cur }
                                    .padding(vertical = 7.dp, horizontal = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cur.chipLabel,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) emeraldLight else textSecondary,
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

                    Button(
                        onClick = {
                            val ves = calculatedVes ?: return@Button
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
                        },
                        enabled = calculatedVes != null && calculatedVes > 0.005,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = emerald, contentColor = Color(0xFF04130D)),
                        contentPadding = PaddingValues(vertical = 11.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Registrar venta de hoy",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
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
    val totalVes = todaySales.sumOf { it.amountVes }
    val totalUsd = todaySales.sumOf { it.amountUsd }
    val cardBg = if (isDark) Color(0xFF121620) else Color.White
    val borderCol = if (isDark) Color(0x2610B981) else Color(0x26059669)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val emeraldLight = Color(0xFF34D399)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .border(1.dp, borderCol, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.PointOfSale,
            contentDescription = null,
            tint = emeraldLight,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "Ventas hoy (${todaySales.size}):",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = textSecondary,
            maxLines = 1
        )
        Text(
            text = "Bs. ${VeNumberFormat.formatMoney(totalVes)} ($${VeNumberFormat.formatMoney(totalUsd)})",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Ver detalle",
            tint = textSecondary,
            modifier = Modifier.size(16.dp)
        )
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
