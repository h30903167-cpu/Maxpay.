package com.example.data.repository

import com.example.data.local.MarketOrderEntity
import com.example.data.local.MaxPayDao
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.TransferHistoryEntity
import com.example.data.local.UpiAccountEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.EventPromo
import com.example.data.model.KycPartner
import com.example.data.model.NewsArticle
import com.example.data.model.ReceivingBankAccount
import com.example.data.model.SupportChannel
import com.example.data.model.TutorialGuide
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

data class BuyCompletionResult(
    val orderHistory: OrderHistoryEntity,
    val milestoneBonusEarned: Double
)

class MaxPayRepository(private val dao: MaxPayDao) {

    val loggedInUser: Flow<UserAccountEntity?> = dao.observeLoggedInUser()
    val availableOrders: Flow<List<MarketOrderEntity>> = dao.observeAvailableOrders()

    fun observeOrderHistory(phone: String): Flow<List<OrderHistoryEntity>> =
        dao.observeOrderHistory(phone)

    fun observeUpiAccounts(phone: String): Flow<List<UpiAccountEntity>> =
        dao.observeUpiAccounts(phone)

    fun observeTransferHistory(phone: String): Flow<List<TransferHistoryEntity>> =
        dao.observeTransferHistory(phone)

    suspend fun ensureSeededData(allowAutoLogin: Boolean = true) {
        val defaultPhone = "9031290589"
        val existingDefault = dao.getUserByPhone(defaultPhone)
        if (existingDefault == null) {
            val demoUser = UserAccountEntity(
                phone = defaultPhone,
                password = "123456",
                agentId = "880889012",
                rewardRate = 2.5,
                itokenBalance = 185.84,
                todayProfit = 0.0,
                totalProfit = 350.84,
                teamCount = 0,
                totalCommission = 0.0,
                todayDirectBuy = 0.0,
                todayDirectUsdt = 0.0,
                yesterdayCommission = 0.0,
                todayCommission = 0.0,
                minOrderSize = 100,
                maxOrderSize = 100000,
                autoSelling = false,
                savePassword = true,
                isLoggedIn = allowAutoLogin,
                inviterCode = "DzuSw3NMN2",
                inviteCodeSelf = "MTC0ow88"
            )
            dao.insertUser(demoUser)
            seedUserRecords(defaultPhone)
        } else if (allowAutoLogin && dao.getLoggedInUser() == null) {
            val fallbackUser = dao.getLastSavedUser() ?: existingDefault
            dao.updateUser(fallbackUser.copy(isLoggedIn = true))
        }

        if (dao.getAvailableOrderCount() < 10) {
            rotateLiveMarketOrders()
        }
    }

