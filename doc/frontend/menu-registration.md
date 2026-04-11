# 菜单注册指南

> **应用场景**：新增业务模块后，需要在前端菜单中注册入口

---

## 注册步骤（3步）

### 步骤1：定义菜单常量

**文件**：`application/common/const.ts`

在 `SystemPages` 对象中添加菜单 name 常量：

```typescript
export const SystemPages = {
  // ... 其他常量
  
  // 设备管理
  equipment_category_mgr: 'equipment.category.manager',
  equipment_mgr: 'equipment.manager',
  equipment_borrow_mgr: 'equipment.borrow.manager',
}
```

**命名规范**：
- 格式：`模块名_功能名_mgr`
- 值：`模块.功能.manager`（点分隔）
- 示例：`customer_mgr: 'customer.manager'`

---

### 步骤2：导入组件

**文件**：`application/AppDescriptor.ts`

在文件顶部导入 Vue 组件：

```typescript
import EquipmentCategoryMgr from "@/application/view/manager/EquipmentCategoryMgr.vue";
import EquipmentMgr from "@/application/view/manager/EquipmentMgr.vue";
import EquipmentBorrowMgr from "@/application/view/manager/EquipmentBorrowMgr.vue";
```

**导入规范**：
- 路径：`@/application/view/manager/XxxMgr.vue`
- 组件名：与文件名一致
- 位置：在现有导入列表末尾添加

---

### 步骤3：添加菜单项

**文件**：`application/AppDescriptor.ts`

在 `menus` 数组的对应菜单组中添加菜单项：

```typescript
export default createApplication({
  menus: [
    {
      label: "基础",
      icon: markRaw(Setting),
      children: [
        // ... 其他菜单项
        {label: "设备分类", name: SystemPages.equipment_category_mgr, path: "/EquipmentCategoryMgr", component: EquipmentCategoryMgr},
        {label: "设备台账", name: SystemPages.equipment_mgr, path: "/EquipmentMgr", component: EquipmentMgr},
        {label: "借用记录", name: SystemPages.equipment_borrow_mgr, path: "/EquipmentBorrowMgr", component: EquipmentBorrowMgr},
      ]
    },
    // ... 其他菜单组
  ]
})
```

---

## 菜单项配置说明

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `label` | string | ✅ | 菜单显示名称 |
| `name` | string | ✅ | 菜单唯一标识（引用 SystemPages 常量） |
| `path` | string | ✅ | 路由路径（格式：`/XxxMgr`） |
| `component` | Component | ✅ | Vue 组件引用 |
| `icon` | Component | ❌ | 菜单图标（可选，用于特殊强调） |
| `isDeveloping` | boolean | ❌ | 开发中标记（生产环境不显示） |
| `isForbidden` | boolean | ❌ | 权限禁止标记（权限校验后设置） |

---

## 菜单组结构

菜单按业务模块分组，现有菜单组：

| 菜单组 | label | icon | 包含功能 |
|--------|-------|------|---------|
| 基础 | "基础" | Setting | 组织架构、客户、供应商、设备管理等 |
| 物料 | "物料" | HomeFilled | 物料分类、物料档案、物料开发等 |
| 开发 | "开发" | Tools | 款式、打样单、打样排产等 |
| 大货 | "大货" | Tickets | 大货报价、大货订单、大货预算等 |
| 生产 | "生产" | Operation | 生产管理、用料管理、生产日报等 |
| 采购 | "采购" | ShoppingCart | 备料采购、大货采购、采购跟踪等 |
| 船务 | "船务" | Ship | 出运委托、出运订舱、申报要素等 |
| 库存 | "库存" | House | 物料库存、成衣库存、调拨跟踪等 |
| 财务 | "财务" | CreditCard | 采购费结算、加工费结算、发票管理等 |
| 经营 | "经营" | DataLine | 经营报表等 |
| 审批 | "审批" | Stamp | 采购审批等 |
| 实验功能 | "实验功能" | CollectionTag | 经营分析、各种一览等 |

---

## 完整示例：注册设备管理模块

### 1. const.ts

```typescript
export const SystemPages = {
  // ... 现有常量（约140行）
  
  // 设备管理（在第141-143行添加）
  equipment_category_mgr: 'equipment.category.manager',
  equipment_mgr: 'equipment.manager',
  equipment_borrow_mgr: 'equipment.borrow.manager',
}
```

### 2. AppDescriptor.ts 导入

```typescript
// 在文件顶部导入（约第77行）
import MaterialTestRequestMgr from "@/application/view/manager/MaterialTestRequestMgr.vue";
// 新增导入
import EquipmentCategoryMgr from "@/application/view/manager/EquipmentCategoryMgr.vue";
import EquipmentMgr from "@/application/view/manager/EquipmentMgr.vue";
import EquipmentBorrowMgr from "@/application/view/manager/EquipmentBorrowMgr.vue";
```

### 3. AppDescriptor.ts 菜单配置

```typescript
export default createApplication({
  menus: [
    {
      label: "基础",
      icon: markRaw(Setting),
      children: [
        {label: "组织架构", name: SystemPages.system_dept_mgr, path: "/DeptMgr", component: DeptMgr},
        // ... 其他菜单项
        {label: "运维开发", name: "frontend_model_generate_mgr", path: "/FrontendModelGenerateMgr", component: FrontendModelGenerateMgr},
        // 新增菜单项（在第105-107行）
        {label: "设备分类", name: SystemPages.equipment_category_mgr, path: "/EquipmentCategoryMgr", component: EquipmentCategoryMgr},
        {label: "设备台账", name: SystemPages.equipment_mgr, path: "/EquipmentMgr", component: EquipmentMgr},
        {label: "借用记录", name: SystemPages.equipment_borrow_mgr, path: "/EquipmentBorrowMgr", component: EquipmentBorrowMgr},
      ]
    },
    // ... 其他菜单组
  ]
})
```

---

## 开发中菜单

如果功能尚未完成，可添加 `isDeveloping` 标记：

```typescript
{
  label: "付款执行", 
  name: SystemPages.payment_execution_mgr, 
  path: "/PaymentExecution", 
  isDeveloping: true  // 生产环境不显示此菜单
}
```

---

## 路由自动生成

菜单配置后，路由会自动生成：

- 路由路径：菜单项的 `path`
- 路由名称：菜单项的 `name`
- 路由组件：菜单项的 `component`
- 页面标题：菜单项的 `label`

**查看路由配置**：`framework/util/Application.ts` 的 `generateRoutesFromMenus()` 方法

---

## 常见问题

### Q1：菜单不显示？

**检查清单**：
- ✅ 组件是否正确导入
- ✅ `name` 是否引用 SystemPages 常量
- ✅ `path` 格式是否正确（以 `/` 开头）
- ✅ 菜单项是否在正确的菜单组 children 数组中

### Q2：生产环境菜单消失？

**原因**：
- 菜单项设置了 `isDeveloping: true`
- 菜单组没有有效的子菜单项（全部为开发中）

**解决**：移除 `isDeveloping` 标记或完成功能开发

### Q3：路由跳转404？

**检查**：
- ✅ `path` 是否与组件名一致
- ✅ 组件路径是否正确
- ✅ 组件是否存在

---

## 参考文件

- `application/common/const.ts`（菜单常量定义）
- `application/AppDescriptor.ts`（菜单配置入口）
- `framework/util/Application.ts`（菜单解析框架）
- `framework/util/Menu.ts`（菜单类型定义）

---

## 典型案例

- 设备管理菜单注册（基础菜单组）
- 物料分类菜单注册（物料菜单组）
- 大货订单菜单注册（大货菜单组）