package com.julcer26.tasave.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.julcer26.tasave.ui.theme.InterFont
import com.julcer26.tasave.ui.theme.PlusJakartaSans

private data class WrittenGuideSection(
    val title: String,
    val accent: Color,
    val icon: ImageVector,
    val bullets: List<String>
)

@Composable
fun WrittenGuideDialog(
    isDark: Boolean,
    onDismiss: () -> Unit
) {
    val bgColor = if (isDark) Color(0xFF070A10) else Color(0xFFF4F5F3)
    val textPrimary = if (isDark) Color(0xFFECF0FE) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA7ABB7) else Color(0xFF475569)
    val dividerColor = if (isDark) Color(0x14FFFFFF) else Color(0x120F172A)

    val sections = remember {
        listOf(
            WrittenGuideSection(
                title = "1. Conversor y Semáforo de Brecha",
                accent = Color(0xFF10B981),
                icon = Icons.Default.CurrencyExchange,
                bullets = listOf(
                    "Toca BCV, EUR, USDT o COP para cambiar la tasa activa sin perder el monto escrito.",
                    "Usa el botón ↑↓ para invertir de bolívares a divisas o viceversa.",
                    "Con los íconos junto al resultado copias o compartes la conversión en 1 toque.",
                    "El banner de Brecha compara BCV vs USDT y calcula cuánto ahorras pagando en bolívares.",
                    "Si el BCV ya publicó la tasa del próximo día hábil, verás el botón para previsualizarla."
                )
            ),
            WrittenGuideSection(
                title = "2. Carrito de Compras",
                accent = Color(0xFF34D399),
                icon = Icons.Default.ShoppingCart,
                bullets = listOf(
                    "Agrega productos manualmente o usa Escanear para capturar precios con la cámara.",
                    "Fija tu presupuesto en $ o Bs. y vigila cuánto te queda disponible en tiempo real.",
                    "Activa IVA 16% o IGTF 3% y comparte el resumen por WhatsApp o en imagen."
                )
            ),
            WrittenGuideSection(
                title = "3. Negocio · Mis Cuentas",
                accent = Color(0xFFF59E0B),
                icon = Icons.Default.AccountBalance,
                bullets = listOf(
                    "Guarda tus cuentas (Pago Móvil, Transferencia, Zelle o Binance) y desliza entre ellas.",
                    "Toca el ícono del ojo si quieres ocultar tus datos sensibles en pantalla.",
                    "Presiona Copiar datos para pegar banco, cédula y teléfono en un toque o Compartir para enviarla al chat."
                )
            ),
            WrittenGuideSection(
                title = "4. Negocio · Venta y Vuelto",
                accent = Color(0xFF10B981),
                icon = Icons.Default.PointOfSale,
                bullets = listOf(
                    "Suma productos rápidos en tu Cuenta de Venta o escribe el total directo en dólares.",
                    "También puedes traer en 1 toque el total que ya tenías armado en el Carrito.",
                    "Agrega abonos en $, Bs., €, USDT o COP para calcular cuánto resta o cuánto vuelto entregar.",
                    "Presiona Compartir para generar la tarjeta PNG de cobro con el texto de tu cuenta."
                )
            ),
            WrittenGuideSection(
                title = "5. Negocio · Saldos y Vueltos",
                accent = Color(0xFF60A5FA),
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                bullets = listOf(
                    "Anota lo que te deben (A favor) o lo que debes entregar (Por entregar) en $, € o USDT.",
                    "El monto en bolívares se recalcula automáticamente con la tasa de cada día.",
                    "Registra abonos parciales, envía recordatorios por WhatsApp o marca la cuenta como Lista."
                )
            ),
            WrittenGuideSection(
                title = "6. Extras y Calendario Bancario BCV",
                accent = Color(0xFF34D399),
                icon = Icons.Default.CalendarMonth,
                bullets = listOf(
                    "En Extras tienes: Gráfica 7d, Dividir cuenta con amigos, Histórico BCV y Notificación fija.",
                    "Activa Aviso BCV para recibir una alerta apenas salga la nueva tasa oficial.",
                    "Abre el Calendario (ícono arriba en la barra) para ver feriados bancarios SUDEBAN y tasas por día."
                )
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .glassBtn3d(isDark = isDark, shape = CircleShape)
                        .tactileClickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "Guía de uso",
                    fontFamily = PlusJakartaSans,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(sections) { section ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassCard(isDark = isDark, shape = RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = section.icon,
                                contentDescription = null,
                                tint = section.accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = section.title,
                                fontFamily = PlusJakartaSans,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                        HorizontalDivider(color = dividerColor)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            section.bullets.forEach { bullet ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = section.accent
                                    )
                                    Text(
                                        text = bullet,
                                        fontFamily = InterFont,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        color = textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
