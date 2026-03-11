# 搜索接口开发

## 接口规范

搜索接口用于前端 autocomplete 选择器，支持对核心业务属性的模糊搜索。

## 标准模式

### Controller 层

```java
@Operation(summary = "搜索")
@GetMapping("xxx.search")
public PageResult<XxxDto> search(
    @Parameter(description = "搜索关键词") @RequestParam String keyword,
    @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable
) {
    var result = xxxService.search(keyword, pageable);
    return PageResult.of(result.getContent(), result.getTotalElements());
}
```

### Service 层

```java
@Transactional(readOnly = true)
public Page<XxxDto> search(String keyword, Pageable pageable) {
    var spec = Specifications.query(Xxx.class)
        .and((root, query, cb) -> cb.or(
            // 编号模糊搜索
            cb.like(root.get(Xxx.Fields.no), "%" + keyword + "%"),
            // 名称模糊搜索
            cb.like(root.get(Xxx.Fields.name), "%" + keyword + "%"),
            // 简称模糊搜索
            cb.like(root.get(Xxx.Fields.shortName), "%" + keyword + "%"),
            // 编码模糊搜索
            cb.like(root.get(Xxx.Fields.code), "%" + keyword + "%")
        ))
        .getSpec();
    return repository.findAll(spec, pageable).map(converter::toDto);
}
```

### API 封装

```typescript
// xxxApi.ts
const xxxApi = {
  // 搜索接口：用于 autocomplete
  search(keyword: string) {
    return client.get<PageResult<XxxDto>>("xxx.search", { keyword: keyword || "" })
  },
  
  getById(id: number) {
    return client.get<XxxDto>(`xxx.getById?id=${id}`)
  },
  
  query(params: XxxQuery, page: PageQuery) {
    return client.get<PageResult<XxxDto>>("xxx.query", { ...params, ...page })
  }
}
```

## 搜索字段选择

### 必选字段（通常情况）

| 字段 | 说明 | 示例 |
|------|------|------|
| `no` | 单据编号 | `SO20250101001` |
| `name` | 全称 | `某某有限公司` |
| `shortName` | 简称 | `某某公司` |
| `code` | 编码 | `CUS001` |

### 可选字段（根据业务）

| 业务对象 | 推荐搜索字段 |
|---------|-------------|
| 客户/供应商 | name, shortName, code |
| 订单/合同 | no, name |
| 物料/产品 | no, name, spec, materialNo |
| 款式 | styleNo, styleName |
| 工厂 | shortName, name |

## 完整示例：Customer

### Controller

```java
package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.service.CustomerService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "客户管理", description = "客户的管理接口")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @Operation(summary = "搜索")
    @GetMapping("customer.search")
    public PageResult<CustomerDto> search(
        @Parameter(description = "搜索关键词") @RequestParam String keyword,
        @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable
    ) {
        var result = customerService.search(keyword, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }
}
```

### Service

```java
package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.CustomerConverter;
import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerConverter customerConverter;
    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public Page<CustomerDto> search(String keyword, Pageable pageable) {
        var spec = Specifications.query(Customer.class)
            .and((root, query, cb) -> cb.or(
                cb.like(root.get(Customer.Fields.name), "%" + keyword + "%"),
                cb.like(root.get(Customer.Fields.shortName), "%" + keyword + "%"),
                cb.like(root.get(Customer.Fields.code), "%" + keyword + "%")
            ))
            .getSpec();
        return customerRepository.findAll(spec, pageable).map(customerConverter::toDto);
    }
}
```

## 完整示例：BulkOrder（多字段）

### Service

```java
@Transactional(readOnly = true)
public Page<BulkOrderDto> search(String keyword, Pageable pageable) {
    var spec = Specifications.query(BulkOrder.class)
        .and((root, query, cb) -> cb.or(
            // 订单编号
            cb.like(root.get(BulkOrder.Fields.no), "%" + keyword + "%"),
            // 客户订单号
            cb.like(root.get(BulkOrder.Fields.po), "%" + keyword + "%"),
            // 客户简称
            cb.like(root.get(BulkOrder.Fields.customer).get("shortName"), "%" + keyword + "%"),
            // 款式号
            cb.like(root.get(BulkOrder.Fields.style).get("styleNo"), "%" + keyword + "%")
        ))
        .getSpec();
    return repository.findAll(spec, pageable).map(converter::toDto);
}
```

## 完整示例：Material（多属性）

### Service

