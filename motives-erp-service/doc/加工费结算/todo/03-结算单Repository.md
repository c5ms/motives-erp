# TODO-03: 创建结算单 Repository

## 设计参考
- 设计文档 §2.1 ProductionSettlement

## 参考代码
- `domain/settlement/MaterialPurchaseSettlementRepository.java`

## 任务目标
创建 ProductionSettlementRepository 接口

## 输出文件
- `domain/settlement/ProductionSettlementRepository.java`

## 验收检查
- [ ] 继承 DomainRepository<ProductionSettlement>
- [ ] 包含 findById(), findByCustomerId(), findByStyleId(), findByFactoryId(), findByStatus()
- [ ] 包含 require() 方法