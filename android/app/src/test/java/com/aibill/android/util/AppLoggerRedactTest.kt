package com.aibill.android.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * [AppLogger.redact] 回归：通知原文进持久日志前必须脱敏成「前 N 字 + 长度 + hash」，
 * 全文不落 app_logs（PRODUCT.md §6.1（日志脱敏））。
 */
class AppLoggerRedactTest {

    @Test
    fun `long text keeps head and ellipsis with length and hash`() {
        val text = "微信支付收款到账通知：你已成功收款人民币32.50元，付款方备注打车费"
        val out = AppLogger.redact(text)
        assertTrue(out.startsWith("「" + text.take(12) + "…」"), out)
        assertTrue(out.contains("len=${text.length}"), out)
        assertTrue(Regex("hash=[0-9a-f]{8}").containsMatchIn(out), out)
        // 完整金额/商户不得出现在脱敏结果里
        assertFalse(out.contains("32.50"), out)
    }

    @Test
    fun `short text has no ellipsis`() {
        val out = AppLogger.redact("支出32元")
        assertTrue(out.startsWith("「支出32元」"), out)
        assertFalse(out.contains("…"), out)
        assertTrue(out.contains("len=5"), out)
    }

    @Test
    fun `hash is stable for same input and differs for different input`() {
        val a = AppLogger.redact("同一笔交易 ¥100")
        val b = AppLogger.redact("同一笔交易 ¥100")
        val c = AppLogger.redact("另一笔交易 ¥100")
        assertEquals(a, b)
        val ha = Regex("hash=([0-9a-f]{8})").find(a)!!.groupValues[1]
        val hc = Regex("hash=([0-9a-f]{8})").find(c)!!.groupValues[1]
        assertFalse(ha == hc, "不同原文应得到不同 hash")
    }

    @Test
    fun `custom head length respected`() {
        val out = AppLogger.redact("0123456789abcdef", headChars = 4)
        assertTrue(out.startsWith("「0123…」"), out)
    }
}
