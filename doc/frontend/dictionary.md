## 字典范式（BizDictionary vs SysDictionary）

### 核心判定逻辑（按后台）

- **后台有 enum（或已定义为有限状态/类型枚举）** → 前端放 `SysDictionary`
- **后台没有 enum（更像业务主数据/配置字典，需要用户维护后才可用）** → 前端放 `BizDictionary`

---

### SysDictionary（系统枚举字典）

- **定义位置**：
  - 前端枚举：`motives-erp-ui/src/application/model/enums/Xxx.ts`
  - 系统字典：`motives-erp-ui/src/application/dictionary/SysDictionary.ts`
- **定义方式**：`Dictionary.fromObject(XxxEnum)`
- **适用场景**：
  - 状态/类型/进度等**稳定枚举**
  - 跨模块复用
  - 需要 `AppDictRender` / `appGridFormatter.dict(...)` / `AppDictSelect` 渲染与选择

#### 模板

```ts
// motives-erp-ui/src/application/model/enums/MaterialStockType.ts
export default {
  NORMAL_MATERIAL: { name: "NORMAL_MATERIAL", label: "普通物料", type: "success" },
  LEFTOVER_MATERIAL: { name: "LEFTOVER_MATERIAL", label: "余料物料", type: "warning" },
}
```

```ts
// motives-erp-ui/src/application/dictionary/SysDictionary.ts
import MaterialStockType from "@/application/model/enums/MaterialStockType.ts";

export default {
  MaterialStockType: Dictionary.fromObject(MaterialStockType),
  // ...
}
```

---

### BizDictionary（业务主数据/配置字典）

- **定义位置**：`motives-erp-ui/src/application/dictionary/BizDictionary.ts`
- **定义方式**：`Dictionary.fromSchema({ code, label, extension })`
- **适用场景**：
  - 国家、币种、单位、贸易术语等**可配置/可维护**的业务字典
  - 通常需要用户/管理员在系统中维护后才有值（“手动添加之后使用”）

#### 模板

```ts
// motives-erp-ui/src/application/dictionary/BizDictionary.ts
const BizDictionary = {
  Currency: Dictionary.fromSchema({
    code: "Currency",
    label: "币种",
    extension: [],
  }),
}
```

---

### 使用范式（常见组件）

- **下拉选择**：
  - `SysDictionary`：`:dictionary="SysDictionary.Xxx"`
  - `BizDictionary`：`:dictionary="bizDictionary.Xxx"`
- **表格字典列**：
  - `:formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"`
- **取 label**：
  - `SysDictionary.Xxx.findLabel(code)`
  - `bizDictionary.Xxx.findLabel(code)`

---

### 注意事项

- **禁止魔法值**：能用枚举就不要在页面/组件里手写字符串判断。
- **不要把“稳定枚举”放 BizDictionary**：BizDictionary 更偏“需要维护的主数据/配置字典”。

