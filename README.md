# 💰 Bill — AI 记账

自部署的 AI 个人财务工作台，单仓库（monorepo）包含三端：

- **Android 客户端**（`android/`）：记账主入口——通知自动入账、AI 一句话记账、手动兜底
- **后端**（`server/`）：Fastify + TypeScript + SQLite，统一 API、AI 解析、规则真源、App 版本分发
- **Web 前端**（`web/`）：数据整合端——看账、对账、资产全景、分析、管理面板

> 实测 91% 的记账来自 Android 通知自动入账，Web 负责整合与分析。
> 产品定位、功能现状与跨端口径见 [docs/product/FEATURES.md](docs/product/FEATURES.md)。

## 📁 仓库结构

```
bill/
├── android/            # Android 客户端（Kotlin + Compose，独立 Gradle 工程）
├── server/             # 后端（Fastify 5 + TS 5.8 + SQLite，Node ≥ 20）
├── web/                # Web 前端（Vue 3.5 + TailwindCSS，Node ≥ 20.19）
├── docs/               # 分级文档（product / android / server / web，见 docs/README.md）
├── scripts/            # 仓库级脚本（API 文档生成、功能分诊、E2E）
├── Dockerfile          # 多阶段构建：web 产物由后端一并托管
└── docker-compose.yml  # 一键部署
```

## 🚀 快速开始

### Docker 部署（推荐）

```bash
cp server/.env.example .env   # 编辑 JWT_SECRET / ADMIN_PASSWORD / AI_API_KEY 等
docker compose up -d          # 构建并启动，访问 http://localhost:3000
```

数据持久化在 `${BILL_DATA_DIR:-~/.bill}`；通知规则真源 `server/config/rules.json` 以只读挂载进容器。

### 本地开发

```bash
# 后端（:3000）
cd server && npm install && cp .env.example .env && npm run dev

# Web（:5173，代理到后端）
cd web && npm install && npm run dev

# Android：用 Android Studio 打开 android/，或
cd android && ./gradlew assembleDebug
```

Android 首次启动在应用内配置服务器地址（模拟器访问宿主机用 `http://10.0.2.2:3000`）。

### 测试与质量门禁

```bash
cd server && npm test                 # vitest，83 个测试文件
cd android && ./gradlew :app:detekt :app:testDebugUnitTest :app:koverVerifyDebug
```

CI（`.github/workflows/ci.yml`）：detekt 零存量 + Kover 行覆盖率门禁（debug 变体）。

## 📚 文档

文档分级索引见 [docs/README.md](docs/README.md)。常用入口：

| 文档 | 内容 |
|------|------|
| [产品与功能总览](docs/product/FEATURES.md) | 定位、功能现状、跨端产品口径、路线图 |
| [API 契约](docs/server/API.md) | 95 个端点，Web / Android 共用 |
| [Android 架构](docs/android/ARCHITECTURE.md) | 客户端分层、通知入账链路、测试基建 |
| [后端架构](docs/server/ARCHITECTURE.md) | 服务分层、部署、文档纪律 |
| [术语表](docs/product/GLOSSARY.md) | 跨端统一术语 |

## 📦 Android 发布

`android/scripts/upload_apk.sh` 构建 release APK 并发布到自部署后端（`--github` 同时发 GitHub Releases）；
应用内更新检查指向本仓库 Releases。详见 [docs/android/CONTRIBUTING.md](docs/android/CONTRIBUTING.md)。