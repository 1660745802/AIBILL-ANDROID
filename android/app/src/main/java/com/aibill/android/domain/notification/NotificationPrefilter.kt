package com.aibill.android.domain.notification

/**
 * 预筛：调 AI 之前「这条通知值不值得当账」的唯一判定入口。
 *
 * ## 收口了什么
 *
 * 判据此前漏在三个平台 adapter 里，而且**三套口径不一致**：
 * - NLS 跑 7 步预筛（含「汇总日报」与「促销句式」两道代码层判据）；
 * - SMS 只跑 2 步（支付特征 + 营销词），促销/日报文案会直接送去调 AI；
 * - A11Y 自带一套防抖/冷却，且完全不查上述任何判据。
 * 于是「同一条促销短信从短信 App 进」与「同一条促销推送从 NLS 进」结论相反。
 *
 * 现在三条 adapter 只做**平台翻译**（`StatusBarNotification` / `SmsMessage[]` /
 * `AccessibilityNodeInfo` → [Capture]），判定链与每源状态全部收在本 module 后面。
 *
 * ## 与入账 module 的分工
 *
 * - 本 module 回答「**要不要写**」，实现 `data/notification/NotificationPrefilterImpl`；
 * - 入账 module（[com.aibill.android.domain.record.RecordIntake]）回答「**怎么写**」。
 *
 * 下游（AI 解析与校验、评分窗口、跨渠道去重、未解析原文捕获、`auth_pending` 重放）
 * 各是一个独立 module，由 [com.aibill.android.service.NotificationProcessor] 接线调度，本 module 一律不碰。
 * 熔断也只在这里**查询**，状态由 `domain/notification/AiCircuitBreaker` 独占。
 *
 * ## 作用域：判据三渠道一致，状态闸只对 NLS
 *
 * 文本判据（自身通知 / 空文本 / 系统摘要 / 日报汇总 / 促销句式 / 营销词 / 账务判据）
 * 三渠道完全一致；**内容级状态闸**（[BlockReason.DUPLICATE_CONTENT] / [BlockReason.AI_MEMORY] /
 * [BlockReason.AI_MUTED] / [BlockReason.DB_DUPLICATE]）只在 NLS 开启——
 * 下游明写「同渠道同包名同金额 = 两笔真实交易」，对 SMS/A11Y 闸住同文本的第二条就是丢账。
 * 理由与历史依据见 `data/notification/NotificationPrefilterImpl` 的类 KDoc。
 *
 * ## 与云控 `precheck` 的关系
 *
 * 本链是客户端**自有**判据（自身通知 / 系统摘要 / 日报 / 促销 / 营销 / 账务判据 / 状态闸），
 * 与云控 `precheck`（服务端 tier 档位链，见 `domain/notification/Precheck.kt`）是两套分类学，
 * 服务端与契约都明确**不做映射表**。云控判据在本链**之后**执行：命中 tier 0/4 → 拦并按其
 * `rule_id` 计数；不可用 → 降级放行。
 *
 * ## 时间口径
 *
 * 判定链里的所有窗口都以 [Capture.receivedAt] 为「现在」——候选进入本 module 的那一刻。
 * 三个字段同源的意义与入账 module 的 `RecordMoment` 一致：窗口判定与去重键必须落在同一时刻。
 */
interface NotificationPrefilter {

    /**
     * 判定一条候选。
     *
     * 拦截（[Verdict.Block]）一律是**丢弃**：本 module 只回答「值不值得调 AI」，
     * 它不持有任何待审/补偿队列——需要留存的通知在下游由 `auth_pending` 机制负责。
     *
     * suspend 的唯一原因是最后一步 DB 1s 去重（跨渠道共享 `notification_records`）。
     */
    suspend fun evaluate(capture: Capture): Verdict
}

/** 三个平台入口。只影响日志 tag 与熔断的作用域，不影响判据本身。 */
enum class SourceChannel(val logTag: String) {
    NLS("NLS"),
    SMS("SMS"),
    A11Y("A11Y"),
}

/**
 * 一条候选通知：adapter 翻译完平台对象之后的全部判据输入。
 *
 * @param packageName NLS/A11Y 是应用包名，SMS 是 `sms:<发件号码>`（与审计记录同口径）
 * @param title 通知标题（A11Y 固定为「支付成功」）
 * @param fullText 合并后的正文，**所有文本判据都只看它**（NLS 已把标题拼进去）
 * @param receivedAt 到达时刻，同时是判定链的「现在」
 * @param pageText A11Y 专用：本页可见文本（去噪+截断后）——供预筛判「列表页」，**不参与 AI 输入**。
 *   其它渠道为 null。
 */