    private suspend fun seedUserRecords(phone: String) {
        if (dao.getUpiCount(phone) == 0) {
            val masked = maskPhone(phone)
            dao.insertUpiAccount(
                UpiAccountEntity(
                    userPhone = phone,
                    partnerName = "Amazon",
                    upiId = "$masked@apl",
                    maskedPhone = masked,
                    mode = "BUY",
                    isActive = true,
                    dailyLimit = 50000,
                    usedToday = 11200.0
                )
            )
            dao.insertUpiAccount(
                UpiAccountEntity(
                    userPhone = phone,
                    partnerName = "Phonepe",
                    upiId = "$masked@ybl",
                    maskedPhone = masked,
                    mode = "SELL",
                    isActive = true,
                    dailyLimit = 100000,
                    usedToday = 4500.0
                )
            )
        }

        if (dao.getHistoryCount(phone) == 0) {
            val cancelledSamples = listOf(
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5908423513082885",
                    orderType = "BUY_CANCEL",
                    walletName = "UPI",
                    priceInr = 500.0,
                    rewardAmount = 17.50,
                    itokenAmount = 517.50,
                    utrNumber = "-",
                    status = "Cancelled",
                    timestampText = "2026-09-23 16:30:58",
                    appliedRateLabel = "Reward 2.5%+5"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5877231392001029",
                    orderType = "BUY_CANCEL",
                    walletName = "UPI",
                    priceInr = 500.0,
                    rewardAmount = 17.50,
                    itokenAmount = 517.50,
                    utrNumber = "-",
                    status = "Cancelled",
                    timestampText = "2026-09-18 14:52:35",
                    appliedRateLabel = "Reward 2.5%+5"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5879943140674565",
                    orderType = "BUY_CANCEL",
                    walletName = "UPI",
                    priceInr = 627.0,
                    rewardAmount = 15.67,
                    itokenAmount = 642.67,
                    utrNumber = "-",
                    status = "Cancelled",
                    timestampText = "2026-09-18 14:49:57",
                    appliedRateLabel = "Reward 2.5%"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5863897840094213",
                    orderType = "BUY_CANCEL",
                    walletName = "UPI Plus",
                    priceInr = 500.0,
                    rewardAmount = 20.00,
                    itokenAmount = 520.00,
                    utrNumber = "-",
                    status = "Cancelled",
                    timestampText = "2026-09-15 21:17:51",
                    appliedRateLabel = "Reward 2.5%+10"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5850840044604421",
                    orderType = "BUY_CANCEL",
                    walletName = "UPI",
                    priceInr = 703.0,
                    rewardAmount = 22.57,
                    itokenAmount = 725.57,
                    utrNumber = "-",
                    status = "Cancelled",
                    timestampText = "2026-09-13 15:13:03",
                    appliedRateLabel = "Reward 2.5%+5"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5910293847561204",
                    orderType = "BUY_INR",
                    walletName = "Amazon",
                    priceInr = 1000.0,
                    rewardAmount = 35.00,
                    itokenAmount = 1035.00,
                    utrNumber = "426789103452",
                    status = "Completed",
                    timestampText = "2026-09-25 11:20:14",
                    appliedRateLabel = "Reward 2.5%+10"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5910293847568890",
                    orderType = "BUY_INR",
                    walletName = "PhonePe",
                    priceInr = 5000.0,
                    rewardAmount = 210.00,
                    itokenAmount = 5210.00,
                    utrNumber = "426811229041",
                    status = "Completed",
                    timestampText = "2026-09-24 22:12:08",
                    appliedRateLabel = "Bonus 4.2% (210+)"
                ),
                OrderHistoryEntity(
                    userPhone = phone,
                    orderNo = "5910293847560011",
                    orderType = "SELL_UPI",
                    walletName = "Phonepe",
                    priceInr = 850.0,
                    rewardAmount = 12.75,
                    itokenAmount = 850.00,
                    utrNumber = "426700192834",
                    status = "Settled",
                    timestampText = "2026-09-24 19:05:40",
                    appliedRateLabel = "Sell Bonus 1.5%"
                )
            )
            dao.insertOrderHistories(cancelledSamples)
        }
    }

    suspend fun logoutUser() {
        dao.clearAllLoggedIn()
    }

    suspend fun quickEnterDefaultAgent(): UserAccountEntity {
        val defaultPhone = "9031290589"
        val target = dao.getLastSavedUser() ?: dao.getUserByPhone(defaultPhone)
        if (target != null) {
            dao.clearAllLoggedIn()
            val updated = target.copy(isLoggedIn = true)
            dao.updateUser(updated)
            return updated
        }
        ensureSeededData(allowAutoLogin = true)
        return dao.getLoggedInUser() ?: dao.getUserByPhone(defaultPhone)!!
    }

    suspend fun signInAgent(phone: String, password: String): Result<UserAccountEntity> {
        val cleanPhone = phone.trim()
        if (cleanPhone.length < 10) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit phone number."))
        }
        val user = dao.getUserByPhone(cleanPhone)
            ?: return Result.failure(IllegalArgumentException("Account not found. Switch to Create Account or tap Quick Login."))
        if (user.password.isNotEmpty() && user.password != password) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        dao.clearAllLoggedIn()
        val updated = user.copy(isLoggedIn = true)
        dao.updateUser(updated)
        return Result.success(updated)
    }

    suspend fun registerAgent(phone: String, password: String): Result<UserAccountEntity> {
        val cleanPhone = phone.trim()
        if (cleanPhone.length < 10) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit phone number."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (dao.getUserByPhone(cleanPhone) != null) {
            return Result.failure(IllegalArgumentException("This phone number already exists. Please use Sign In."))
        }
        dao.clearAllLoggedIn()
        val randomId = (100000000 + Random.nextInt(899999999)).toString()
        val selfCode = "MXP" + Random.nextInt(10000, 99999)
        val newUser = UserAccountEntity(
            phone = cleanPhone,
            password = password,
            agentId = randomId,
            rewardRate = 2.5,
            itokenBalance = 100.00,
            todayProfit = 0.0,
            totalProfit = 0.0,
            teamCount = 0,
            totalCommission = 0.0,
            todayDirectBuy = 0.0,
            todayDirectUsdt = 0.0,
            yesterdayCommission = 0.0,
            todayCommission = 0.0,
            minOrderSize = 100,
            maxOrderSize = 100000,
            autoSelling = false,
            savePassword = true,
            isLoggedIn = true,
            inviterCode = "DzuSw3NMN2",
            inviteCodeSelf = selfCode
        )
        dao.insertUser(newUser)
        seedUserRecords(cleanPhone)
        return Result.success(newUser)
    }

    suspend fun rotateLiveMarketOrders() {
        dao.clearAvailableOrders()
        dao.insertMarketOrders(generateDynamicMarketOrders())
    }

    suspend fun completeBuyOrder(
        order: MarketOrderEntity,
        utrNumber: String,
        walletUsed: String
    ): Result<BuyCompletionResult> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        dao.updateMarketOrderStatus(order.orderNo, "COMPLETED")

        val oldDirectBuy = user.todayDirectBuy
        val newDirectBuy = round2(oldDirectBuy + order.priceInr)
        val crossedMilestones = (newDirectBuy / 5000.0).toInt() - (oldDirectBuy / 5000.0).toInt()
        val milestoneBonus = if (crossedMilestones > 0) round2(crossedMilestones * 210.0) else 0.0

        val updatedUser = user.copy(
            itokenBalance = round2(user.itokenBalance + order.itokenTotal + milestoneBonus),
            todayProfit = round2(user.todayProfit + order.rewardAmount + milestoneBonus),
            totalProfit = round2(user.totalProfit + order.rewardAmount + milestoneBonus),
            todayDirectBuy = newDirectBuy,
            todayDirectUsdt = if (order.category == "USDT") round2(user.todayDirectUsdt + order.usdtAmount) else user.todayDirectUsdt,
            todayCommission = round2(user.todayCommission + order.priceInr * 0.003),
            totalCommission = round2(user.totalCommission + order.priceInr * 0.003)
        )
        dao.updateUser(updatedUser)

        val history = OrderHistoryEntity(
            userPhone = user.phone,
            orderNo = order.orderNo,
            orderType = if (order.category == "USDT") "BUY_USDT" else "BUY_INR",
            walletName = walletUsed.ifBlank { order.walletType },
            priceInr = order.priceInr,
            rewardAmount = order.rewardAmount,
            itokenAmount = order.itokenTotal,
            utrNumber = utrNumber.ifBlank { randomUtr() },
            status = "Completed",
            timestampText = nowFormatted(),
            appliedRateLabel = order.rewardLabel
        )
        dao.insertOrderHistory(history)

        if (milestoneBonus > 0.0) {
            dao.insertOrderHistory(
                OrderHistoryEntity(
                    userPhone = user.phone,
                    orderNo = "BNS${Random.nextLong(100000000000, 999999999999)}",
                    orderType = "BUY_INR",
                    walletName = "₹5,000 Milestone Bonus",
                    priceInr = 5000.0 * crossedMilestones,
                    rewardAmount = milestoneBonus,
                    itokenAmount = milestoneBonus,
                    utrNumber = "BONUS-210",
                    status = "Milestone Bonus",
                    timestampText = nowFormatted(),
                    appliedRateLabel = "Milestone +210 / ₹5,000"
                )
            )
        }

        // Replace consumed order so list stays stocked
        if (dao.getAvailableOrderCount() < 12) {
            dao.insertMarketOrders(generateDynamicMarketOrders().take(8))
        }
        return Result.success(BuyCompletionResult(history, milestoneBonus))
    }

    suspend fun cancelBuyOrder(order: MarketOrderEntity): Result<OrderHistoryEntity> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        dao.updateMarketOrderStatus(order.orderNo, "CANCELLED")
        val history = OrderHistoryEntity(
            userPhone = user.phone,
            orderNo = order.orderNo,
            orderType = "BUY_CANCEL",
            walletName = order.walletType,
            priceInr = order.priceInr,
            rewardAmount = order.rewardAmount,
            itokenAmount = order.itokenTotal,
            utrNumber = "-",
            status = "Cancelled",
            timestampText = nowFormatted(),
            appliedRateLabel = order.rewardLabel
        )
        dao.insertOrderHistory(history)
        return Result.success(history)
    }

    suspend fun createSellOrder(amountItoken: Double, upiAccount: UpiAccountEntity): Result<OrderHistoryEntity> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        if (amountItoken < 50.0) {
            return Result.failure(IllegalArgumentException("Minimum sell amount is 50 IToken."))
        }
        if (amountItoken > user.itokenBalance) {
            return Result.failure(IllegalArgumentException("Insufficient IToken balance."))
        }
        val bonus = round2(amountItoken * 0.015)
        val updatedUser = user.copy(
            itokenBalance = round2(user.itokenBalance - amountItoken),
            todayProfit = round2(user.todayProfit + bonus),
            totalProfit = round2(user.totalProfit + bonus)
        )
        dao.updateUser(updatedUser)

        val history = OrderHistoryEntity(
            userPhone = user.phone,
            orderNo = randomOrderNo(),
            orderType = "SELL_UPI",
            walletName = "${upiAccount.partnerName} (${upiAccount.upiId})",
            priceInr = amountItoken,
            rewardAmount = bonus,
            itokenAmount = amountItoken,
            utrNumber = randomUtr(),
            status = "Settled",
            timestampText = nowFormatted(),
            appliedRateLabel = "Sell Bonus 1.5%"
        )
        dao.insertOrderHistory(history)
        return Result.success(history)
    }

    suspend fun transferItoken(recipientId: String, amount: Double, note: String): Result<TransferHistoryEntity> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        if (recipientId.trim().length < 5) {
            return Result.failure(IllegalArgumentException("Enter a valid MaxPay Agent ID."))
        }
        if (amount <= 0 || amount > user.itokenBalance) {
            return Result.failure(IllegalArgumentException("Enter a valid transfer amount within your balance."))
        }
        dao.updateUser(user.copy(itokenBalance = round2(user.itokenBalance - amount)))
        val record = TransferHistoryEntity(
            userPhone = user.phone,
            recipientAgentId = recipientId.trim(),
            amount = round2(amount),
            note = note.ifBlank { "Agent IToken Transfer" },
            timestampText = nowFormatted()
        )
        dao.insertTransferHistory(record)
        return Result.success(record)
    }

    suspend fun linkUpiAccount(partnerName: String, upiId: String, mode: String): Result<Unit> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        val cleanUpi = upiId.trim()
        if (!cleanUpi.contains("@") || cleanUpi.length < 6) {
            return Result.failure(IllegalArgumentException("Please enter a valid UPI ID (e.g. 9031290589@ybl)."))
        }
        val account = UpiAccountEntity(
            userPhone = user.phone,
            partnerName = partnerName,
            upiId = cleanUpi,
            maskedPhone = maskPhone(user.phone),
            mode = mode,
            isActive = true,
            dailyLimit = 50000,
            usedToday = 0.0
        )
        dao.insertUpiAccount(account)
        return Result.success(Unit)
    }

    suspend fun activateAllUpiAccounts() {
        val user = dao.getLoggedInUser() ?: return
        dao.activateAllUpiForUser(user.phone)
    }

    suspend fun toggleUpiActive(account: UpiAccountEntity) {
        dao.updateUpiAccount(account.copy(isActive = !account.isActive))
    }

    suspend fun deleteUpiAccount(id: Long) {
        dao.deleteUpiAccount(id)
    }

    suspend fun toggleAutoSelling(enabled: Boolean) {
        val user = dao.getLoggedInUser() ?: return
        dao.updateUser(user.copy(autoSelling = enabled))
    }

    suspend fun updateOrderSize(minSize: Int, maxSize: Int): Result<Unit> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        if (minSize < 100 || maxSize <= minSize) {
            return Result.failure(IllegalArgumentException("Min must be >= 100 and Max must be greater than Min."))
        }
        dao.updateUser(user.copy(minOrderSize = minSize, maxOrderSize = maxSize))
        return Result.success(Unit)
    }

    private fun calculateOrderReward(priceInr: Double, isUpiPlus: Boolean): Pair<String, Double> {
        return if (priceInr >= 5000.0) {
            // ₹5,000 -> 210.00 bonus (4.2%) and scales proportionally up to ₹1,00,000
            val reward = round2(priceInr * 0.042)
            "Bonus 4.2% (210+)" to reward
        } else if (isUpiPlus) {
            val reward = round2(priceInr * 0.025 + 10.0)
            "Reward 2.5%+10" to reward
        } else {
            val reward = round2(priceInr * 0.025 + 5.0)
            "Reward 2.5%+5" to reward
        }
    }

    private fun generateDynamicMarketOrders(): List<MarketOrderEntity> {
        val now = System.currentTimeMillis()
        val wallets = listOf("PhonePe", "Mobikwik", "Paytm", "Amazon")

        // Wide randomized buckets from ₹300 up to ₹1,00,000 (1 Lakh)
        val priceBuckets = listOf(
            { Random.nextInt(30, 99) * 10.0 },        // ₹300 - ₹980
            { Random.nextInt(35, 99) * 10.0 },        // ₹350 - ₹980
            { Random.nextInt(10, 30) * 100.0 },       // ₹1,000 - ₹2,900
            { Random.nextInt(30, 49) * 100.0 },       // ₹3,000 - ₹4,800
            { 5000.0 },                               // Exact ₹5,000 -> +210 Bonus!
            { Random.nextInt(51, 80) * 100.0 },       // ₹5,100 - ₹7,900
            { Random.nextInt(80, 100) * 100.0 },      // ₹8,000 - ₹9,900
            { Random.nextInt(10, 35) * 1000.0 },      // ₹10,000 - ₹34,000
            { Random.nextInt(35, 70) * 1000.0 },      // ₹35,000 - ₹69,000
            { Random.nextInt(70, 101) * 1000.0 }      // ₹70,000 - ₹1,00,000
        )

        val list = mutableListOf<MarketOrderEntity>()

        // UPI Plus dynamic live orders
        priceBuckets.forEachIndexed { idx, generator ->
            val price = generator()
            val wallet = wallets[(idx + Random.nextInt(wallets.size)) % wallets.size]
            val (label, reward) = calculateOrderReward(price, isUpiPlus = true)
            list.add(
                MarketOrderEntity(
                    orderNo = "628265${Random.nextLong(1000000000, 9999999999)}",
                    category = "UPI_PLUS",
                    walletType = wallet,
                    priceInr = price,
                    rewardLabel = label,
                    rewardAmount = reward,
                    itokenTotal = round2(price + reward),
                    createdAt = now - idx * 1000L
                )
            )
        }

        // UPI dynamic live orders
        priceBuckets.forEachIndexed { idx, generator ->
            val price = generator()
            val (label, reward) = calculateOrderReward(price, isUpiPlus = false)
            list.add(
                MarketOrderEntity(
                    orderNo = "628516${Random.nextLong(1000000000, 9999999999)}",
                    category = "UPI",
                    walletType = "UPI",
                    priceInr = price,
                    rewardLabel = label,
                    rewardAmount = reward,
                    itokenTotal = round2(price + reward),
                    createdAt = now - (idx + 20) * 1000L
                )
            )
        }

        // USDT dynamic live orders (from ~₹324 up to ~₹99,544)
        val usdtAmounts = listOf(
            Random.nextInt(3, 10).toDouble(),
            Random.nextInt(10, 30).toDouble(),
            47.0, // ~₹5,085 -> crosses ₹5,000 -> 210+ bonus
            Random.nextInt(50, 150).toDouble(),
            Random.nextInt(200, 500).toDouble(),
            Random.nextInt(550, 921).toDouble()
        )
        usdtAmounts.forEachIndexed { idx, usdt ->
            val inr = round2(usdt * 108.2)
            val rate = if (inr >= 5000.0) 0.042 else 0.03
            val reward = round2(inr * rate)
            val label = if (inr >= 5000.0) "Bonus 4.2% (210+)" else "Reward 3.0%"
            list.add(
                MarketOrderEntity(
                    orderNo = "628990${Random.nextLong(1000000000, 9999999999)}",
                    category = "USDT",
                    walletType = "USDT-TRC20",
                    priceInr = inr,
                    rewardLabel = label,
                    rewardAmount = reward,
                    itokenTotal = round2(inr + reward),
                    usdtAmount = usdt,
                    createdAt = now - (idx + 40) * 1000L
                )
            )
        }

        return list
    }

    private fun maskPhone(phone: String): String {
        return if (phone.length >= 6) {
            phone.take(3) + "****" + phone.takeLast(3)
        } else phone
    }

    private fun round2(v: Double): Double = (v * 100.0).roundToInt() / 100.0
    private fun randomOrderNo(): String = "6285" + Random.nextLong(100000000000, 999999999999)
    private fun randomUtr(): String = Random.nextLong(410000000000, 499999999999).toString()
    private fun nowFormatted(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    companion object {
        val newsArticles = listOf(
            NewsArticle(
                id = "tips",
                title = "Tips to Sell Tokens",
                date = "2025-09-06 19:43:12",
                category = "Guide",
                summary = "Maximize your daily settlement speed and avoid UPI holds.",
                content = "1. Keep your Sell UPI active and verify daily transaction limits before turning on Auto Selling.\n\n2. Enable Sell Faster during peak hours (10:00 AM - 10:00 PM) for instant agent matching.\n\n3. Always confirm incoming bank credit before tapping Release IToken."
            ),
            NewsArticle(
                id = "rules",
                title = "UPI Rules of Use",
                date = "2025-09-06 18:01:23",
                category = "Compliance",
                summary = "Important guidelines for linking and operating verified UPI handles.",
                content = "1. Only link UPI IDs registered under your own KYC-verified mobile number.\n\n2. If you change your UPI handle in your banking app, unlink the old handle and relink right away.\n\n3. Do not include crypto or exchange keywords in payment remarks."
            ),
            NewsArticle(
                id = "invite",
                title = "Invite User& Earn Reward",
                date = "2025-09-06 17:28:51",
                category = "Commission",
                summary = "Earn 0.3% Level-1 commission on every completed Buy order from your team.",
                content = "Share your personal MaxPay invitation link or QR code from the Team tab.\n\nWhenever a Level-1 invited agent completes a Buy order, you automatically receive 0.3% commission in real time, plus +210 Bonus IToken every ₹5,000 bought!"
            ),
            NewsArticle(
                id = "welcome",
                title = "Welcome to MaxPay!",
                date = "2025-03-21 19:54:18",
                category = "Announcement",
                summary = "Next-generation UPI Native Third-Party Payment platform for agents.",
                content = "Welcome to MaxPay! Live order books rotate automatically from ₹300 up to ₹1,00,000.\n\nBuy ₹5,000 in orders to unlock an automatic +210 Bonus IToken reward!"
            ),
            NewsArticle(
                id = "about",
                title = "About MaxPay",
                date = "2025-09-06 15:22:22",
                category = "Platform",
                summary = "Fast, transparent, and automated IToken settlement engine.",
                content = "MaxPay (v3.0.0) provides 24/7 instant open-access UPI settlement tools, live auto-updating rates up to ₹1,00,000, multi-wallet KYC partner linking, and dedicated VIP Telegram & online support."
            )
        )

        val kycPartners = listOf(
            KycPartner("paytm_biz", "Paytm Business", "Fastest Transactions", "Sell", 5, true, "@paytm", 0xFF00BAF2),
            KycPartner("phonepe_biz", "Phonepe Business", "PhonePe Business is an Indian digital payment platform.", "Sell", 5, true, "@ybl", 0xFF5F259F),
            KycPartner("mobikwik", "Mobikwik", "MobiKwik is an Indian digital payment platform.", "Sell", 5, true, "@ikwik", 0xFF1D4ED8),
            KycPartner("paytm", "Paytm", "Paytm is an Indian digital payment platform.", "Sell", 5, true, "@ptsbi", 0xFF002970),
            KycPartner("phonepe", "Phonepe", "Fastest Transactions", "Sell", 5, true, "@ybl", 0xFF6739B7),
            KycPartner("freecharge", "Freecharge", "Freecharge offers digital payment and mobile recharge services in India.", "Sell", 4, true, "@freecharge", 0xFFE65100),
            KycPartner("airtel", "Airtel", "Airtel Payments Bank UPI handle.", "Sell", 4, true, "@airtel", 0xFFD50000),
            KycPartner("amazon", "Amazon Pay", "Amazon Pay UPI verified merchant handle.", "Sell", 5, true, "@apl", 0xFFF59E0B),
            KycPartner("gpay", "Google Pay", "Google Pay instant UPI settlement handle.", "Sell", 5, true, "@okicici", 0xFF1A73E8),
            KycPartner("bhim", "BHIM UPI", "NPCI official BHIM UPI handle.", "Sell", 5, true, "@upi", 0xFF0F766E)
        )

        val supportChannels = listOf(
            SupportChannel(
                id = "tg_sub",
                title = "MaxPay Online Service",
                subtitle = "TG - Subscription Channel",
                welcomeReply = "Welcome to MaxPay Official Announcement Channel! Buy ₹5,000 in orders to earn +210 Bonus IToken automatically."
            ),
            SupportChannel(
                id = "vip",
                title = "Personal Customer Service",
                subtitle = "TG - VIP Service",
                welcomeReply = "Hello VIP Agent! Share your Order No or Agent ID and our priority desk will assist you within 2 minutes."
            ),
            SupportChannel(
                id = "csr",
                title = "MaxPay Online CSR",
                subtitle = "Official Customer Service",
                welcomeReply = "Hi! This is MaxPay Official Customer Service. How can we help with your Buy, Sell, or UPI linking today?"
            )
        )

        val eventPromos = listOf(
            EventPromo(
                id = "milestone_5000",
                title = "₹5,000 Buy Milestone Bonus",
                badge = "+210 BONUS",
                description = "Every ₹5,000 in completed Buy orders automatically credits +210 Bonus IToken directly to your wallet.",
                rewardText = "+210 IToken"
            ),
            EventPromo(
                id = "night_boost",
                title = "Night-Time Buy Ratio Boost",
                badge = "LIVE 3.0%",
                description = "Earn an increased 3.0% base reward on all UPI & UPI Plus orders placed at night.",
                rewardText = "+0.5% Extra Reward"
            ),
            EventPromo(
                id = "daily_team",
                title = "Daily Team Commission Task",
                badge = "500 GOAL",
                description = "Invite active agents and hit 500 daily commission points to unlock VIP reward tier.",
                rewardText = "Up to 500 IToken"
            )
        )

        val tutorialGuides = listOf(
            TutorialGuide(
                id = "tut_link",
                title = "How to Link a New KYC UPI ID",
                duration = "2 min read",
                steps = listOf(
                    "Open the UPI tab from the bottom navigation bar.",
                    "Tap the blue 'Link New UPI' button below the relink notice.",
                    "Tap 'Partner: select the kyc partner' and choose an available partner like Phonepe, Mobikwik, or Amazon Pay.",
                    "Enter your active UPI handle (e.g., 903****589@ybl) and save."
                )
            ),
            TutorialGuide(
                id = "tut_buy",
                title = "Live Orders & ₹5,000 (+210 Bonus)",
                duration = "3 min read",
                steps = listOf(
                    "Open the Buy tab: live orders from ₹300 up to ₹1,00,000 refresh automatically every 5 seconds.",
                    "Orders ₹5,000+ award 210+ IToken directly, and every ₹5,000 cumulative Buy unlocks an extra +210 Milestone Bonus!",
                    "Tap 'Buy' on any order, enter your 12-digit UTR, and confirm for instant IToken credit."
                )
            ),
            TutorialGuide(
                id = "tut_sell",
                title = "How to Sell IToken & Use Auto Selling",
                duration = "2 min read",
                steps = listOf(
                    "Ensure you have at least one active UPI under UPI -> Sell.",
                    "Toggle 'Auto Selling' on Home or tap 'Sell Faster' / 'Sell Set'.",
                    "Enter the IToken amount to settle and confirm to receive INR directly to your linked UPI."
                )
            )
        )

        val receivingBankAccounts = listOf(
            ReceivingBankAccount(
                id = "kotak_ranjan",
                accountHolderName = "Ranjan Mishra",
                bankName = "Kotak Mahindra Bank",
                accountNumber = "8813891808",
                ifscCode = "KKBK0004581"
            ),
            ReceivingBankAccount(
                id = "nsdl_ayush",
                accountHolderName = "Ayush Mishra",
                bankName = "NSDL Payments Bank",
                accountNumber = "501075163588",
                ifscCode = "NSPB0000002"
            ),
            ReceivingBankAccount(
                id = "fino_priyanka",
                accountHolderName = "Priyanka Piplani",
                bankName = "Fino Payments Bank",
                accountNumber = "20403630920",
                ifscCode = "FINO0000001"
            ),
            ReceivingBankAccount(
                id = "indusind_komal",
                accountHolderName = "Komal",
                bankName = "IndusInd Bank",
                accountNumber = "100296383150",
                ifscCode = "INDB0000447"
            ),
            ReceivingBankAccount(
                id = "jio_rohini",
                accountHolderName = "Rohini Jha",
                bankName = "Jio Payments Bank",
                accountNumber = "000921711553953",
                ifscCode = "JIOP0000001"
            ),
            ReceivingBankAccount(
                id = "boi_sonam",
                accountHolderName = "Sonam",
                bankName = "Bank of India",
                accountNumber = "601910510001699",
                ifscCode = "BKID0006019"
            )
        )

        fun getBankAccountForOrder(orderNo: String): ReceivingBankAccount {
            val idx = kotlin.math.abs(orderNo.hashCode()) % receivingBankAccounts.size
            return receivingBankAccounts[idx]
        }
    }
}
