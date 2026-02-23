package com.motiveschina.erp.domain.material.contract;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.ContractAmount;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 可编辑的合同明细项，与 MaterialPurchase 一一对应，支持费用。
 */
@Entity
@Table(name = "material_purchase_contract_item")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseContractItem extends AbstractDomainRoot {

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id")
    private MaterialPurchaseContract contract;

    @Column(name = "purchase_id")
    private Long purchaseId;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiver;

    @OneToMany(mappedBy = "contractItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseContractFee> fees = new ArrayList<>();

    @Column(name = "extra_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal extraAmount = BigDecimal.ZERO;

    @Column(name = "purchase_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseAmount = BigDecimal.ZERO;

    @Embedded
    private ContractAmount amount = ContractAmount.empty();

    public void tidy() {
        this.extraAmount = this.fees
            .stream()
            .map(MaterialPurchaseContractFee::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var totalAmountWithTax = this.purchaseAmount.add(this.extraAmount);
        this.amount = ContractAmount.create(totalAmountWithTax, this.getContract().getTaxRate());
    }

}

