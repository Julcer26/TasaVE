package com.julcer26.tasave.ultra

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.julcer26.tasave.ui.GlassTokens
import com.julcer26.tasave.ui.glassBlue
import com.julcer26.tasave.ui.glassBtn3d
import com.julcer26.tasave.ui.glassBtn3dAmber
import com.julcer26.tasave.ui.glassBtn3dEmerald
import com.julcer26.tasave.ui.glassCard
import com.julcer26.tasave.ui.glassWell
import com.julcer26.tasave.ui.primaryCtaEmerald
import com.julcer26.tasave.ui.theme.InterFont
import com.julcer26.tasave.ui.theme.PlusJakartaSans
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.julcer26.tasave.share.ShareCardGenerator
import com.julcer26.tasave.ads.TopBannerAd
import com.julcer26.tasave.ui.VeNumberFormat
import com.julcer26.tasave.ui.VenezuelanNumberVisualTransformation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class LedgerFilter(val label: String) {
    OWED_TO_ME("A favor"),
    I_OWE("Por entregar"),
    SETTLED("Listos")
}

@Composable
fun DebtLedgerTab(
    isDark: Boolean,
    isUltraUser: Boolean,
    isAdFreePassActive: Boolean,
    usdBcv: Double,
    eurBcv: Double,
    usdt: Double,
    entries: List<DebtLedgerEntry>,
    paymentProfiles: List<PaymentMethodProfile>,
    selectedProfileId: Long?,
    customBrandName: String,
    onAddEntry: (name: String, direction: DebtDirection, currency: DebtCurrency, amount: Double, note: String) -> Boolean,
    onEditEntry: (id: Long, name: String, direction: DebtDirection, currency: DebtCurrency, amount: Double, note: String) -> Unit,
    onAddPayment: (id: Long, amountInput: Double, paidInVes: Boolean, note: String) -> Boolean,
    onToggleSettled: (id: Long) -> Unit,
    onDeleteEntry: (id: Long) -> Unit,
    onOpenUltra: (triggerSource: String) -> Unit
) {
    val context = LocalContext.current
    val cardBg = if (isDark) Color(0xFF0F141D) else Color.White
    val subCardBg = if (isDark) Color(0xFF171C25) else Color(0xFFF1F5F9)
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0xFF2C303A) else Color(0x1F475569)
    val emerald = Color(0xFF10B981)
    val emeraldLight = Color(0xFF6FFBBE)
    val amber = Color(0xFFF59E0B)

    var selectedFilter by remember { mutableStateOf(LedgerFilter.OWED_TO_ME) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<DebtLedgerEntry?>(null) }
    var payingEntry by remember { mutableStateOf<DebtLedgerEntry?>(null) }

    val activeEntries = remember(entries) { entries.filter { !it.isSettled } }
    val owedToMeActive = remember(activeEntries) { activeEntries.filter { it.direction == DebtDirection.OWED_TO_ME } }
    val iOweActive = remember(activeEntries) { activeEntries.filter { it.direction == DebtDirection.I_OWE } }
    val settledEntries = remember(entries) { entries.filter { it.isSettled } }

    val totalOwedToMeVes = owedToMeActive.sumOf { it.remainingVes(usdBcv, eurBcv, usdt) }
    val totalOwedToMeUsd = owedToMeActive.sumOf { it.remainingUsdEquivalent(usdBcv, eurBcv, usdt) }
    val totalIOweVes = iOweActive.sumOf { it.remainingVes(usdBcv, eurBcv, usdt) }
    val totalIOweUsd = iOweActive.sumOf { it.remainingUsdEquivalent(usdBcv, eurBcv, usdt) }

    val visibleEntries = when (selectedFilter) {
        LedgerFilter.OWED_TO_ME -> owedToMeActive
        LedgerFilter.I_OWE -> iOweActive
        LedgerFilter.SETTLED -> settledEntries
    }

    val defaultProfile = remember(paymentProfiles, selectedProfileId) {
        paymentProfiles.firstOrNull { it.id == selectedProfileId } ?: paymentProfiles.firstOrNull()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TopBannerAd(
                isDark = isDark,
                isUltraUser = isUltraUser,
                isAdFreePassActive = isAdFreePassActive
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Saldos y Vueltos",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!isUltraUser) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0x1F10B981))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${activeEntries.size}/$FREE_LEDGER_ACTIVE_LIMIT",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = emeraldLight,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    modifier = Modifier
                        .glassBtn3dEmerald(isDark = isDark)
                        .clickable {
                            if (!isUltraUser && activeEntries.size >= FREE_LEDGER_ACTIVE_LIMIT) {
                                onOpenUltra("ledger_limit")
                            } else {
                                editingEntry = null
                                showAddDialog = true
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Agregar",
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) GlassTokens.EmeraldGlowText else Color.White,
                        maxLines = 1
                    )
                }
            }
        }

        // Balance Summary Card (A favor vs Por entregar)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LedgerSummaryTile(
                    title = "A favor (${owedToMeActive.size})",
                    primaryVes = "Bs. ${VeNumberFormat.formatMoney(totalOwedToMeVes)}",
                    secondaryUsd = "≈ $${VeNumberFormat.formatMoney(totalOwedToMeUsd)}",
                    accent = emeraldLight,
                    cardBg = cardBg,
                    borderCol = borderCol,
                    textSecondary = textSecondary,
                    onClick = { selectedFilter = LedgerFilter.OWED_TO_ME },
                    modifier = Modifier.weight(1f)
                )
                LedgerSummaryTile(
                    title = "Por entregar (${iOweActive.size})",
                    primaryVes = "Bs. ${VeNumberFormat.formatMoney(totalIOweVes)}",
                    secondaryUsd = "≈ $${VeNumberFormat.formatMoney(totalIOweUsd)}",
                    accent = amber,
                    cardBg = cardBg,
                    borderCol = borderCol,
                    textSecondary = textSecondary,
                    onClick = { selectedFilter = LedgerFilter.I_OWE },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Segmented Filter Pills (100% coherent Full-Pill inside Full-Pill Sunken Crystal Well)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassWell(isDark = isDark)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val counts = mapOf(
                    LedgerFilter.OWED_TO_ME to owedToMeActive.size,
                    LedgerFilter.I_OWE to iOweActive.size,
                    LedgerFilter.SETTLED to settledEntries.size
                )
                LedgerFilter.entries.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    val count = counts[filter] ?: 0
                    val pillMod = when {
                        !isSelected -> Modifier.clip(RoundedCornerShape(999.dp))
                        filter == LedgerFilter.OWED_TO_ME -> Modifier.glassBtn3dEmerald(isDark = isDark)
                        filter == LedgerFilter.I_OWE -> Modifier.glassBtn3dAmber(isDark = isDark)
                        else -> Modifier.glassBlue(isDark = isDark)
                    }
                    val activeTextColor = when (filter) {
                        LedgerFilter.OWED_TO_ME -> if (isDark) GlassTokens.EmeraldGlowText else Color.White
                        LedgerFilter.I_OWE -> amber
                        LedgerFilter.SETTLED -> Color(0xFF60A5FA)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(pillMod)
                            .clickable { selectedFilter = filter }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${filter.label} ($count)",
                            fontFamily = InterFont,
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) activeTextColor else textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Empty State or Entries
        if (visibleEntries.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cardBg)
                        .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                        .padding(horizontal = 20.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = emeraldLight,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = when (selectedFilter) {
                            LedgerFilter.OWED_TO_ME -> "Sin saldos a favor"
                            LedgerFilter.I_OWE -> "Sin vueltos por entregar"
                            LedgerFilter.SETTLED -> "Sin registros listos"
                        },
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Registra saldos en $, € o USDT; el monto en Bs. se actualiza solo.",
                        fontSize = 11.5.sp,
                        color = textSecondary,
                        textAlign = TextAlign.Center
                    )
                    if (selectedFilter != LedgerFilter.SETTLED) {
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = {
                                if (!isUltraUser && activeEntries.size >= FREE_LEDGER_ACTIVE_LIMIT) {
                                    onOpenUltra("ledger_limit")
                                } else {
                                    editingEntry = null
                                    showAddDialog = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, emerald.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = emeraldLight, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Registrar el primero",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = emeraldLight
                            )
                        }
                    }
                }
            }
        } else {
            items(visibleEntries, key = { it.id }) { entry ->
                DebtEntryCard(
                    isDark = isDark,
                    isUltraUser = isUltraUser,
                    entry = entry,
                    usdBcv = usdBcv,
                    eurBcv = eurBcv,
                    usdt = usdt,
                    onEdit = {
                        editingEntry = entry
                        showAddDialog = true
                    },
                    onDelete = { onDeleteEntry(entry.id) },
                    onShareReminder = {
                        shareDebtWhatsAppMessage(
                            context = context,
                            entry = entry,
                            usdBcv = usdBcv,
                            eurBcv = eurBcv,
                            usdt = usdt,
                            defaultProfile = defaultProfile
                        )
                    },
                    onAddPayment = {
                        if (!isUltraUser) {
                            onOpenUltra("ledger_payment")
                        } else {
                            payingEntry = entry
                        }
                    },
                    onToggleSettled = { onToggleSettled(entry.id) },
                    onSharePazYSalvo = {
                        if (!isUltraUser) {
                            onOpenUltra("ledger_receipt")
                        } else {
                            sharePazYSalvoText(
                                context = context,
                                entry = entry,
                                usdBcv = usdBcv,
                                eurBcv = eurBcv,
                                usdt = usdt,
                                brandName = customBrandName
                            )
                        }
                    }
                )
            }
        }

        // Contextual Ultra Upsell Card for Free users when they have at least 1 entry
        if (!isUltraUser) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isDark) Color(0x1FF59E0B) else Color(0x14F59E0B))
                        .border(1.dp, Color(0x4DF59E0B), RoundedCornerShape(16.dp))
                        .clickable { onOpenUltra("ledger_banner") }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = amber,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Saldos ilimitados y abonos parciales",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Con Ultra guarda registros sin límite, descuenta abonos en Bs. y comparte comprobantes.",
                            fontSize = 10.5.sp,
                            color = textSecondary
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddEditDebtDialog(
            isDark = isDark,
            initialDirection = when (selectedFilter) {
                LedgerFilter.I_OWE -> DebtDirection.I_OWE
                else -> DebtDirection.OWED_TO_ME
            },
            editingEntry = editingEntry,
            usdBcv = usdBcv,
            eurBcv = eurBcv,
            usdt = usdt,
            onSave = { name, dir, currency, amount, note ->
                val target = editingEntry
                if (target != null) {
                    onEditEntry(target.id, name, dir, currency, amount, note)
                    showAddDialog = false
                    editingEntry = null
                } else {
                    val added = onAddEntry(name, dir, currency, amount, note)
                    if (added) {
                        selectedFilter = if (dir == DebtDirection.OWED_TO_ME) LedgerFilter.OWED_TO_ME else LedgerFilter.I_OWE
                        showAddDialog = false
                    } else {
                        showAddDialog = false
                        onOpenUltra("ledger_limit")
                    }
                }
            },
            onDismiss = {
                showAddDialog = false
                editingEntry = null
            }
        )
    }

    payingEntry?.let { entry ->
        AddDebtPaymentDialog(
            isDark = isDark,
            entry = entry,
            usdBcv = usdBcv,
            eurBcv = eurBcv,
            usdt = usdt,
            onConfirmPayment = { amountInput, paidInVes, note ->
                onAddPayment(entry.id, amountInput, paidInVes, note)
                payingEntry = null
            },
            onDismiss = { payingEntry = null }
        )
    }
}

