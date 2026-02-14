package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "material_purchase_contract_item")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseContractItem extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购合同项状态无效");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id")
    private MaterialPurchaseContract contract;

    @Column(name = "purchase_id")
    private Long purchaseId;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "preparation_id")
    private Long preparationId;

    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @OneToMany(mappedBy = "materialPurchaseContractItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractItemFee> fees = new ArrayList<>();

    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    @Embedded
    private MaterialPurchaseContractAmount amount = MaterialPurchaseContractAmount.empty();

    public void tidy() {
        this.extraAmount = this.fees
            .stream()
            .map(MaterialPurchaseContractItemFee::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var totalAmountWithTax = this.purchaseAmount.add(this.extraAmount);
        this.amount = MaterialPurchaseContractAmount.create(totalAmountWithTax, this.getContract().getTaxRate());
    }

}

