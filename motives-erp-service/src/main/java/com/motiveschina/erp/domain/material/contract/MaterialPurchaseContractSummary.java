package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.ContractAmount;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 按物料维度聚合的汇总，Manager 计算后 set 入 Contract。
 */
@Entity
@Table(name = "material_purchase_contract_summary")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseContractSummary extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_contract_id")
    private MaterialPurchaseContract contract;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Column(name = "quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Embedded
    private ContractAmount amount = ContractAmount.empty();

    public static MaterialPurchaseContractSummary from(MaterialPurchaseContract contract, MaterialPurchase purchase) {
        var summary = new MaterialPurchaseContractSummary();
        summary.setContract(contract);
        summary.setMaterial(purchase.getMaterial());
        summary.setQuantity(purchase.getScheduleQty());
        var totalAmountWithTax = purchase.getUnitPrice() != null && purchase.getScheduleQty() != null
            ? purchase.getUnitPrice().multiply(purchase.getScheduleQty())
            : BigDecimal.ZERO;
        summary.setAmount(ContractAmount.create(totalAmountWithTax, contract.getTaxRate()));
        return summary;
    }

    public String key() {
        return material != null ? String.valueOf(material.getId()) : "";
    }

    public MaterialPurchaseContractSummary merge(MaterialPurchaseContractSummary other) {
        if (other == null) {
            return this;
        }
        this.quantity = this.quantity.add(other.quantity != null ? other.quantity : BigDecimal.ZERO);
        var totalAmountWithTax = this.amount.getTotalAmountWithTax()
            .add(other.amount != null && other.amount.getTotalAmountWithTax() != null
                ? other.amount.getTotalAmountWithTax()
                : BigDecimal.ZERO)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        var taxRate = this.contract != null ? this.contract.getTaxRate() : BigDecimal.ZERO;
        this.amount = ContractAmount.create(totalAmountWithTax, taxRate);
        return this;
    }

}
