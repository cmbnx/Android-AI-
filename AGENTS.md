# AGENTS.md · 小学生 AI 学习助手 (xuexiapp)

> 面向 6–12 岁小学生的 Android AI 学习应用
> 包名: `com.example.xuexiapp` | 语言: Kotlin | UI: Jetpack Compose + Material 3

---

## 一、项目架构

```
com.example.xuexiapp/
├── MainActivity.kt              # 主界面：对话 + 学科选择 + 拍照/语音按钮
├── XuexiappApp.kt               # Application 类，Hilt 入口
│
├── ai/glm/
│   └── GlmAiService.kt          # AI 对话服务（glm-4-flash + glm-4v-flash）
│
├── core/
│   ├── database/
│   │   ├── AppDatabase.kt       # Room 数据库定义
│   │   ├── KnowledgeItemDao.kt  # 知识点 DAO（按学科/年级/版本/单元查询）
│   │   └── KnowledgeItemEntity.kt # 知识点实体（学科→年级→学期→版本→单元→知识点）
│   ├── di/
│   │   ├── DatabaseModule.kt    # Hilt 模块：提供 Room DB + DAO
│   │   └── NetworkModule.kt     # Hilt 模块：提供 OkHttp + Retrofit + GlmApi
│   └── network/
│       ├── GlmApi.kt            # Retrofit 接口（POST chat/completions）
│       └── GlmModels.kt         # 请求/响应模型（支持文本 + 多模态图片）
│
├── feature/
│   ├── chat/
│   │   └── ChatViewModel.kt     # 主 ViewModel：对话状态 + 学科选择 + AI 调用
│   ├── ocr/
│   │   └── ImageUtil.kt         # Bitmap → Base64 转换工具
│   └── subject/
│       ├── Subject.kt           # 学科枚举（语文/数学/英语/科学/其他）
│       ├── Grade.kt             # 年级数据类（1–6）
│       ├── TextbookVersion.kt   # 教材版本枚举（人教版/苏教版/沪教版）
│       └── SubjectSelectionBar.kt # 顶部选择栏 UI + 版本选择弹窗
│
├── knowledge/
│   ├── KnowledgeRepository.kt   # 知识库仓库（封装 Room 查询）
│   └── KnowledgeSeedData.kt     # 种子数据（人教版+苏教版 三年级数学）
│
└── ui/theme/
    ├── Color.kt                 # 色彩定义（珊瑚红 + 青绿 + 暖黄）
    ├── Theme.kt                 # Material 3 浅色主题
    └── Type.kt                  # 字体排版
```

---

## 二、用户交互流程

```
顶部栏: [📐 数学 ▼]  [选择年级 ▼]  [人教版 ▼]

点击「选择年级」
  → 下拉选择 1-6 年级
  → 弹出版本选择对话框（人教版 / 苏教版 / 沪教版）
  → 确认后对话区显示「已设置：数学 · 3年级 · 人教版」

底部输入区:  🎤 语音  |  输入框  |  📷 拍照  |  ➤ 发送
```

---

## 三、AI 模型架构（双模型共存）

```
文字对话：
  sendMessage(text)
    → ChatViewModel → GlmAiService.chat()
    → glm-4-flash（智谱 GLM-4-Flash）
    → 系统提示词注入学科/年级/版本上下文
    → 返回 AI 回复

拍照识别：
  analyzeImage(base64)
    → ChatViewModel → GlmAiService.chatWithImage()
    → glm-4v-flash（智谱 GLM-4V-Flash，多模态）
    → 系统提示词 + 图片 Base64
    → 返回识别+解答
```

### API 配置

| 配置项 | 值 |
|--------|-----|
| Base URL | `https://open.bigmodel.cn/api/paas/v4/` |
| 认证 | Header: `Authorization: Bearer {key}` |
| API Key | 存储在 `local.properties` → `glm.api.key` → `BuildConfig.GLM_API_KEY` |

### 系统提示词

```
"你是一位耐心、风趣、专业的小学生学习助手，专门为6-12岁的小学生解答学习问题。
当前学习范围：{学科} · {年级} · {版本}
请遵守以下规则：
1. 使用简单易懂的语言
2. 回答尽量生动有趣
3. 多鼓励孩子，不批评、不否定
4. 每次回答控制在200字以内
5. 用中文回答，适当使用emoji"
```

---

## 四、技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 语言 | Kotlin | 2.1.20 |
| UI | Jetpack Compose + Material 3 | BOM 2024.12.01 |
| 架构 | MVVM + Repository | — |
| DI | Hilt (Dagger) | 2.51.1 |
| 网络 | Retrofit + OkHttp + Gson | 2.11.0 / 4.12.0 |
| 数据库 | Room (SQLite) | 2.6.1 |
| 异步 | Kotlin Coroutines + Flow | 1.9.0 |
| 构建 | Gradle (Kotlin DSL) + Version Catalog | AGP 8.7.3 / Gradle 8.11.1 |
| AI | 智谱 GLM (glm-4-flash + glm-4v-flash) | — |
| 语音 | Android SpeechRecognizer (RecognizerIntent) | 系统内置 |
| 拍照 | ActivityResultContracts.TakePicturePreview | Compose API |
| 最低 SDK | Android 8.0 (API 26) | — |
| 目标 SDK | Android 14 (API 36) | compileSdk: 36 |

---

## 五、数据模型

### 知识点 (KnowledgeItemEntity)

```
学科 → 年级 → 学期 → 教材版本 → 单元 → 知识点
```

字段: `id, subject, grade, semester, textbookVersion, unitName, unitOrder, topicName, topicContent, difficulty`

### 种子数据

- 人教版 三年级上册数学（4 单元）
- 苏教版 三年级上册数学（4 单元）
- 沪教版（枚举已加，内容待录入）

---

## 六、已知问题与处理

| 问题 | 状态 | 处理 |
|------|------|------|
| 语音识别在国产手机上不可用 | 已处理 | 检测可用性，不支持时 Toast 提示而非崩溃 |
| Release 构建 R8 混淆导致网络类丢失 | 已处理 | proguard-rules.pro 已加 Retrofit/OkHttp/Gson 规则 |
| 模拟器 DNS 无法解析 open.bigmodel.cn | 模拟器问题 | 需冷启动或手动配 DNS (114.114.114.114) |
| 手机 DNS 无法解析（Unable to resolve host） | 网络问题 | 切换 WiFi/移动网络 |
| 图标过大（2MB PNG） | 待优化 | 功能正常，后续用 Android Studio Image Asset 工具生成 |

---

## 七、开发备忘

- `local.properties` 包含 API Key，已加入 `.gitignore`，不提交
- `.gradle/`, `build/`, `.idea/`, `*.apk` 已在 `.gitignore` 中排除
- 切换 Debug/Release：`Build → Select Build Variant`
- ProGuard 规则在 `app/proguard-rules.pro`
- 语音按钮自动检测设备是否支持语音识别
- GLM API 错误会显示具体原因，不再只显示「网络连接失败」
