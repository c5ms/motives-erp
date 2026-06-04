package com.motiveschina.erp.domain.shipment.imp;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlHead;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

/**
 * 保税物料
 * <p>
 * 业务定位：领域层核心实体，记录物料保税到电子手册的数据
 */
@Entity
@Table(name = "material_bounded")
@Getter
@Setter
@FieldNameConstants
public class MaterialBonded extends AbstractDomainRoot {

    // ==================== 关联实体 ====================

    // 上游关联 物料进口
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_import_id", nullable = false)
    private MaterialImport materialImport;

    // 上游关联 电子手册
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eml_head_id", nullable = false)
    private SasNptsEmlHead emlHead;

    // ==================== 业务属性 ====================

    // 用户输入 手册项号
    @Column(name = "eml_img_no", nullable = false)
    private Integer emlImgNo;

    // 用户输入 保税数量
    @Column(name = "bonded_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal bondedQty;

    // 计算 保税金额
    @Column(name = "bonded_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal bondedAmount;

    // ==================== 数据整理 ====================

    // 公式：保税金额 = 合同单价 × 保税数量
    @PrePersist
    @PreUpdate
    public void tidy() {
        if (bondedQty != null && materialImport != null && materialImport.getContractUnitPrice() != null) {
            bondedAmount = materialImport.getContractUnitPrice().multiply(bondedQty);
        }
    }
}