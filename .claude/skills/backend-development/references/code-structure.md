# 代码结构

后端工程 `motives-erp-service`，根包 `com.motiveschina.erp`。

## 目录结构

| 目录 | 职责 | 说明 |
|------|------|------|
| `domain/*` | 领域层 | 按限界上下文分子包（bulk、material、develop 等） |
| `application.controller` | 接口层 | REST 入口，按资源分文件 |
| `application.service` | 应用层 | 用例入口，按聚合或资源分文件 |
| `application.service.manager` | 跨聚合逻辑（**可选**） | 如 DevelopManager、InventoryManager |
| `application.converter` | 转换器 | 实体↔DTO/VO 转换 |
| `application.model` | 模型类 | dto、query、vo、command |
| `framework` | 通用能力 | DomainRepository、Specifications、AssertionUtils |

## 领域层（domain）

按限界上下文分子包：

```
domain/
├── bulk/
│   ├── order/
│   ├── shipment/
│   ├── bom/
│   └── budget/
├── material/
├── develop/
└── sys/
```

详细设计参考 `domain-model.md`。

## 应用层（application）

```
application/
├── controller/          # REST 入口
├── service/             # 用例入口
│   └── manager/         # 跨聚合逻辑（可选）
├── converter/           # 实体↔DTO/VO
└── model/               # DTO/Query/VO/Command
```

详细设计参考 `application-service.md`。

## 单业务一条线

```
Controller → Service → Repository/Manager
                ↓
            Converter
```

- Controller 只依赖 Service
- Service 编排 Repository/Manager
- Converter 负责实体↔DTO 转换
- Manager 处理跨聚合逻辑（可选）

## 详细设计参考

| 层级 | 参考文件 |
|------|----------|
| 领域层 | `domain-model.md` |
| 应用层 | `application-service.md` |
| 依赖关系 | `dependencies.md` |