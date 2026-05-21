# 修复出运委托报关字段缺失问题

## 问题分析

用户提交出运委托时提示"需要报关时申报地海关必填"，但前端表单中没有该输入框。

### 缺失字段对比

| 字段 | 中文名称 | 后端必填条件 | 前端状态 | 字典来源 |
|------|---------|-------------|---------|---------|
| customMaster | 申报地海关 | 需要报关时必填 | **缺失** | BizDictionary.Customs |
| ieCustom | 进出境海关 | 需要报关时必填 | **缺失** | BizDictionary.Customs |
| tradeCountry | 启运国/运抵国 | 需要报关时必填 | **缺失** | BizDictionary.Country |
| distinatePort | 经停港/指运港 | 非必填 | **缺失** | BizDictionary.Port |
| entyPortCode | 入境/出境口岸 | 非必填 | **缺失** | BizDictionary.Port |

### 后端校验逻辑

```java
// ShipmentOrderService.java:730-743
private void validateRequiredFieldsBeforeSubmit(ShipmentOrder shipmentOrder) {
    if (shipmentOrder.getCustomsProgress() != CustomsProgress.NA) {
        AssertionUtils.must(shipmentOrder.getCustomsType() != null, "需要报关时报关方向必填");
        AssertionUtils.must(StringUtils.isNotBlank(shipmentOrder.getCustomMaster()), "需要报关时申报地海关必填");
        AssertionUtils.must(StringUtils.isNotBlank(shipmentOrder.getIeCustom()), "需要报关时进出境海关必填");
        AssertionUtils.must(StringUtils.isNotBlank(shipmentOrder.getTradeCountry()), "需要报关时启运国/运抵国必填");
    }
}
```

### 前端现状

`ShipmentOrderEdit.vue` 的"报关补充信息"fieldset（119-126行）只有 `customsType` 一个字段。

---

## 修复方案

### 修改文件

- `motives-erp-ui/src/application/view/domain/delivery/ShipmentOrderEdit.vue`

### 实现步骤

#### 1. 在报关补充信息fieldset中添加缺失字段

在 `customsType` 字段后添加以下字段：

```vue
<fieldset class="border border-gray-200 rounded-md px-4 py-3 mt-2">
  <legend class="text-sm font-medium text-gray-600 px-2">报关补充信息</legend>
  <el-form :disabled="formDisabled || !needCustoms" :model="detail.data" class="grid grid-cols-4 pr-24" label-width="8em">
    <!-- 报关模式（已有） -->
    <el-form-item :rules="[{ required: needCustoms, message: '请选择报关模式' }]" label="报关模式" prop="customsType">
      <app-dict-select v-model="detail.data!.customsType" :dictionary="SysDictionary.CustomsType" clearable />
    </el-form-item>
    
    <!-- 新增：申报地海关（必填） -->
    <el-form-item :rules="[{ required: needCustoms, message: '请选择申报地海关' }]" label="申报地海关" prop="customMaster">
      <app-dict-select v-model="detail.data!.customMaster" :dictionary="BizDictionary.Customs" clearable />
    </el-form-item>
    
    <!-- 新增：进出境海关（必填） -->
    <el-form-item :rules="[{ required: needCustoms, message: '请选择进出境海关' }]" label="进出境海关" prop="ieCustom">
      <app-dict-select v-model="detail.data!.ieCustom" :dictionary="BizDictionary.Customs" clearable />
    </el-form-item>
    
    <!-- 新增：启运国/运抵国（必填） -->
    <el-form-item :rules="[{ required: needCustoms, message: '请选择启运国/运抵国' }]" label="启运国/运抵国" prop="tradeCountry">
      <app-dict-select v-model="detail.data!.tradeCountry" :dictionary="BizDictionary.Country" clearable />
    </el-form-item>
    
    <!-- 新增：经停港/指运港（非必填） -->
    <el-form-item label="经停港/指运港" prop="distinatePort">
      <app-dict-select v-model="detail.data!.distinatePort" :dictionary="BizDictionary.Port" clearable />
    </el-form-item>
    
    <!-- 新增：入境/出境口岸（非必填） -->
    <el-form-item label="入境/出境口岸" prop="entyPortCode">
      <app-dict-select v-model="detail.data!.entyPortCode" :dictionary="BizDictionary.Port" clearable />
    </el-form-item>
  </el-form>
</fieldset>
```

#### 2. 确保 BizDictionary 已导入

检查文件顶部是否已导入 BizDictionary（已存在，第146行）。

---

## 验证步骤

1. 运行前端类型检查：`npm run typecheck`
2. 启动前端开发服务器，测试表单：
   - 创建出运委托，设置报关状态为非NA
   - 检查报关补充信息fieldset是否显示所有6个字段
   - 测试提交功能，验证必填校验是否生效

---

## 注意事项

- 字段的 `required` 规则使用 `needCustoms` 计算属性，当 `customsProgress !== NA` 时为必填
- 字典选择器使用 `app-dict-select` 组件，与现有字段保持一致
- DTO 已定义所有字段，无需修改