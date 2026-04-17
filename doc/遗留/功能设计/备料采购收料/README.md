# 备料采购收料设计文档

## 文档目录

- **[设计方案.md](./设计方案.md)** - 完整的方案设计，包含背景、业务流程、技术方案、关键决策
- **[改动清单.md](./改动清单.md)** - 详细的代码改动列表，包含所有修改的文件和具体改动内容

## 快速导航

### 核心改动

| 模块 | 文件 | 改动类型 |
|------|------|---------|
| **后端-领域层** | MaterialPurchaseContractEntry.java | 新增方法 `isPrepareMaterial()` |
| **后端-应用层** | MaterialPurchaseReceiptService.java | 新增方法 `addItemForPrepareMaterial()` |
| **后端-应用层** | StockManager.java | 修改库存创建逻辑支持备料库存 |
| **前端-API层** | materialPurchaseReceiptApi.ts | 新增 `addItemForPrepareMaterial()` |
| **前端-组件** | MaterialPrepareReceiptDialog.vue | **新增组件** |

### 关键业务流程

```
备料采购单提交 → MaterialPurchaseSchedule → 签订合同 → 收料（填写工厂+数量） → 备料库存
```

### 核心设计决策

1. **方案选择**：直接收料到库存（方案D）
2. **合同签订**：按 purpose 分开签订（一个合同只有一种用途）
3. **进度跟踪**：通过 StockTransaction 记录

---

**实施状态**：✅ 已完成  
**编译状态**：✅ 后端编译通过，前端类型检查通过  
**测试状态**：待测试