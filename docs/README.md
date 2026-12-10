# 文档索引

文档按「跨端产品层 + 各端实现层」分级。**产品口径以 `product/` 为准，API 契约以 `server/API.md` 为准**；
各端文档只描述本端实现，不重复定义口径。

## 分级结构

```
docs/
├── product/            # 跨端产品层（三端共同遵守）
│   ├── FEATURES.md     # 产品与功能总览：定位、功能现状、产品口径、路线图
│   └── GLOSSARY.md     # 术语表
├── android/            # Android 客户端（代码在 android/，文档内路径相对 android/）
│   ├── PRODUCT.md      # Android 产品定义与差异化能力
│   ├── ARCHITECTURE.md # 分层架构、通知入账链路、规则同步、测试基建
│   ├── UI-DESIGN.md    # 设计语言（青绿 M3）
│   └── CONTRIBUTING.md # 开发、构建、发布流程
├── server/             # 后端（代码在 server/）
│   ├── API.md          # API 契约（跨端唯一真源）
│   ├── ARCHITECTURE.md # 服务架构、部署、文档纪律
│   └── DATA.md         # 数据模型与存储约定（金额单位分、北京时间等）
└── web/                # Web 前端（代码在 web/）
    └── UI-DESIGN.md    # 设计语言（深色仪表面 + 朱砂）
```

## 阅读顺序

1. **了解产品**：[product/FEATURES.md](product/FEATURES.md) → [product/GLOSSARY.md](product/GLOSSARY.md)
2. **接 API**：[server/API.md](server/API.md)（契约）+ [server/DATA.md](server/DATA.md)（存储约定）
3. **按端深入**：
   - Android：[android/PRODUCT.md](android/PRODUCT.md) → [android/ARCHITECTURE.md](android/ARCHITECTURE.md) → [android/CONTRIBUTING.md](android/CONTRIBUTING.md)
   - 后端：[server/ARCHITECTURE.md](server/ARCHITECTURE.md)
   - Web：[web/UI-DESIGN.md](web/UI-DESIGN.md)

## 约定

- Android 与 Web 是**两套独立设计语言**，不互相照搬视觉，只共享产品口径（见各自 UI-DESIGN.md）。
- `android/` 文档中的代码路径（`app/…`、`scripts/…`）相对 `android/` 工程根；
  其余文档中的 `server/…`、`web/…` 路径相对仓库根。
- 文档纪律（何时必须更新哪份文档）见 [server/ARCHITECTURE.md §8](server/ARCHITECTURE.md)。