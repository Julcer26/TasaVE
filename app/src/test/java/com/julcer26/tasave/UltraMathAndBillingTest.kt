package com.julcer26.tasave.ultra

import com.julcer26.tasave.billing.BillingManager
import com.julcer26.tasave.data.DolarVzlaBcvResponse
import com.julcer26.tasave.data.DolarVzlaBcvSnapshot
import com.julcer26.tasave.data.DolarVzlaChangePct
import com.julcer26.tasave.data.TasaVeRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UltraMathAndBillingTest {

    @Test
    fun calculateCartSummary_appliesIvaAndIgtfAndCurrenciesCorrectly() {
        val items = listOf(
            CartItem(id = 1L, name = "Harina", unitPriceUsd = 2.50, quantity = 2), // $5.00
            CartItem(id = 2L, name = "Café", unitPriceUsd = 5.00, quantity = 1)    // $5.00
        )
        // Subtotal = $10.00
        // +16% IVA = $1.60 -> $11.60
        // +3% IGTF over (Subtotal + IVA) = $11.60 * 0.03 = $0.348 -> Total = $11.948
        val summary = UltraMath.calculateCartSummary(
            items = items,
            applyIva = true,
            applyIgtf = true,
            usdRate = 45.0,
            eurRate = 50.0,
            usdtRate = 55.0
        )

        assertEquals(10.0, summary.subtotalUsd, 0.0001)
        assertEquals(1.60, summary.ivaUsd, 0.0001)
        assertEquals(0.348, summary.igtfUsd, 0.0001)
        assertEquals(11.948, summary.totalUsd, 0.0001)
        assertEquals(11.948 * 45.0, summary.totalVes, 0.001)
        assertEquals((11.948 * 45.0) / 50.0, summary.totalEur, 0.001)
        assertEquals((11.948 * 45.0) / 55.0, summary.totalUsdt, 0.001)
    }

    @Test
    fun calculateSpreadPercent_computesSpreadAndHandlesZeroBase() {
        assertEquals(20.0, UltraMath.calculateSpreadPercent(higherRate = 60.0, baseRate = 50.0), 0.0001)
        assertEquals(0.0, UltraMath.calculateSpreadPercent(higherRate = 60.0, baseRate = 0.0), 0.0001)
    }

    @Test
    fun calculateMixedPayment_computesRemainingAndChange() {
        // Total $25.00 at Bs. 50.00 = Bs. 1,250.00
        // Paid $10.00 cash + Bs. 250.00 ($5.00) = $15.00 -> Remaining $10.00 / Bs. 500.00
        val remainingResult = UltraMath.calculateMixedPayment(
            totalUsd = 25.0,
            paidUsdCash = 10.0,
            paidVes = 250.0,
            rate = 50.0
        )
        assertEquals(10.0, remainingResult.remainingUsd, 0.0001)
        assertEquals(500.0, remainingResult.remainingVes, 0.0001)
        assertEquals(0.0, remainingResult.changeUsd, 0.0001)
        assertEquals(0.0, remainingResult.changeVes, 0.0001)

        // Paid $20.00 cash + Bs. 500.00 ($10.00) = $30.00 -> Change $5.00 / Bs. 250.00
        val changeResult = UltraMath.calculateMixedPayment(
            totalUsd = 25.0,
            paidUsdCash = 20.0,
            paidVes = 500.0,
            rate = 50.0
        )
        assertEquals(0.0, changeResult.remainingUsd, 0.0001)
        assertEquals(0.0, changeResult.remainingVes, 0.0001)
        assertEquals(5.0, changeResult.changeUsd, 0.0001)
        assertEquals(250.0, changeResult.changeVes, 0.0001)
    }

    @Test
    fun calculateMixedPaymentMultiCurrency_convertsAllCurrenciesAccurately() {
        // Total $100 @ USD BCV 50 -> Bs. 5.000
        // Deposits:
        //   $20 USD       = Bs. 1.000
        //   Bs. 500 VES   = Bs. 500
        //   €10 EUR @ 55  = Bs. 550
        //   10 USDT @ 60  = Bs. 600
        //   40.000 COP (@4000 COP/$ = $10 BCV) = Bs. 500
        // Total paid = Bs. 3.150 ($63 equiv) -> Remaining = Bs. 1.850 ($37)
        val res = UltraMath.calculateMixedPaymentMultiCurrency(
            totalUsd = 100.0,
            deposits = listOf(
                PaymentDepositCurrency.USD to 20.0,
                PaymentDepositCurrency.VES to 500.0,
                PaymentDepositCurrency.EUR to 10.0,
                PaymentDepositCurrency.USDT to 10.0,
                PaymentDepositCurrency.COP to 40_000.0
            ),
            checkoutRate = 50.0,
            usdBcvRate = 50.0,
            eurBcvRate = 55.0,
            usdtRate = 60.0,
            copPerUsd = 4000.0
        )
        assertEquals(3150.0, res.paidVes, 0.01)
        assertEquals(63.0, res.paidForeignUsd, 0.01)
        assertEquals(1850.0, res.remainingVes, 0.01)
        assertEquals(37.0, res.remainingUsd, 0.01)
        assertEquals(0.0, res.changeUsd, 0.001)
    }

    @Test
    fun billingEntitlements_ultraAndDebugOverridesWork() {
        // Production entitlements
        assertFalse(
            BillingManager.resolveEffectiveUltraEntitlement(
                purchasedUltra = false,
                isDebugBuild = false,
                debugTier = UserTier.ULTRA
            )
        )
        assertTrue(
            BillingManager.resolveEffectiveUltraEntitlement(
                purchasedUltra = true,
                isDebugBuild = false,
                debugTier = UserTier.FREE
            )
        )

        // Debug overrides
        assertFalse(BillingManager.resolveEffectiveUltraEntitlement(true, true, UserTier.FREE))
        assertTrue(BillingManager.resolveEffectiveUltraEntitlement(false, true, UserTier.ULTRA))
    }

    @Test
    fun filterSnapshotsForRange_filtersByDaysAndHandlesSparsePoints() {
        val dayMs = 24L * 60L * 60L * 1000L
        val now = 1_700_000_000_000L
        val snapshots = listOf(
            RateSnapshot(now - 100 * dayMs, "D-100", 36.0, 39.0, 40.0),
            RateSnapshot(now - 20 * dayMs, "D-20", 40.0, 43.0, 46.0),
            RateSnapshot(now - 5 * dayMs, "D-5", 42.0, 45.0, 49.0),
            RateSnapshot(now - 12L * 3600_000L, "12h", 44.0, 47.0, 51.0),
            RateSnapshot(now, "Hoy", 45.0, 48.0, 52.0)
        )

        val d1 = UltraMath.filterSnapshotsForRange(snapshots, TrendRange.D1, now)
        assertEquals(2, d1.size)
        assertEquals("12h", d1.first().label)
        assertEquals("Hoy", d1.last().label)

        val w1 = UltraMath.filterSnapshotsForRange(snapshots, TrendRange.W1, now)
        assertEquals(3, w1.size)
        assertEquals("D-5", w1.first().label)

        val all = UltraMath.filterSnapshotsForRange(snapshots, TrendRange.ALL, now)
        assertEquals(5, all.size)

        // Sparse points: if 1D only has 1 point within 24h, fallback keeps last 2 points so chart draws a segment
        val sparse = listOf(
            RateSnapshot(now - 10 * dayMs, "D-10", 40.0, 43.0, 45.0),
            RateSnapshot(now, "Hoy", 45.0, 48.0, 52.0)
        )
        val d1Sparse = UltraMath.filterSnapshotsForRange(sparse, TrendRange.D1, now)
        assertEquals(2, d1Sparse.size)
    }

    @Test
    fun paymentProfileFormattingAndBanksCatalogAreValid() {
        val codes = VENEZUELAN_BANKS.map { it.code }
        assertEquals(codes.size, codes.distinct().size)
        assertTrue(codes.all { it.length == 4 && it.all(Char::isDigit) })
        assertTrue(VENEZUELAN_BANKS.any { it.code == "0134" && it.name.contains("Banesco") })

        val profile = PaymentMethodProfile(
            id = 1L,
            alias = "Mi Comercio",
            type = PaymentMethodType.PAGO_MOVIL,
            bankCode = "0134",
            bankName = "Banesco",
            docPrefix = "J",
            docNumber = "123456789",
            phonePrefix = "0412",
            phoneNumber = "5551234"
        )
        assertEquals("0134 - Banesco", profile.formattedBank())
        assertEquals("J-123456789", profile.formattedDoc())
        assertEquals("0412-5551234", profile.formattedPhone())
        assertEquals("Mi Comercio", profile.displayTitle())
        assertEquals("Extras", AppTab.MARKET.label)
        assertEquals("Perfiles", AppTab.CHECKOUT.label)

        val zelleProfile = PaymentMethodProfile(
            id = 2L,
            type = PaymentMethodType.ZELLE,
            accountHolder = "Comercio VE",
            digitalIdentifier = "pagos@ejemplo.com"
        )
        assertEquals("Zelle • Comercio VE", zelleProfile.displayTitle())

        val binanceProfile = PaymentMethodProfile(
            id = 3L,
            type = PaymentMethodType.BINANCE,
            digitalIdentifier = "987654321"
        )
        assertEquals("Binance Pay • 987654321", binanceProfile.displayTitle())
    }

    @Test
    fun percentModifierComputesAccurately() {
        assertEquals(90.0, UltraMath.applyPercentModifier(100.0, -10.0), 0.0001)
        assertEquals(116.0, UltraMath.applyPercentModifier(100.0, 16.0), 0.0001)
        assertEquals(103.0, UltraMath.applyPercentModifier(100.0, 3.0), 0.0001)
        assertEquals(0.0, UltraMath.applyPercentModifier(0.0, 16.0), 0.0001)
    }

    @Test
    fun freemiumCartAndProfileGatesEnforceFreeLimitsAndAllowUltraUnlimited() {
        assertTrue(UltraMath.canAddCartItem(currentDistinctCount = 0, isUltraUser = false))
        assertTrue(UltraMath.canAddCartItem(currentDistinctCount = 4, isUltraUser = false))
        assertFalse(UltraMath.canAddCartItem(currentDistinctCount = 5, isUltraUser = false))
        assertTrue(UltraMath.canAddCartItem(currentDistinctCount = 25, isUltraUser = true))

        assertTrue(UltraMath.canAddPaymentProfile(currentCount = 0, isUltraUser = false))
        assertTrue(UltraMath.canAddPaymentProfile(currentCount = 1, isUltraUser = false))
        assertTrue(UltraMath.canAddPaymentProfile(currentCount = 10, isUltraUser = false))
        assertTrue(UltraMath.canAddPaymentProfile(currentCount = 10, isUltraUser = true))
    }

    @Test
    fun resolveBcvTodayAndNext_splitsFutureRateAndCurrentTodayRate() {
        val futureResponse = DolarVzlaBcvResponse(
            current = DolarVzlaBcvSnapshot(date = "2026-11-19", usd = 49.1234, eur = 53.5678),
            previous = DolarVzlaBcvSnapshot(date = "2026-11-18", usd = 48.5000, eur = 52.8000),
            changePercentage = DolarVzlaChangePct(usd = 1.28, eur = 1.45)
        )
        val split = TasaVeRepository.resolveBcvTodayAndNext(
            bcvResp = futureResponse,
            fallbackUsd = 48.0,
            fallbackEur = 52.0,
            todayIso = "2026-11-18"
        )
        assertEquals(48.5000, split.todayUsd, 0.0001)
        assertEquals(52.8000, split.todayEur, 0.0001)
        assertEquals("2026-11-18", split.todayEffectiveIso)
        assertNotNull(split.nextUsd)
        assertEquals(49.1234, split.nextUsd!!, 0.0001)
        assertEquals(53.5678, split.nextEur!!, 0.0001)
        assertEquals("2026-11-19", split.nextEffectiveIso)
        assertEquals(1.28, split.usdChangePct!!, 0.001)

        val currentResponse = DolarVzlaBcvResponse(
            current = DolarVzlaBcvSnapshot(date = "2026-11-18", usd = 48.5000, eur = 52.8000),
            previous = DolarVzlaBcvSnapshot(date = "2026-11-17", usd = 48.1000, eur = 52.4000),
            changePercentage = DolarVzlaChangePct(usd = 0.83, eur = 0.76)
        )
        val sameDay = TasaVeRepository.resolveBcvTodayAndNext(
            bcvResp = currentResponse,
            fallbackUsd = 48.0,
            fallbackEur = 52.0,
            todayIso = "2026-11-18"
        )
        assertEquals(48.5000, sameDay.todayUsd, 0.0001)
        assertEquals(52.8000, sameDay.todayEur, 0.0001)
        assertNull(sameDay.nextUsd)
        assertNull(sameDay.nextEur)
        assertNull(sameDay.nextEffectiveIso)
    }

    @Test
    fun interstitialPolicy_respectsGracePeriodCooldownSessionCapAndAdFree() {
        val now = 1_000_000L
        val cooldown = com.julcer26.tasave.ads.InterstitialPolicy.COOLDOWN_MS

        // Suppressed during first 2 launches (new user grace period)
        assertFalse(
            com.julcer26.tasave.ads.InterstitialPolicy.shouldShow(
                isAdFree = false,
                appLaunchCount = 1,
                sessionShownCount = 0,
                lastShownElapsedMs = -1L,
                nowElapsedMs = now,
                hasLoadedAd = true
            )
        )
        assertFalse(
            com.julcer26.tasave.ads.InterstitialPolicy.shouldShow(
                isAdFree = false,
                appLaunchCount = 2,
                sessionShownCount = 0,
                lastShownElapsedMs = -1L,
                nowElapsedMs = now,
                hasLoadedAd = true
            )
        )

        // Allowed from launch 3 onwards when ad is loaded
        assertTrue(
            com.julcer26.tasave.ads.InterstitialPolicy.shouldShow(
                isAdFree = false,
                appLaunchCount = 3,
                sessionShownCount = 0,
                lastShownElapsedMs = -1L,
                nowElapsedMs = now,
                hasLoadedAd = true
            )
        )

        // Suppressed when Ultra or 12h Ad-Free Pass is active
        assertFalse(
            com.julcer26.tasave.ads.InterstitialPolicy.shouldShow(
                isAdFree = true,
                appLaunchCount = 10,
                sessionShownCount = 0,
                lastShownElapsedMs = -1L,
                nowElapsedMs = now,
                hasLoadedAd = true
            )
        )

        // Suppressed before 4-minute cooldown, allowed at/after cooldown
        assertFalse(
            com.julcer26.tasave.ads.InterstitialPolicy.shouldShow(
                isAdFree = false,
                appLaunchCount = 5,
                sessionShownCount = 1,
                lastShownElapsedMs = now - (cooldown - 1_000L),
                nowElapsedMs = now,
                hasLoadedAd = true
            )
        )
        assertTrue(
            com.julcer26.tasave.ads.InterstitialPolicy.shouldShow(
                isAdFree = false,
                appLaunchCount = 5,
                sessionShownCount = 1,
                lastShownElapsedMs = now - cooldown,
                nowElapsedMs = now,
                hasLoadedAd = true
            )
        )

        // Suppressed at session cap (3 interstitials/session)
        assertFalse(
            com.julcer26.tasave.ads.InterstitialPolicy.shouldShow(
                isAdFree = false,
                appLaunchCount = 5,
                sessionShownCount = com.julcer26.tasave.ads.InterstitialPolicy.MAX_PER_SESSION,
                lastShownElapsedMs = now - (cooldown * 2),
                nowElapsedMs = now,
                hasLoadedAd = true
            )
        )
    }

    @Test
    fun adUnits_sanitizeProdId_rejectsBlankAndGoogleTestIds() {
        assertNull(com.julcer26.tasave.ads.AdUnits.sanitizeProdId(""))
        assertNull(com.julcer26.tasave.ads.AdUnits.sanitizeProdId("   "))
        assertNull(
            com.julcer26.tasave.ads.AdUnits.sanitizeProdId(
                com.julcer26.tasave.ads.AdUnits.TEST_BANNER_AD_UNIT_ID
            )
        )
        assertEquals(
            "ca-app-pub-1192254236776922/4135771180",
            com.julcer26.tasave.ads.AdUnits.sanitizeProdId("  ca-app-pub-1192254236776922/4135771180  ")
        )
    }

    @Test
    fun shareCardGenerator_downloadLinks_includeWebAndPlayStore() {
        val block = com.julcer26.tasave.share.ShareCardGenerator.buildDownloadLinksBlock()
        assertTrue(block.contains("https://tasave.net"))
        assertTrue(block.contains("https://play.google.com/store/apps/details?id=com.julcer26.tasave"))
    }

    @Test
    fun shareCardGenerator_extractBrandInitials_handlesSingleAndMultiWord() {
        assertEquals("TV", com.julcer26.tasave.share.ShareCardGenerator.extractBrandInitials("  "))
        assertEquals("BO", com.julcer26.tasave.share.ShareCardGenerator.extractBrandInitials("Bodega"))
        assertEquals("BL", com.julcer26.tasave.share.ShareCardGenerator.extractBrandInitials("Bodega La Esquina"))
    }

    @Test
    fun feedbackReporter_buildsValidJsonAndEmailBody() {
        val submission = com.julcer26.tasave.feedback.FeedbackSubmission(
            type = com.julcer26.tasave.feedback.FeedbackType.BUG,
            module = "Escáner OCR",
            description = "No detectó \"precio\"\ncon fondo oscuro",
            contact = "@usuario",
            appVersion = "1.2.0",
            planLabel = "Ultra",
            deviceSummary = "Pixel 8 (Android 14)"
        )
        val json = com.julcer26.tasave.feedback.FeedbackReporter.buildJsonPayload(
            submission = submission,
            timestamp = "2026-11-19 12:30"
        )
        val adapter = com.squareup.moshi.Moshi.Builder().build()
            .adapter<Map<String, String>>(
                com.squareup.moshi.Types.newParameterizedType(
                    Map::class.java,
                    String::class.java,
                    String::class.java
                )
            )
        val parsed = adapter.fromJson(json)!!
        assertEquals("2026-11-19 12:30", parsed["timestamp"])
        assertEquals("Error", parsed["type"])
        assertEquals("Escáner OCR", parsed["module"])
        assertEquals("No detectó \"precio\"\ncon fondo oscuro", parsed["description"])
        assertEquals("@usuario", parsed["contact"])
        assertEquals("1.2.0", parsed["appVersion"])
        assertEquals("Ultra", parsed["plan"])
        assertEquals("Pixel 8 (Android 14)", parsed["device"])
        assertEquals("Pendiente", parsed["status"])

        val emailBody = com.julcer26.tasave.feedback.FeedbackReporter.buildFallbackEmailBody(submission)
        assertTrue(emailBody.contains("Tipo: Error"))
        assertTrue(emailBody.contains("Pantalla / Módulo: Escáner OCR"))
        assertTrue(emailBody.contains("No detectó \"precio\""))
    }

    @Test
    fun widgetCalcMath_handlesTokensBackspaceAndConversion() {
        var input = "0"
        input = com.julcer26.tasave.widget.WidgetCalcMath.appendToken(input, "00")
        assertEquals("0", input)
        input = com.julcer26.tasave.widget.WidgetCalcMath.appendToken(input, "2")
        input = com.julcer26.tasave.widget.WidgetCalcMath.appendToken(input, "00")
        assertEquals("200", input)
        input = com.julcer26.tasave.widget.WidgetCalcMath.appendToken("25", ".")
        input = com.julcer26.tasave.widget.WidgetCalcMath.appendToken(input, ".")
        input = com.julcer26.tasave.widget.WidgetCalcMath.appendToken(input, "5")
        assertEquals("25.5", input)
        assertEquals("25.", com.julcer26.tasave.widget.WidgetCalcMath.backspace(input))
        assertEquals("0", com.julcer26.tasave.widget.WidgetCalcMath.backspace("7"))

        val (leftUsd, rightBs) = com.julcer26.tasave.widget.WidgetCalcMath.formatDisplayPair(
            input = "10",
            rate = 240.0,
            isVesInput = false,
            foreignSymbol = "$"
        )
        assertEquals("$ 10", leftUsd)
        assertEquals("Bs. 2.400,00", rightBs)

        val (leftBs, rightUsd) = com.julcer26.tasave.widget.WidgetCalcMath.formatDisplayPair(
            input = "2400",
            rate = 240.0,
            isVesInput = true,
            foreignSymbol = "$"
        )
        assertEquals("Bs. 2.400", leftBs)
        assertEquals("$ 10,00", rightUsd)

        val profile = com.julcer26.tasave.ultra.PaymentMethodProfile(
            id = 1L,
            alias = "Tienda",
            type = com.julcer26.tasave.ultra.PaymentMethodType.PAGO_MOVIL,
            bankCode = "0134",
            bankName = "Banesco",
            docPrefix = "J",
            docNumber = "123456789",
            phonePrefix = "0414",
            phoneNumber = "1234567"
        )
        val formatted = com.julcer26.tasave.widget.WidgetCalcMath.formatProfileForWidget(profile, 0, 2)
        assertTrue(formatted.title.contains("Tienda"))
        assertTrue(formatted.title.contains("(1/2)"))
        assertEquals("0134\nJ123456789\n04141234567", formatted.copyText)
        assertEquals(
            "0134\nJ123456789\n04141234567\n1540,50",
            profile.formatBankAutoPaste(amountVes = 1540.5)
        )
    }

    @Test
    fun utilesCalculations_computeCompareAndSplitAccurately() {
        // 1. ¿Con qué pago?: $100 at BCV 50 -> Bs. 5000 / USDT 60 -> 83.3333 USDT (< $100 cash)
        val usdtWins = UltraMath.calculatePaymentComparison(
            priceUsd = 100.0,
            bcvRate = 50.0,
            usdtRate = 60.0,
            cashDiscountPercent = 0.0
        )
        assertTrue(usdtWins.recommendUsdt)
        assertEquals(5000.0, usdtWins.bsAmount, 0.001)
        assertEquals(83.3333, usdtWins.usdtNeededToCoverBs, 0.01)
        assertEquals(16.6667, usdtWins.usdtSavingsVsCashUsd, 0.01)

        // With 25% cash discount: cash $75 < 83.33 USDT -> cash wins
        val cashWins = UltraMath.calculatePaymentComparison(
            priceUsd = 100.0,
            bcvRate = 50.0,
            usdtRate = 60.0,
            cashDiscountPercent = 25.0
        )
        assertFalse(cashWins.recommendUsdt)
        assertEquals(75.0, cashWins.cashOrZelleEffectiveUsd, 0.001)
        assertEquals(8.3333, cashWins.cashSavingsVsUsdtUsd, 0.01)

        // With $22 fixed cash discount: cash $78 < 83.33 USDT -> cash wins
        val fixedCashWins = UltraMath.calculatePaymentComparison(
            priceUsd = 100.0,
            bcvRate = 50.0,
            usdtRate = 60.0,
            cashDiscountFixedUsd = 22.0
        )
        assertFalse(fixedCashWins.recommendUsdt)
        assertEquals(78.0, fixedCashWins.cashOrZelleEffectiveUsd, 0.001)
        assertEquals(22.0, fixedCashWins.cashDiscountUsd, 0.001)
        assertEquals(22.0, fixedCashWins.cashDiscountPercent, 0.001)

        // 2. Dividir cuenta: $80 / 4 people @ 50 Bs.
        val split = UltraMath.calculateSplitBill(totalUsd = 80.0, peopleCount = 4, rate = 50.0)
        assertEquals(20.0, split.perPersonUsd, 0.001)
        assertEquals(1000.0, split.perPersonBs, 0.001)
        assertEquals(4000.0, split.totalBs, 0.001)

        // 3. Multi-currency Dividir cuenta (USD, EUR, Bs., USDT, COP)
        val splitEur = UltraMath.calculateSplitBillMultiCurrency(
            totalAmount = 100.0,
            currency = SplitCurrency.EUR,
            peopleCount = 4,
            usdRate = 50.0,
            eurRate = 55.0,
            usdtRate = 60.0,
            copPerUsd = 4000.0
        )
        assertEquals(25.0, splitEur.perPersonInCurrency, 0.001)
        assertEquals(5500.0, splitEur.totalBs, 0.001)
        assertEquals(1375.0, splitEur.perPersonBs, 0.001)
        assertEquals(27.5, splitEur.perPersonUsd, 0.001)

        val splitVes = UltraMath.calculateSplitBillMultiCurrency(
            totalAmount = 6000.0,
            currency = SplitCurrency.VES,
            peopleCount = 3,
            usdRate = 50.0,
            eurRate = 55.0,
            usdtRate = 60.0,
            copPerUsd = 4000.0
        )
        assertEquals(2000.0, splitVes.perPersonBs, 0.001)
        assertEquals(40.0, splitVes.perPersonUsd, 0.001)
        assertEquals(33.3333, splitVes.perPersonUsdt, 0.01)

        val splitCop = UltraMath.calculateSplitBillMultiCurrency(
            totalAmount = 160_000.0,
            currency = SplitCurrency.COP,
            peopleCount = 4,
            usdRate = 50.0,
            eurRate = 55.0,
            usdtRate = 60.0,
            copPerUsd = 4000.0
        )
        assertEquals(40_000.0, splitCop.perPersonInCurrency, 0.001)
        assertEquals(10.0, splitCop.perPersonUsd, 0.001)
        assertEquals(500.0, splitCop.perPersonBs, 0.001)
    }

    @Test
    fun cartBudgetStatus_calculatesRemainingAndOverBudgetAcrossAllCurrencies() {
        val summary = CartSummary(
            subtotalUsd = 48.0,
            ivaUsd = 0.0,
            igtfUsd = 0.0,
            totalUsd = 48.0,
            totalVes = 2400.0,
            totalEur = 40.0,
            totalUsdt = 42.0
        )

        // Within budget in USD
        val usdOk = UltraMath.calculateCartBudgetStatus(
            budget = CartBudget(amount = 60.0, currency = PaymentDepositCurrency.USD),
            summary = summary,
            copPerUsd = 4000.0
        )
        assertFalse(usdOk.isExceeded)
        assertEquals(48.0, usdOk.spentInBudgetCurrency, 0.001)
        assertEquals(12.0, usdOk.remainingInBudgetCurrency, 0.001)
        assertEquals(0.0, usdOk.exceededByInBudgetCurrency, 0.001)
        assertEquals(0.8f, usdOk.progressFraction, 0.001f)

        // Exceeded budget in USD (non-blocking, reports exact excess)
        val usdOver = UltraMath.calculateCartBudgetStatus(
            budget = CartBudget(amount = 40.0, currency = PaymentDepositCurrency.USD),
            summary = summary,
            copPerUsd = 4000.0
        )
        assertTrue(usdOver.isExceeded)
        assertEquals(0.0, usdOver.remainingInBudgetCurrency, 0.001)
        assertEquals(8.0, usdOver.exceededByInBudgetCurrency, 0.001)
        assertEquals(1f, usdOver.progressFraction, 0.001f)

        // Exact boundary in VES (not exceeded)
        val vesExact = UltraMath.calculateCartBudgetStatus(
            budget = CartBudget(amount = 2400.0, currency = PaymentDepositCurrency.VES),
            summary = summary,
            copPerUsd = 4000.0
        )
        assertFalse(vesExact.isExceeded)
        assertEquals(0.0, vesExact.remainingInBudgetCurrency, 0.001)
        assertEquals(0.0, vesExact.exceededByInBudgetCurrency, 0.001)

        // EUR exceeded
        val eurOver = UltraMath.calculateCartBudgetStatus(
            budget = CartBudget(amount = 35.0, currency = PaymentDepositCurrency.EUR),
            summary = summary,
            copPerUsd = 4000.0
        )
        assertTrue(eurOver.isExceeded)
        assertEquals(5.0, eurOver.exceededByInBudgetCurrency, 0.001)

        // USDT within budget
        val usdtOk = UltraMath.calculateCartBudgetStatus(
            budget = CartBudget(amount = 50.0, currency = PaymentDepositCurrency.USDT),
            summary = summary,
            copPerUsd = 4000.0
        )
        assertFalse(usdtOk.isExceeded)
        assertEquals(8.0, usdtOk.remainingInBudgetCurrency, 0.001)

        // COP exceeded: $48 * 4000 = 192,000 COP vs 150,000 COP budget -> exceeded by 42,000 COP
        val copOver = UltraMath.calculateCartBudgetStatus(
            budget = CartBudget(amount = 150_000.0, currency = PaymentDepositCurrency.COP),
            summary = summary,
            copPerUsd = 4000.0
        )
        assertTrue(copOver.isExceeded)
        assertEquals(192_000.0, copOver.spentInBudgetCurrency, 0.001)
        assertEquals(42_000.0, copOver.exceededByInBudgetCurrency, 0.001)
    }

    @Test
    fun sudeban2026Calendar_matchesOfficialDatesAndSupportsRemoteJsonUpdates() {
        com.julcer26.tasave.calendar.BcvCalendarHelper.clearRemoteOverridesForTest()

        // Verified 2026 SUDEBAN official fixes (Dec 7 is NOT a bank holiday; Dec 14 IS Inmaculada Concepción)
        assertNull(com.julcer26.tasave.calendar.BcvCalendarHelper.holidayNameFor("2026-12-07"))
        assertNotNull(com.julcer26.tasave.calendar.BcvCalendarHelper.holidayNameFor("2026-12-14"))
        assertNull(com.julcer26.tasave.calendar.BcvCalendarHelper.holidayNameFor("2026-06-15"))
        assertNull(com.julcer26.tasave.calendar.BcvCalendarHelper.holidayNameFor("2026-08-17"))
        assertNull(com.julcer26.tasave.calendar.BcvCalendarHelper.holidayNameFor("2026-11-02"))
        assertNull(com.julcer26.tasave.calendar.BcvCalendarHelper.holidayNameFor("2026-11-16"))
        assertNotNull(com.julcer26.tasave.calendar.BcvCalendarHelper.holidayNameFor("2026-11-23"))

        // Remote JSON override replaces a full year dynamically without app update
        val remoteJson = """
            {
              "version": "2028.1",
              "years": {
                "2028": {
                  "2028-01-10": "Día de Reyes (Lunes bancario)"
                }
              }
            }
        """.trimIndent()
        assertTrue(com.julcer26.tasave.calendar.BcvCalendarHelper.applyRemoteHolidaysJson(remoteJson))
        assertEquals(
            "Día de Reyes (Lunes bancario)",
            com.julcer26.tasave.calendar.BcvCalendarHelper.holidayNameFor("2028-01-10")
        )
        com.julcer26.tasave.calendar.BcvCalendarHelper.clearRemoteOverridesForTest()
    }

    @Test
    fun receiptOcrParser_extractsAmountReferenceAndDateFromVenezuelanBankScreenshots() {
        val bdvSample = """
            Banco de Venezuela
            Pago Móvil BDV exitoso
            Monto: Bs. 18.527,18
            Referencia: 004829103
            Fecha: 03/12/2026
            Teléfono: 0414-1234567
        """.trimIndent()
        val parsedBdv = com.julcer26.tasave.quick.ReceiptOcrParser.parseReceiptText(bdvSample)
        assertNotNull(parsedBdv.amountVes)
        assertEquals(18527.18, parsedBdv.amountVes!!, 0.001)
        assertEquals("004829103", parsedBdv.reference)
        assertEquals("03/12/2026", parsedBdv.dateText)

        val banescoSample = """
            Banesco PagoMóvil
            Operación exitosa
            4.631,80 Bs.
            Nro. Operación: 982341
            02-12-2026
        """.trimIndent()
        val parsedBanesco = com.julcer26.tasave.quick.ReceiptOcrParser.parseReceiptText(banescoSample)
        assertNotNull(parsedBanesco.amountVes)
        assertEquals(4631.80, parsedBanesco.amountVes!!, 0.001)
        assertEquals("982341", parsedBanesco.reference)
        assertEquals("02-12-2026", parsedBanesco.dateText)
    }
}