```java
@Transactional(readOnly = true)
public Page<MaterialDto> search(String keyword, Pageable pageable) {
    var spec = Specifications.query(Material.class)
        .and((root, query, cb) -> cb.or(
            // 物料编号
            cb.like(root.get(Material.Fields.no), "%" + keyword + "%"),
            // 物料名称
            cb.like(root.get(Material.Fields.name), "%" + keyword + "%"),
            // 规格型号
            cb.like(root.get(Material.Fields.spec), "%" + keyword + "%"),
            // 材质
            cb.like(root.get(Material.Fields.material), "%" + keyword + "%"),
            // 颜色
            cb.like(root.get(Material.Fields.color), "%" + keyword + "%")
        ))
        .getSpec();
    return repository.findAll(spec, pageable).map(converter::toDto);
}
```

## 关联对象搜索

当需要搜索关联对象的属性时，使用 JOIN：

```java
@Transactional(readOnly = true)
public Page<BulkOrderDto> search(String keyword, Pageable pageable) {
    var spec = Specifications.query(BulkOrder.class)
        .and((root, query, cb) -> {
            // JOIN 客户表
            var customerJoin = root.join(BulkOrder.Fields.customer, JoinType.LEFT);
            // JOIN 款式表
            var styleJoin = root.join(BulkOrder.Fields.style, JoinType.LEFT);
            
            return cb.or(
                cb.like(root.get(BulkOrder.Fields.no), "%" + keyword + "%"),
                cb.like(customerJoin.get("shortName"), "%" + keyword + "%"),
                cb.like(styleJoin.get("styleNo"), "%" + keyword + "%")
            );
        })
        .getSpec();
    return repository.findAll(spec, pageable).map(converter::toDto);
}
```

## 前端 SelectV2 组件配合

```vue
<template>
  <el-autocomplete v-model="display"
                   :fetch-suggestions="search"
                   :debounce="300"
                   highlight-first-item
                   clearable
                   placeholder="请选择客户">
    <template #default="{ item }">
      <div class="flex items-center">
        <span class="grow">{{ item.shortName }}</span>
        <span class="text-gray-400 text-sm ml-1">({{ item.code }})</span>
      </div>
    </template>
  </el-autocomplete>
</template>

<script setup>
const search = async (queryString, cb) => {
  if (!queryString?.trim()) {
    cb([])
    return
  }
  const res = await customerApi.search(queryString.trim())
  cb(res?.items ?? [])
}
</script>
```

## 性能优化建议

### 1. 限制返回数量

```java
@PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC)
```

搜索接口默认返回 20 条，满足 autocomplete 需求即可。

### 2. 添加索引

对常用于搜索的字段添加数据库索引：

```java
@Column(length = 64, unique = true)
@Index(name = "idx_customer_code", columnList = "code")
private String code;
```

### 3. 避免全表扫描

- 使用 `LIKE '%keyword%'` 时注意性能
- 对大表考虑使用全文索引
- 可添加额外条件缩小范围（如状态过滤）

### 4. 前端防抖

```typescript
const search = useDebounceFn(async (queryString, cb) => {
  // 搜索逻辑
}, 300)
```

## 测试清单

- [ ] 关键词为空时返回空列表
- [ ] 关键词匹配编号（no）
- [ ] 关键词匹配名称（name）
- [ ] 关键词匹配简称（shortName）
- [ ] 关键词匹配编码（code）
- [ ] 分页正确（默认 20 条）
- [ ] 排序正确（默认按 ID 降序）
- [ ] 返回 DTO 包含必要字段（id, no, name, shortName, code 等）

## 快速生成脚本

使用以下模式快速生成搜索接口：

```java
// 1. Controller 添加 search 方法
@Operation(summary = "搜索")
@GetMapping("xxx.search")
public PageResult<XxxDto> search(
    @Parameter(description = "搜索关键词") @RequestParam String keyword,
    @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable
) {
    var result = xxxService.search(keyword, pageable);
    return PageResult.of(result.getContent(), result.getTotalElements());
}

// 2. Service 添加 search 方法
@Transactional(readOnly = true)
public Page<XxxDto> search(String keyword, Pageable pageable) {
    var spec = Specifications.query(Xxx.class)
        .and((root, query, cb) -> cb.or(
            cb.like(root.get(Xxx.Fields.no), "%" + keyword + "%"),
            cb.like(root.get(Xxx.Fields.name), "%" + keyword + "%"),
            cb.like(root.get(Xxx.Fields.shortName), "%" + keyword + "%"),
            cb.like(root.get(Xxx.Fields.code), "%" + keyword + "%")
        ))
        .getSpec();
    return repository.findAll(spec, pageable).map(converter::toDto);
}

// 3. API 添加 search 方法
const xxxApi = {
  search(keyword: string) {
    return client.get<PageResult<XxxDto>>("xxx.search", { keyword: keyword || "" })
  }
}
```
