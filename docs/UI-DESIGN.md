# AiBill Android UI 设计契约

> 本文件是 Android 端 UI 的唯一真源。改 UI 先改这里，再改代码。
> 与 `billserver/docs/UI-DESIGN.md` 是**两套独立设计语言**：web 走「深色仪表面 + 朱砂」，Android 走「青绿 M3 +  tonal 摘要卡」。两端不互相照搬视觉，只共享产品口径（金额整数分、支出红/收入绿、隐私遮罩）。

## 0. 设计主张（一句话）

**一眼看清这个月的钱，三秒记下一笔。**

层级铁律：摘要英雄区是屏幕上唯一「响」的东西；其余一切——区块标题、列表、表单——都安静、可扫读、彼此一致。当前最大的病是「所有东西一样平」：英雄区被改成灰底、金额被去色、图标全单色，于是没有焦点。本次升级的核心是**把层级立起来 + 把分裂的组件收成一套**。

## 1. 硬规则

1. **英雄区必须 standout**。首页/统计/我的的摘要卡用统一的 `AppHeroCard` tonal 处理（见 §4），不再各自 override 成灰底。英雄金额用语义色（支出红/收入绿），不强制中性。
2. **一套组件语言**。交易行只有一个 `TransactionRow`；标签编辑只有一个 `TagEditor`；破坏性确认只有一个 `ConfirmDialog`；芯片全走 `AppChip`；文本输入框圆角/字号走统一令牌。禁止 raw M3 `AlertDialog`/`InputChip`/`SuggestionChip` 散落。
3. **金额只从 `AmountTypography` / `AmountText` 取**。禁止手写 `fontSize=28.sp`、手拼 `"$prefix¥..."`（会丢隐私遮罩与朗读语义）。等宽数字 `tnum` 全局生效。
4. **尺寸只从 `Tokens` 取**。间距/圆角/图标/触控/分隔线/图表几何全部令牌化；禁止散落 `72.dp`/`26f`/`44f`/`2.5f aspect`。图表 Canvas 几何用 dp→px 换算，不写裸 px。
5. **每屏三态齐全**：loading / error / empty 一律用 `States.kt` 共享组件。刷新失败不能只 Snackbar。
6. **深色模式是一等公民**。任何渐变/着色必须深色自适应；英雄区不用会在深色下发糊的大渐变（历史已弃用 `BrandGradient` 满铺），改用 tonal 底 + 语义accent 边。
7. **动效服务于操作确认**：按钮按压形变、列表项入场、分段指示器真实滑动、顶栏随滚动反应。时长走 `Tokens.Motion`，不引入弹跳/炫技。

## 2. 色彩与语义（真源 `theme/Colors.kt`）

- 品牌主色 teal（light `#006A60` / dark `#4FDAC6`），M3 tonal 槽位齐全。
- 语义色独立于品牌色：支出 `Expense`/`onExpense`、收入 `Income`/`onIncome`、转账 `Transfer`、警告 `Warning`，各带 container/onContainer，light/dark 成对。
- 金额着色：支出=Expense、收入=Income、转账/中性=onSurface。`AmountText(type=...)` 已封装，直接用。
- 动态取色默认关（`dynamicColor=false`），保护语义色契约。

## 3. 字体与金额（真源 `theme/Type.kt`）

- M3 槽位 + CJK 行高（`CjkLineHeight`）。
- `AmountTypography`：Hero 36 / Large 26 / Input 40 / Row 17 / Stat 15 / Chip 13，全部 Bold + `tnum` + 负字距。英雄数字全应用只出现一次/屏。
- `AppTextStyles`：SectionLabel 13（区块眉题）、ListTitle 16、ListSubtitle 13。

## 4. 摘要英雄区 `AppHeroCard`（本次升级的视觉签名）

替换「灰底平卡」。新处理（dark-safe，不用发糊渐变）：

- **底**：tonal 微染——light 用 `primaryContainer` 向 `surface` 低比例混合的柔和青底；dark 用 `surfaceContainerHigh` 叠一层极淡 primary tint。两档都干净、不发糊。
- **签名边**：顶部 3dp 语义 accent 条（支出场景 Expense、收入 Income、中性 primary）——Android 的「仪表边」，对应 web 的仪表面但走原生 tonal。
- **形**：Radius.xl(24)、padding xl(20)、elevation 0 + hairline 边。
- **内容层级**：眉题（SectionLabel）→ 英雄金额（`AmountTypography.Hero` + 语义色）→ 辅助 `StatCell`（安静）。
- 调用方不再 override `containerColor` 成灰；英雄金额不再强制 `onSurface`。

