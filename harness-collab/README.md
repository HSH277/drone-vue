# Harness-Collab 文档体系

本目录包含项目的完整文档体系，按照产品规格、设计文档、执行计划、API 文档、方法论和适配器的顺序组织。

## 目录结构

```
harness-collab/
├── README.md                    # 本文件
├── AGENTS.md                    # AI Agent 协作指南
├── func.md                      # 功能清单
├── 01-product-specs/            # 产品规格文档
│   └── templates/               # 产品规格模板
├── 02-design-docs/              # 设计文档
│   └── templates/               # 设计文档模板
├── 03-exec-plans/               # 执行计划
│   └── templates/               # 执行计划模板
├── 04-api-docs/                 # API 文档
│   └── templates/               # API 文档模板
├── 05-methodology/              # 方法论
│   ├── architecture-constraints.md  # 架构约束
│   ├── dev-workflow.md              # 开发流程
│   └── ai-delivery-playbook.md      # AI 交付手册
└── 06-adapters/                 # 适配器指南
    ├── bootstrap-guide.md       # 项目初始化指南
    └── retrofit-guide.md        # 项目改造指南
```

## 使用方式

1. **新项目启动**：参考 `06-adapters/bootstrap-guide.md`
2. **老项目改造**：参考 `06-adapters/retrofit-guide.md`
3. **日常开发**：遵循 `05-methodology/dev-workflow.md`
4. **AI 协作**：遵循 `AGENTS.md` 和 `05-methodology/ai-delivery-playbook.md`
