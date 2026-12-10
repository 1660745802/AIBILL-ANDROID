package com.aibill.android.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * 正文优先级守卫：InboxStyle 计数摘要必须让位给 EXTRA_TEXT_LINES 的真实交易，
 * 而正常单笔文案不能被历史行抢走。
 */
class NotificationBodyPickerTest {
    @Test
    @DisplayName("BigText 优先于其它一切来源")
    fun bigTextWins() {
        assertEquals("支出 ¥100", NotificationBodyPicker.pick("支出 ¥100", "msg", "text", "line"))
    }

    @Test
    @DisplayName("BigText 为空时取 MessagingStyle 最新 incoming")
    fun messagingSecond() {
        assertEquals("msg", NotificationBodyPicker.pick("", "msg", "text", "line"))
    }

    @Test
    @DisplayName("InboxStyle 计数摘要让位给行内容")
    fun countSummaryYieldsToLines() {
        assertEquals(
            "支出 ¥50",
            NotificationBodyPicker.pick("", "", "您有2笔交易", "支出 ¥50"),
        )
    }

    @Test
    @DisplayName("正常单笔文案保持优先（不被历史行抢走）")
    fun normalTextKeepsPriority() {
        assertEquals(
            "您尾号1234的账户支出100元",
            NotificationBodyPicker.pick("", "", "您尾号1234的账户支出100元", "旧交易 ¥1"),
        )
    }

    @Test
    @DisplayName("带金额的计数形态不算摘要")
    fun countWithAmountIsNotSummary() {
        assertFalse(NotificationBodyPicker.isCountSummary("您有1笔消费100元"))
        assertEquals(
            "您有1笔消费100元",
            NotificationBodyPicker.pick("", "", "您有1笔消费100元", "line"),
        )
    }

    @Test
    @DisplayName("text 为空时回退行内容")
    fun blankTextFallsBack() {
        assertEquals("line", NotificationBodyPicker.pick("", "", "", "line"))
    }

    @Test
    @DisplayName("摘要形态识别：命中与误杀防护")
    fun summaryPatterns() {
        assertTrue(NotificationBodyPicker.isCountSummary("您有2笔交易"))
        assertTrue(NotificationBodyPicker.isCountSummary("共3条新消息"))
        assertTrue(NotificationBodyPicker.isCountSummary("收到2笔交易提醒"))
        assertFalse(NotificationBodyPicker.isCountSummary("支出 ¥100"))
        assertFalse(NotificationBodyPicker.isCountSummary("您尾号1234的账户支出100元"))
    }
}
