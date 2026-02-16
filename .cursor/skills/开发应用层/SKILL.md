---
name: 开发应用层
description: 根据当前项目应用层代码分析，指导如何开发 Service 与 Manager。
---

# 开发应用层

## 基本约定

- **Service**：用例入口，`@Service` + `@RequiredArgsConstructor`，包 `com.motiveschina.erp.application.service`。Controller 只调 Service。依赖本域及关联域 Repository；跨聚合/复用流程注入 Manager。写操作用 `@Transactional(rollbackFor = Exception.class)`，读操作用 `@Transactional(readOnly = true)`。校验用 `AssertionUtils.must(condition, "消息")`。save 模式：`Optional.ofNullable(dto.getId()).map(repository::require).orElseGet(Entity::new)` → 设值 → `repository.save(entity)`。只写当前用例需要的方法；**不因行数多而拆方法**，除非该逻辑被多处复用。
- **Manager**：跨聚合编排、多 Service 复用、外部系统封装，`@Component`，包 `application.service.manager`。入参以**领域对象**为主，不接 DTO。Manager 之间不互相调用。事务一般由调用方 Service 传播；若被异步/定时单独调用则可加 `@Transactional`。
- **结构**：`service/` 下 XxxService；`manager/` 下 XxxManager、ApprovalHandler；`handler/` 审批结果处理；`support/` 工具与外部客户端；`infrastructure/` 文件、字典等。
- **规约**：尽量不写注释；链式调用可换行，其余尽量一行；复杂入参用 Command；分页条件用 Query，在 Service 内直接用 Specifications 构建 spec；业务场景用独立 repo 方法或 JPQL；优先用 Apache Commons 等已有工具。

## 场景与方案

| 场景 | 做法 |
|------|------|
| 分页查询 | `Specifications.query(Entity.class).and(条件, predicate).getSpec()` 从 Query 设值 → `repository.findAll(spec, pageable)` |
| 按 ID 写操作（删除/提交/启用等） | `repository.require(id)` → 领域方法（如 `entity.canDelete()`/`entity.review()`）→ `repository.save` 或 `delete` |
| 跨聚合、多 Repository、多 Service 复用 | 抽 Manager，入参为领域对象，内部调多个 Repository 与领域行为 |
| 合同文件生成、钉钉审批等外部交互 | Manager 内注入 support/infrastructure（如 MaterialPurchaseContractGenerator、FileManager、DingClient） |

## 典型示例

```java
@Transactional(readOnly = true)
public Page<MaterialPurchaseContract> query(MaterialPurchaseContractQuery query, Pageable pageable) {
    var spec = Specifications.query(MaterialPurchaseContract.class)
        .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get(MaterialPurchaseContract.Fields.supplier).get("id"), query.getSupplierId()))
        .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(MaterialPurchaseContract.Fields.customer).get("id"), query.getCustomerId()))
        .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialPurchaseContract.Fields.status), query.getStatus()))
        .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(MaterialPurchaseContract.Fields.no).as(String.class), "%" + query.getNo() + "%"))
        .getSpec();
    return materialPurchaseContractRepository.findAll(spec, pageable);
}

@Transactional(rollbackFor = Exception.class)
public MaterialPurchaseContract save(MaterialPurchaseContractDto dto) {
    var contract = Optional.ofNullable(dto.getId()).map(materialPurchaseContractRepository::require).orElseGet(MaterialPurchaseContract::new);
    contract.setCustomer(Optional.ofNullable(dto.getCustomerId()).map(customerRepository::require).orElse(null));
    contract.setSigningPlace(dto.getSigningPlace());
    if (contract.isNew()) {
        AssertionUtils.must(dto.getSupplierId() != null, "供应商ID不能为空");
        contract.setSupplier(supplierRepository.require(dto.getSupplierId()));
        contract.setNo(ServiceUtils.nextNo(NoType.MATERIAL_PURCHASE_CONTRACT));
    }
    contract.tidy();
    materialManager.summary(contract);
    materialPurchaseContractRepository.save(contract);
    return contract;
}

@Transactional(rollbackFor = Exception.class)
public void delete(Long id) {
    var contract = materialPurchaseContractRepository.require(id);
    AssertionUtils.must(contract.canDelete(), "只有草稿或撤销状态的合同可以删除");
    materialPurchaseContractRepository.delete(contract);
    var schedules = materialPurchaseRepository.findByContractId(contract.getId());
    schedules.forEach(MaterialPurchase::releaseContract);
    materialPurchaseRepository.saveAll(schedules);
}
```