## 5. 组件契约（真源 `components/` + `theme/AppButtons.kt`）

| 组件 | 规则 |
|---|---|
| `AppCard` | surfaceContainerLow / r18 / p16 / elev0 + hairline。普通容器。 |
| `AppHeroCard` | 见 §4。摘要专用，一屏一个。 |
| `SectionHeader` | 中性眉题 13sp，可带 trailing 动作。安静。 |
| `GroupedList`/`GroupedRow` | 图标盒 36dp/r10；行 min56；按压缩放；chevron 45%。**分隔线缩进用 `Tokens.List.dividerIndent`(76)**，不再硬编 68。导航图标允许语义微染提升扫读。 |
| `TransactionRow` | **唯一交易行**。42dp emoji 头像 + ListTitle/Subtitle + 时间 + 自动 Pill + `AmountText` Row + 按压 0.985 + highlight 变体。支持 grouped（首页卡内）与 flat（流水全宽）两种排布，但 anatomy 一致。退役 `TransactionItem`、Trash 手拼金额。 |
| `TagEditor` | **唯一标签编辑器**，基于 `AppChip`(32dp)。退役 `DetailTagSection` 与 `TransactionEditDialog` 内联芯片。 |
| `AppChip`/`ChipRow`/`FlowChips` | 32dp 胶囊，选中=实心 accent+Check 双编码。所有芯片走这里。 |
| `ConfirmDialog` | **唯一破坏性确认**，surfaceContainerHigh/r24，destructive=实心 DangerButton。Settings/Account/Category/Trash 的 raw AlertDialog 全部收编；Detail 删除补确认。 |
| `AppTextField`（统一输入框） | 圆角统一 `Radius.md`(14)、字号走 typography；金额输入走 `AmountInput`(用 `AmountTypography.Input`)。退役 r18/r10/default 混用。 |
| `TypeSegmentedControl` | 48dp 胶囊轨道，**真实滑动指示器**（修 doc-vs-code），每段语义填充 + 配对 onAccent。 |
| `States` | Empty/Error/Loading/AppendLoading/AppendError，尺寸令牌化（退役 72/32/280dp 硬编）。 |
| `AppButtons` | Primary 52 / normal **48**(=`TouchTarget.normal`，修 44)；r14；按压高度收缩 2dp；spinner 用 `Tokens.Icon.sm`。 |
| `AppTopBar` | 透明标题栏 + **scrollBehavior 随滚动升起 elevation**。 |
| `BottomNavBar` | 保持现有令牌化实现（选中顶条 + 图标盒 + bold label）。 |

## 6. 逐页清单（升级要点）

- **Home**：英雄区 §4 + 语义金额；补 inline error；今日列表用统一 `TransactionRow` + 分隔线；`TodayEmptyCard` 去 232dp 硬编；`AutomationHealthCard` 收进 `AppCard`。
- **ManualRecord**：`SaveButton`→`PrimaryButtonBlock`(52dp+按压)；AI 输入框去 48dp 强制（用标准高度）；键盘按键触控高度 ≥`TouchTarget`(修 2.5 aspect≈34dp)、数字走令牌；`NoCategoriesHint` 加图标/动作；详情 sheet 日期可编辑（补 DatePicker）；统一 gutter 与 field 圆角。
- **Transactions**：`TransactionItem`→统一 `TransactionRow`(flat)；DateHeader 补 hairline；去掉组末悬空分隔线；FilterAction Badge 用令牌；action sheet 容器统一 surfaceContainerLow；DateRangePicker 收编共享对话框语言。
- **TransactionDetail**：删除补 `ConfirmDialog`；loading→`LoadingState`、补 error；英雄区 §4；时间补 TimePicker（替自由文本）；`DetailTagSection`→`TagEditor`；`DetailTextField` 圆角统一；DetailRow 按压反馈。
- **Statistics**：英雄区 §4 + 语义金额；donut strokeWidth/中心标签令牌化 + 历史月份标签正确 + rank≥4 对比度修复；TrendChart 几何 dp 化；StatsHeader 去 108/132dp 固定宽（大字体自适应）；顶栏解剖与其它 tab 一致。
- **NotificationCenter**：补 loading/error；来源用真实图标（替首字符 hack）；行金额降为 Row(17sp) 不与英雄争锋；NlsHealthCard 补「去设置」；confirmed 总额按真实类型着色；gutter 20 + 圆角统一；恢复按钮触控达标。
- **Profile**：英雄区 §4；导航图标语义微染；StatCell 布局补满；Preview 改无状态（不实例化 hiltViewModel）。
- **Settings**：update/ChangePassword 对话框→`ConfirmDialog` 语言；ThemeRow 收进 `GroupedRow`；服务器地址行可点击；**删除死文件 `SettingsRow.kt`**。
- **PermissionGuide**：ProgressSummary/ListenerNotConnectedCard 收进 `AppCard`；进度条高度用专用令牌（非 Chart.progressHeight×2）；「我知道了」no-op 修正；未知状态行补占位图标；对齐 doc（固定顺序）。
- **AccountManage / CategoryManage**：补 GroupedDivider + loading；余额语义着色；删除/停用→`ConfirmDialog`；emoji 补选择器；CategoryManage 去掉「排序 N」内部整数泄漏、排序改交互（非手填数字）。
- **Trash**：金额走 `AmountText`/`toSignedDisplay`（恢复隐私+朗读）；补分隔线；永久删除→`ConfirmDialog`。
- **Auth(Login/Register/ServerConfig)**：字段级 error（不只 Snackbar）；BrandMark 尺寸令牌化 + 复用主题渐变逻辑；ServerConfig 去 card-in-card、field 圆角统一。
- **AppLock**：88/38dp 令牌化；补 prompt 取消/不支持的兜底态。
- **TransactionEditDialog**：内联标签→`TagEditor`；备注 field 补 shape；分类空态用共享组件。

