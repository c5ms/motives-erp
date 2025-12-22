package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "material_purchase_history")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseHistory extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id", nullable = false)
    private SupplierMaterial supplierMaterial;

    @Column(name = "material_requirement_id")
    private Long materialRequirementId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id", nullable = false)
    private MaterialPurchaseOrder materialPurchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_item_id", nullable = false)
    private MaterialPurchaseItem materialPurchaseItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_detail_id", nullable = false)
    private MaterialPurchaseDetail materialPurchaseDetail;

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    @Column(name = "quantity", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity;

    @Column(name = "unit_price", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "purchase_type", nullable = false, length = 20)
    private PurchaseType purchaseType;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false, length = 20)
    private PurchasePurpose purpose;

    @Column(name = "currency", nullable = false, length = 50)
    private String currency;

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "contract_no", length = 50)
    private No contractNo;

    @Column(name = "custom_contract_no", length = 50)
    private String customContractNo;

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    public static MaterialPurchaseHistory from(@NotNull MaterialPurchaseDetail detail) {
        var item = detail.getMaterialPurchaseItem();
        var order = item.getMaterialPurchaseOrder();
        
        var history = new MaterialPurchaseHistory();
        history.setSupplier(order.getSupplier());
        history.setSupplierMaterial(detail.getSupplierMaterial());
        history.setMaterialRequirementId(detail.getMaterialRequirementId());
        history.setMaterialPurchaseOrder(order);
        history.setMaterialPurchaseItem(item);
        history.setMaterialPurchaseDetail(detail);
        history.setSalesOrderId(detail.getSalesOrderId());
        history.setSalesOrderItemId(detail.getSalesOrderItemId());
        history.setQuantity(detail.getQuantity() != null ? detail.getQuantity() : BigDecimal.ZERO);
        history.setUnitPrice(detail.getPrice() != null ? detail.getPrice() : BigDecimal.ZERO);
        history.setPurchaseType(order.getPurchaseType());
        history.setPurpose(order.getPurpose());
        history.setCurrency(order.getCurrency());
        var contract = order.getMaterialPurchaseContract();
        if (contract != null) {
            history.setContractNo(contract.getNo());
            history.setCustomContractNo(contract.getCustomContractNo());
        }
        history.setPurchaseDate(order.getDeliveryDate() != null ? order.getDeliveryDate() : detail.getCreateAt().toLocalDate());
        return history;
    }
}
