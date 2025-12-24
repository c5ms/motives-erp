package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.purchasev2.PurchasePurpose;
import com.motiveschina.erp.domain.purchasev2.PurchaseType;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import jakarta.persistence.criteria.Subquery;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class MaterialPurchaseOrderFilter implements DomainFilter<MaterialPurchaseOrder> {

    private Long supplierId;
    private Long customerId;
    private String styleNo;
    private String customContractNo;
    private MaterialPurchaseOrderStatus status;
    private MaterialPurchaseContractStatus contractStatus;
    private PurchaseType purchaseType;
    private PurchasePurpose purpose;

    @Override
    public Specification<MaterialPurchaseOrder> toSpec() {
        return Specifications.query(MaterialPurchaseOrder.class)
            .and(Objects.nonNull(supplierId), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseOrder.Fields.supplier).get("id"), supplierId))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseOrder.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> {
                // 使用 EXISTS 子查询：查找是否存在采购项目，其关联的销售订单款号匹配
                Subquery<Long> subquery = query.subquery(Long.class);
                var itemsSubRoot = subquery.from(MaterialPurchaseItem.class);
                var salesOrderSubRoot = subquery.from(SalesOrder.class);

                subquery.select(itemsSubRoot.get("id"))
                    .where(
                        builder.equal(itemsSubRoot.get("materialPurchaseOrder").get("id"), root.get("id")),
                        builder.equal(itemsSubRoot.get("salesOrderId"), salesOrderSubRoot.get("id")),
                        builder.like(salesOrderSubRoot.get("styleNo"), "%" + styleNo + "%")
                    );

                return builder.exists(subquery);
            })
            .and(StringUtils.isNotBlank(customContractNo), (root, query, builder) -> {
                var contractJoin = root.join(MaterialPurchaseOrder.Fields.materialPurchaseContract);
                return builder.like(contractJoin.get(MaterialPurchaseContract.Fields.customContractNo), "%" + customContractNo + "%");
            })
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseOrder.Fields.status), status))
            .and(Objects.nonNull(contractStatus), (root, query, builder) -> {
                var contractJoin = root.join(MaterialPurchaseOrder.Fields.materialPurchaseContract);
                return builder.equal(contractJoin.get(MaterialPurchaseContract.Fields.status), contractStatus);
            })
            .and(Objects.nonNull(purchaseType), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseOrder.Fields.purchaseType), purchaseType))
            .and(Objects.nonNull(purpose), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseOrder.Fields.purpose), purpose))
            .getSpec();
    }
}