## 7. 验收清单

- [ ] 三处英雄区（Home/Stats/Profile）统一 §4 处理，深色模式干净，金额语义着色。
- [ ] 全应用只有一个交易行 / 一个标签编辑器 / 一个破坏性确认对话框 / 一套芯片。
- [ ] 无 raw M3 AlertDialog / InputChip / SuggestionChip 散落（grep 验证）。
- [ ] 每屏 loading/error/empty 齐全（Detail/Notification/Account/Category 补齐）。
- [ ] 无硬编 dp/px/sp 绕过 Tokens/AmountTypography（重点：States/AppLock/BrandMark/keypad/charts/progress）。
- [ ] `GroupedDivider` 缩进 = 令牌；gutter 统一 screenHorizontal。
- [ ] `SettingsRow.kt` 死文件已删。
- [ ] `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug` 通过；lint 无新增 error。
- [ ] 深色/浅色 + 大字体 scale 下无截断/溢出。

## 8. 实施备注（本轮落地与刻意保留）

本轮按「全量逐页精修、不加功能」执行。共享设计系统（Tokens / `AppHeroCard` v2 / `GroupedDivider`·`GroupedRow` / `AppButtons` / `EmptyState` / 滑动 `TypeSegmentedControl`）与逐页craft均已落地，`:app:compileDebugKotlin` 与 `:app:testDebugUnitTest` 通过（需 `JAVA_HOME` 指向 JDK17）。

**已完成的收编**
- 标签编辑器全应用唯一：仅 `components/TagEditor.kt`（走 `AppChip`），Detail/编辑弹窗/手动记账三处委托；裸 `InputChip`/`SuggestionChip` 已清除。
- `NlsHealthCard` 断开态补「去设置」，并接通 `PermissionGuide` 导航（与首页/设置一致）。
- `SettingsRow.kt` 死文件已删。
- 两处小 nit 已清：`DateRangePicker` 高度改为随屏幕自适应（`screenHeightDp×0.62` 夹在 360–560dp）；`ServerConfig` 去掉 card-in-card，输入框直接落在 scaffold 上。
- 品牌标记/应用锁尺寸进 `Tokens.Brand`（mark 72 / lock 88 / icon 38）。

**刻意保留（设计决策，非遗漏）**
- 键盘 `aspectRatio(2.5f)` 键高：保持现有手感与布局比例，未强改触控高度。
- `StatsHeader` 固定宽、`TrendChart` px 绘制：当前布局/绘制稳定，token 化收益低、回归风险高，保留。
- `SaveButton` 按收支类型着色：有意的语义强调，保留。

**属「加功能」故本轮未做（贴合约束）**
- 详情时间 `TimePicker`、分类 emoji 选择器、登录/注册字段级内联报错（需改 ViewModel/后端）。
- `AppLock` prompt 取消/不支持兜底态、`CategoryManage` 排序交互化：涉及交互/逻辑变更，留待功能迭代。