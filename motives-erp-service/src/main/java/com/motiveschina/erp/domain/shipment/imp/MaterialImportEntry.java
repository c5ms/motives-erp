package com.motiveschina.erp.domain.shipment.imp;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlHead;
import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlImg;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 进口申报条目
 * <p>
 * 业务定位：领域层核心实体，汇总相同手册料件的保税物料，用于海关申报
 */
@Entity
@Table(name = "material_import_entry",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_material_import_order_eml_img",
        columnNames = {"material_import_order_id", "eml_img_id"}))
@Getter
@Setter
@FieldNameConstants
public class MaterialImportEntry extends AbstractDomainRoot {

    // ==================== 关联实体（身份域） ====================

    // 所属进口单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_import_order_id", nullable = false)
    private MaterialImportOrder materialImportOrder;

    // 电子手册料件（多对一关联）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eml_img_id", nullable = false)
    private SasNptsEmlImg emlImg;

    // ==================== 汇总属性（执行域） ====================

    // 汇总保税数量
    @Column(name = "bonded_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal bondedQty;

    // 申报币种（继承 MaterialImport.purchaseCurrency）
    @Column(name = "currency", length = 10)
    private String currency;

    // 申报单价（系统反算：申报总价 / 保税数量）
    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    // 申报总价（用户可输入）
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;
}