package com.motiveschina.erp.domain.financial.invoice;

import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 物料发票对开登记单明细
 * <p>
 * 记录参与对开的物料成本明细，关联 BulkMaterialCost
 * </p>
 */
@Entity
@Table(name = "material_invoice_counterpart_register_item")
@Getter
@Setter
@FieldNameConstants
public class MaterialInvoiceCounterpartRegisterItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "register_id", nullable = false)
    private MaterialInvoiceCounterpartRegister register;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_cost_id")
    private BulkMaterialCost materialCost;

    @Column(name = "counterpart_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal counterpartAmount = BigDecimal.ZERO;

    @Column(name = "remark", length = 500)
    private String remark;
}