@Composable
private fun LedgerSummaryTile(
    title: String,
    primaryVes: String,
    secondaryUsd: String,
    accent: Color,
    cardBg: Color,
    borderCol: Color,
    textSecondary: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.dp, borderCol, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = primaryVes,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = secondaryUsd,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DebtEntryCard(
    isDark: Boolean,
    isUltraUser: Boolean,
    entry: DebtLedgerEntry,
    usdBcv: Double,
    eurBcv: Double,
    usdt: Double,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onShareReminder: () -> Unit,
    onAddPayment: () -> Unit,
    onToggleSettled: () -> Unit,
    onSharePazYSalvo: () -> Unit
) {
    val cardBg = if (isDark) Color(0xFF141821) else Color.White
    val subBg = if (isDark) Color(0xFF1D2330) else Color(0xFFF1F5F9)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0x2694A3B8) else Color(0x1F475569)
    val emerald = Color(0xFF10B981)
    val emeraldLight = Color(0xFF34D399)
    val amber = Color(0xFFF59E0B)

    val accent = when {
        entry.isSettled -> Color(0xFF60A5FA)
        entry.direction == DebtDirection.OWED_TO_ME -> emeraldLight
        else -> amber
    }

    val remainingVes = entry.remainingVes(usdBcv, eurBcv, usdt)
    val formattedOriginal = formatDebtCurrencyAmount(entry.currency, entry.originalAmount)
    val formattedRemaining = formatDebtCurrencyAmount(entry.currency, entry.remainingOriginal)
    val dateLabel = remember(entry.createdAtMs) {
        SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(entry.createdAtMs))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .border(1.dp, borderCol, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Row 1: Name + Currency Badge + Edit/Delete
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.personName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.direction.label} • $dateLabel",
                    fontSize = 10.sp,
                    color = textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = entry.currency.chipLabel,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                    maxLines = 1
                )
            }

            IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = textSecondary, modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar", tint = Color(0xFFEF4444), modifier = Modifier.size(17.dp))
            }
        }

        // Row 2: Live Amount Panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(subBg)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (entry.isSettled) "Monto completado" else if (entry.payments.isNotEmpty()) "Saldo restante" else "Monto base",
                    fontSize = 9.5.sp,
                    color = textSecondary,
                    maxLines = 1
                )
                Text(
                    text = if (entry.isSettled) formattedOriginal else formattedRemaining,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = if (entry.isSettled) "Estado" else "Hoy en bolívares",
                    fontSize = 9.5.sp,
                    color = textSecondary,
                    maxLines = 1
                )
                Text(
                    text = if (entry.isSettled) "Listo" else "Bs. ${VeNumberFormat.formatMoney(remainingVes)}",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Optional Note
        if (entry.note.isNotBlank()) {
            Text(
                text = entry.note,
                fontSize = 11.sp,
                color = textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Partial payments progress bar
        if (entry.payments.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Abonado: ${formatDebtCurrencyAmount(entry.currency, entry.paidOriginal)} de $formattedOriginal",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${entry.payments.size} abono${if (entry.payments.size == 1) "" else "s"}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
                LinearProgressIndicator(
                    progress = { entry.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = accent,
                    trackColor = borderCol
                )
            }
        }

        // Action Buttons Row (unified fintech pill hierarchy: 1 solid emerald CTA + clean neutral secondaries)
        if (!entry.isSettled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LedgerActionPill(
                    label = "Enviar",
                    icon = Icons.Default.Share,
                    accent = emerald,
                    filled = true,
                    isDark = isDark,
                    onClick = onShareReminder,
                    modifier = Modifier.weight(1.1f)
                )
                LedgerActionPill(
                    label = "Abonar",
                    icon = if (isUltraUser) Icons.Default.Payments else Icons.Default.Lock,
                    accent = amber,
                    filled = false,
                    isDark = isDark,
                    onClick = onAddPayment,
                    modifier = Modifier.weight(1f)
                )
                LedgerActionPill(
                    label = "Listo",
                    icon = Icons.Default.CheckCircle,
                    accent = emeraldLight,
                    filled = false,
                    isDark = isDark,
                    onClick = onToggleSettled,
                    modifier = Modifier.weight(0.9f)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LedgerActionPill(
                    label = if (isUltraUser) "Comprobante" else "Comprobante ★",
                    icon = if (isUltraUser) Icons.Default.Share else Icons.Default.Lock,
                    accent = emerald,
                    filled = true,
                    isDark = isDark,
                    onClick = onSharePazYSalvo,
                    modifier = Modifier.weight(1f)
                )
                LedgerActionPill(
                    label = "Reabrir",
                    icon = Icons.Default.Replay,
                    accent = textSecondary,
                    filled = false,
                    isDark = isDark,
                    onClick = onToggleSettled,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LedgerActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    filled: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neutralText = if (isDark) Color(0xFFECF0FE) else Color(0xFF0F172A)
    Row(
        modifier = modifier
            .height(38.dp)
            .then(
                if (filled) Modifier.primaryCtaEmerald()
                else Modifier.glassBtn3d(isDark = isDark)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (filled) GlassTokens.PrimaryCtaContent else accent,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSans,
            fontSize = 11.sp,
            fontWeight = if (filled) FontWeight.ExtraBold else FontWeight.Bold,
            color = if (filled) GlassTokens.PrimaryCtaContent else neutralText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AddEditDebtDialog(
    isDark: Boolean,
    initialDirection: DebtDirection,
    editingEntry: DebtLedgerEntry?,
    usdBcv: Double,
    eurBcv: Double,
    usdt: Double,
    onSave: (name: String, direction: DebtDirection, currency: DebtCurrency, amount: Double, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val dialogBg = if (isDark) Color(0xFF0E1117) else Color(0xFFF8FAFC)
    val subBg = if (isDark) Color(0xFF1D2330) else Color(0xFFF1F5F9)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0x2694A3B8) else Color(0x1F475569)
    val emerald = Color(0xFF10B981)
    val amber = Color(0xFFF59E0B)

    var direction by remember { mutableStateOf(editingEntry?.direction ?: initialDirection) }
    var personName by remember { mutableStateOf(editingEntry?.personName ?: "") }
    var currency by remember { mutableStateOf(editingEntry?.currency ?: DebtCurrency.USD_BCV) }
    var amountText by remember {
        mutableStateOf(
            editingEntry?.let { VeNumberFormat.toCanonicalFixed(it.originalAmount, 2) } ?: ""
        )
    }
    var note by remember { mutableStateOf(editingEntry?.note ?: "") }

    val parsedAmount = VeNumberFormat.parseFlexibleDouble(amountText) ?: 0.0
    val previewRate = when (currency) {
        DebtCurrency.USD_BCV -> usdBcv
        DebtCurrency.EUR_BCV -> eurBcv
        DebtCurrency.USDT -> usdt
        DebtCurrency.VES -> 1.0
    }
    val previewVes = if (currency == DebtCurrency.VES) parsedAmount else parsedAmount * previewRate
    val canSave = personName.trim().isNotBlank() && parsedAmount > 0.0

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
                    Text(
                        text = if (editingEntry != null) "Editar registro" else "Nuevo saldo o vuelto",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = textSecondary)
                    }
                }

                // Direction selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(subBg)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DebtDirection.entries.forEach { dir ->
                        val isSel = direction == dir
                        val accent = if (dir == DebtDirection.OWED_TO_ME) emerald else amber
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isSel) accent.copy(alpha = 0.20f) else Color.Transparent)
                                .border(
                                    width = if (isSel) 1.dp else 0.dp,
                                    color = if (isSel) accent else Color.Transparent,
                                    shape = RoundedCornerShape(9.dp)
                                )
                                .clickable { direction = dir }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dir.label,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isSel) accent else textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it.take(48) },
                    label = { Text("Persona o cliente") },
                    placeholder = { Text("Ej. María Pérez, Bodega...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Currency 4-chip selector
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Moneda de referencia",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DebtCurrency.entries.forEach { cur ->
                            val isSel = currency == cur
                            val accent = when (cur) {
                                DebtCurrency.USD_BCV -> emerald
                                DebtCurrency.EUR_BCV -> Color(0xFF60A5FA)
                                DebtCurrency.USDT -> amber
                                DebtCurrency.VES -> textPrimary
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) accent.copy(alpha = 0.18f) else subBg)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSel) accent else borderCol,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { currency = cur }
                                    .padding(vertical = 8.dp, horizontal = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cur.chipLabel,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isSel) accent else textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        VeNumberFormat.sanitizeEditableInput(raw, amountText, maxIntDigits = 10)?.let {
                            amountText = it
                        }
                    },
                    visualTransformation = VenezuelanNumberVisualTransformation,
                    label = { Text("Monto (${currency.symbol})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                if (parsedAmount > 0.0 && currency != DebtCurrency.VES && previewRate > 0.0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(emerald.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Equivalente hoy:", fontSize = 11.sp, color = textSecondary)
                        Text(
                            text = "Bs. ${VeNumberFormat.formatMoney(previewVes)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    label = { Text("Nota o concepto (opcional)") },
                    placeholder = { Text("Ej. Vuelto de compra, 2 empanadas...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { onSave(personName, direction, currency, parsedAmount, note) },
                    enabled = canSave,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = emerald, contentColor = Color(0xFF04130D))
                ) {
                    Text(
                        text = if (editingEntry != null) "Guardar cambios" else "Guardar registro",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun AddDebtPaymentDialog(
    isDark: Boolean,
    entry: DebtLedgerEntry,
    usdBcv: Double,
    eurBcv: Double,
    usdt: Double,
    onConfirmPayment: (amountInput: Double, paidInVes: Boolean, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val dialogBg = if (isDark) Color(0xFF0E1117) else Color(0xFFF8FAFC)
    val subBg = if (isDark) Color(0xFF1D2330) else Color(0xFFF1F5F9)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val borderCol = if (isDark) Color(0x2694A3B8) else Color(0x1F475569)
    val emerald = Color(0xFF10B981)

    var paidInVes by remember { mutableStateOf(entry.currency != DebtCurrency.VES) }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val rate = entry.rateFor(usdBcv, eurBcv, usdt)
    val inputVal = VeNumberFormat.parseFlexibleDouble(amountText) ?: 0.0
    val equivalentOriginal = when {
        entry.currency == DebtCurrency.VES -> inputVal
        paidInVes && rate > 0.0 -> inputVal / rate
        else -> inputVal
    }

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
                            text = "Registrar abono",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textPrimary
                        )
                        Text(
                            text = "${entry.personName} • Resta ${formatDebtCurrencyAmount(entry.currency, entry.remainingOriginal)}",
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

                if (entry.currency != DebtCurrency.VES) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(subBg)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            true to "Abonó en Bs.",
                            false to "Abonó en ${entry.currency.chipLabel}"
                        ).forEach { (isVesOpt, label) ->
                            val isSel = paidInVes == isVesOpt
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (isSel) emerald.copy(alpha = 0.20f) else Color.Transparent)
                                    .border(
                                        width = if (isSel) 1.dp else 0.dp,
                                        color = if (isSel) emerald else Color.Transparent,
                                        shape = RoundedCornerShape(9.dp)
                                    )
                                    .clickable { paidInVes = isVesOpt }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isSel) emerald else textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        VeNumberFormat.sanitizeEditableInput(raw, amountText, maxIntDigits = 10)?.let {
                            amountText = it
                        }
                    },
                    visualTransformation = VenezuelanNumberVisualTransformation,
                    label = { Text(if (paidInVes || entry.currency == DebtCurrency.VES) "Monto abonado (Bs.)" else "Monto abonado (${entry.currency.symbol})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                if (inputVal > 0.0 && entry.currency != DebtCurrency.VES && paidInVes && rate > 0.0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(emerald.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Descuenta del saldo:", fontSize = 11.sp, color = textSecondary)
                        Text(
                            text = formatDebtCurrencyAmount(entry.currency, equivalentOriginal),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(80) },
                    label = { Text("Referencia o nota (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { onConfirmPayment(inputVal, paidInVes, note) },
                    enabled = inputVal > 0.0,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = emerald, contentColor = Color(0xFF04130D))
                ) {
                    Text(
                        text = "Registrar abono",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

private fun formatDebtCurrencyAmount(currency: DebtCurrency, amount: Double): String {
    val formatted = VeNumberFormat.formatMoney(amount)
    return when (currency) {
        DebtCurrency.USD_BCV -> "$$formatted"
        DebtCurrency.EUR_BCV -> "€$formatted"
        DebtCurrency.USDT -> "$formatted USDT"
        DebtCurrency.VES -> "Bs. $formatted"
    }
}

private fun shareDebtWhatsAppMessage(
    context: Context,
    entry: DebtLedgerEntry,
    usdBcv: Double,
    eurBcv: Double,
    usdt: Double,
    defaultProfile: PaymentMethodProfile?
) {
    val remainingVes = entry.remainingVes(usdBcv, eurBcv, usdt)
    val amountStr = formatDebtCurrencyAmount(entry.currency, entry.remainingOriginal)
    val rate = entry.rateFor(usdBcv, eurBcv, usdt)

    val text = buildString {
        if (entry.direction == DebtDirection.OWED_TO_ME) {
            appendLine("Hola ${entry.personName}, te comparto el saldo actualizado al cambio de hoy:")
        } else {
            appendLine("Hola ${entry.personName}, te confirmo el vuelto/saldo pendiente al cambio de hoy:")
        }
        appendLine()
        appendLine("• Saldo pendiente: $amountStr")
        if (entry.currency != DebtCurrency.VES && rate > 0.0) {
            appendLine("• Equivalente hoy (${entry.currency.chipLabel}): Bs. ${VeNumberFormat.formatMoney(remainingVes)}")
        }
        if (entry.note.isNotBlank()) {
            appendLine("• Concepto: ${entry.note}")
        }
        if (entry.direction == DebtDirection.OWED_TO_ME && defaultProfile != null) {
            val autoPaste = defaultProfile.formatBankAutoPaste(
                amountVes = remainingVes,
                amountUsd = if (entry.currency != DebtCurrency.VES) entry.remainingOriginal else null
            )
            if (autoPaste.isNotBlank()) {
                appendLine()
                appendLine("Datos para ${defaultProfile.type.label}:")
                appendLine(autoPaste)
            }
        }
        appendLine()
        append("Calculado con Tasa VE (${ShareCardGenerator.WEB_URL})")
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir recordatorio"))
}

private fun sharePazYSalvoText(
    context: Context,
    entry: DebtLedgerEntry,
    usdBcv: Double,
    eurBcv: Double,
    usdt: Double,
    brandName: String
) {
    val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
    val header = if (brandName.isNotBlank()) brandName.uppercase(Locale.getDefault()) else "COMPROBANTE DE SALDO"
    val totalStr = formatDebtCurrencyAmount(entry.currency, entry.originalAmount)
    val totalVes = entry.originalVes(usdBcv, eurBcv, usdt)

    val text = buildString {
        appendLine(header)
        appendLine()
        appendLine("Persona: ${entry.personName}")
        appendLine("Monto completado: $totalStr")
        if (entry.currency != DebtCurrency.VES && totalVes > 0.0) {
            appendLine("Ref. del día: Bs. ${VeNumberFormat.formatMoney(totalVes)}")
        }
        if (entry.note.isNotBlank()) {
            appendLine("Concepto: ${entry.note}")
        }
        if (entry.payments.isNotEmpty()) {
            appendLine("Abonos registrados: ${entry.payments.size}")
        }
        appendLine("Fecha: $dateStr")
        appendLine("Estado: Completado")
        appendLine()
        append("Registro informativo generado con Tasa VE")
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir comprobante"))
}
