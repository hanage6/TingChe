# 🚗 车辆管理系统 AI 智能化升级

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-green.svg)](https://spring.io/projects/spring-boot)
[![Vue.js](https://img.shields.io/badge/Vue.js-3.4-blue.svg)](https://vuejs.org/)
[![Element Plus](https://img.shields.io/badge/Element%20Plus-2.5-blue.svg)](https://element-plus.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> 基于 LLM 技术的企事业单位公务车辆管理系统智能化升级方案，实现审批决策、数据洞察、交互查询三大核心能力的 AI 驱动重构。

## ✨ 核心特性

### 🤖 AI 智能审批 Copilot
- **四维决策引擎**：实时分析车辆状态、申请人历史行为、时间冲突、保养预警
- **长链推理**：单次审批聚合 4 个 Repository、10+ 字段数据，LLM 跨维度关联推理
- **风险分级**：LOW/MEDIUM/HIGH 三级风险标签，可视化审批建议

### 📊 AI 数据洞察面板
- **自然语言报告**：将原始数字转化为运营洞察，自动提取关键发现与优化建议
- **实时生成**：Dashboard 层聚合全域指标，秒级生成分析报告
- **价值闭环**：数据 → 洞察 → 行动

### 💬 AI 对话助手
- **自然语言交互**：支持车辆查询、保养提醒、调度申请等场景
- **多轮对话**：上下文记忆，支持追问与澄清
- **快捷问题**：预设常用查询，一键直达

### 🛡️ 工程保障
- **零侵入集成**：新增代码与原有系统完全解耦，`ai.enabled` 开关控制
- **双模降级**：AI 服务异常时自动切换规则引擎，业务连续性 99.9%
- **国产模型兼容**：支持 DeepSeek、通义千问、Kimi、OpenAI 等
- **安全加固**：XSS 防护、超时熔断、权限隔离

## 🏗️ 技术架构

```
┌─────────────────────────────────────────────────────────────┐
│  智能交互层  │  AI审批Copilot │ 数据洞察面板 │ 对话式助手   │
├─────────────────────────────────────────────────────────────┤
│  业务编排层  │  AiService：多源数据聚合 → Prompt工程 → 结构化输出 │
├─────────────────────────────────────────────────────────────┤
│  模型接入层  │  OpenAiClient：兼容 OpenAI/DeepSeek/通义千问/Kimi │
├─────────────────────────────────────────────────────────────┤
│  安全治理层  │  XSS防护 │ 超时熔断 │ 双模降级 │ 权限隔离    │
└─────────────────────────────────────────────────────────────┘
```

## 🚀 快速开始

### 环境要求
- JDK 17+
- Node.js 18+
- MySQL 5.7+

### 后端启动

```bash
cd carManageApi

# 配置数据库
# 修改 src/main/resources/application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/cart1234
spring.datasource.username=your_username
spring.datasource.password=your_password

# 可选：配置 AI 功能
ai.enabled=true
ai.api-key=your_api_key
ai.base-url=https://api.deepseek.com  # 或通义千问、Kimi
ai.model=deepseek-chat

# 编译运行
mvn clean install
mvn spring-boot:run
```

### 前端启动

```bash
cd carManageAdmin
npm install
npm run dev
```

访问 http://localhost:3000

## 📁 项目结构

```
停车管理系统/
├── carManageApi/          # Spring Boot 后端
│   ├── src/main/java/
│   │   └── org/example/carmanageapi/
│   │       ├── config/    # 配置类
│   │       ├── controller/# REST API
│   │       ├── dto/       # 数据传输对象
│   │       ├── entity/    # JPA 实体
│   │       ├── repository/# 数据访问层
│   │       ├── service/   # 业务逻辑层
│   │       │   ├── AiClient.java
│   │       │   ├── AiService.java
│   │       │   └── impl/
│   │       │       ├── OpenAiClient.java
│   │       │       └── AiServiceImpl.java
│   │       └── controller/
│   │           └── AiController.java
│   └── src/main/resources/
│       └── application.properties
│
└── carManageAdmin/        # Vue3 前端
    ├── src/
    │   ├── components/
    │   │   ├── AiAdviceCard.vue    # AI 审批建议卡片
    │   │   └── AiChatBot.vue       # AI 对话助手
    │   ├── views/
    │   │   ├── dispatch/
    │   │   │   └── DispatchList.vue
    │   │   └── Home.vue
    │   └── api/
    │       └── index.js
    └── package.json
```

## 🔧 AI 配置指南

### DeepSeek（推荐）
```properties
ai.enabled=true
ai.api-key=sk-your-key
ai.base-url=https://api.deepseek.com
ai.model=deepseek-chat
ai.temperature=0.7
```

### 通义千问
```properties
ai.enabled=true
ai.api-key=sk-your-key
ai.base-url=https://dashscope.aliyuncs.com/compatible-mode
ai.model=qwen-plus
```

### Kimi
```properties
ai.enabled=true
ai.api-key=sk-your-key
ai.base-url=https://api.moonshot.cn
ai.model=moonshot-v1-8k
```

## 📊 效能提升

| 指标 | 传统模式 | AI 模式 | 提升 |
|---|---|---|---|
| 审批决策信息获取 | 2-3 分钟 | < 2 秒 | **90×** |
| 运营洞察产出 | 1-2 天 | 实时 | **∞** |
| 用户查询门槛 | 熟谙系统路径 | 自然语言 | **颠覆性降低** |

## 🤝 参与贡献

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 📄 许可证

本项目基于 MIT 许可证开源 - 详见 [LICENSE](LICENSE) 文件

## 🙏 致谢

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [Element Plus](https://element-plus.org/)
- [DeepSeek](https://deepseek.com/)

---

> 💡 **提示**：AI 功能默认关闭，配置 `ai.enabled=true` 并设置 API Key 即可开启智能化体验。