data class Capture(
    val channel: SourceChannel,
    val packageName: String,
    val title: String,
    val fullText: String,
    val receivedAt: Long,
    val pageText: String? = null,
)

/** 判定结果。放行时原样回传 [Capture]，调用方不必自己留着。 */
sealed interface Verdict {

    /** 值得当账，交给下游 [com.aibill.android.service.NotificationProcessor.process]。 */
    data class Pass(val capture: Capture) : Verdict

    /**
     * 不值得当账。[reason] 供测试与日志定位，[detail] 是人读的现场信息。
     *
     * @param blockedBy 触发拦截的规则 id（契约 §11 的 `rule_id`）：客户端自有判据是
     *   `client_only.<BlockReason>`，云控 `precheck` 直接是它下发的 `precheck.<reason>`。
     *   它就是查归表/上报计数用的同一个键（键口径同源，不另起名字）。
     * @param action 本次拦截实际采取的策略：缺省 [BlockAction.BLOCK]；
     *   [BlockAction.SAMPLE] 表示同时已采样上报。[BlockAction.FORWARD] **不会**产生 Block。
     */
    data class Block(
        val reason: BlockReason,
        val detail: String,
        val blockedBy: String = PrefilterStats.clientOnlyKey(reason),
        val action: BlockAction = BlockAction.BLOCK,
    ) : Verdict
}

/**
 * 拦截原因。
 *
 * 每一个都对应真实发生过的一次漏记/刷屏，补一条就要能在 [docs/android/ARCHITECTURE.md] §2.4 的踩坑清单里找到出处。
 * 新增分支请连同「为什么不能用词表解决」一起写进 KDoc。
 */
enum class BlockReason {
    /** 本 App 自己的通知被自己的监听读回来（自动入库回执 / 待审确认弹窗） */
    SELF_NOTIFICATION,

    /** 内存内容去重：同包名 + 同内容在 5s 内重复投递（**仅 NLS**） */
    DUPLICATE_CONTENT,

    /** 正文为空 */
    BLANK_TEXT,

    /** 系统「正在运行」分组摘要 */
    SYSTEM_GROUP_SUMMARY,

    /** 汇总/日报类通知：金额是区间总计而非单笔交易 */
    SUMMARY_REPORT,

    /** 促销句式：花N得M / 0元兑 / 加赠N */
    PROMO_SENTENCE,

    /** 命中营销词表且不含强交易特征 */
    MARKETING,

    /** 账务判据不通过（per_package / default_rule / 旧硬编码兜底） */
    NOT_FINANCIAL,

    /**
     * A11Y 账单/明细**列表页**（**仅 A11Y 且 adapter 填了 [Capture.pageText] 时生效**）。
     *
     * 为什么不能用词表解决：银行/支付 App 的账单页每行常带「交易成功」+ 各自金额，
     * 词表判据逐行都通过；而本地 `金额|商户|pageToken` 去重因每行金额不同也逐行放行，
     * 结果整页滚动会逐行送 AI。这是**页面级结构**（金额节点 ≥3 且命中列表词），
     * 而不是「这句话像不像账」，所以放在判定链最前面一次拦掉整页。
     */
    LIST_PAGE,

    /** 长窗内容记忆：同内容 5 分钟内不重复调 AI（**仅 NLS**） */
    AI_MEMORY,

    /** 单包 AI 熔断中（连续失败 N 次），**仅 NLS**，见 [NotificationPrefilterImpl] 的作用域说明 */
    AI_MUTED,

    /** DB 1s 去重命中（同包名 + 同内容刚写过，**仅 NLS**） */
    DB_DUPLICATE,

    /**
     * 云控 `precheck` 判据命中 tier ∈ {0,4}（跨端契约 §3）。
     *
     * 与上面所有分支的区别：它是**服务端下发的同源判据**，命中规则 id 会原样作为
     * ⑤ 上报的键（`precheck.<reason>`），与 `ai_parse_filters` 同口径。
     * 排在整条链**最后**（所有客户端自有判据之后），不可用/未知 schema 时降级放行。
     */
    PRECHECK,
}
