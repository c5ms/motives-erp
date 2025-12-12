package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.Quotation;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "material_purchase_contract")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseContract extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "物料采购合同状态无效");


    /**
     * 合同状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialPurchaseContractStatus status = MaterialPurchaseContractStatus.DRAFT;


    /**
     * 签约地点
     */
    @Column(name = "signing_place", length = 50)
    private String signingPlace;


    /**
     * 合同条款
     */
    @Column(name = "terms", length = 500)
    private String terms;

    /**
     * 附加条款
     */
    @Column(name = "additional_terms", length = 500)
    private String additionalTerms;

    /**
     * 溢短装要求
     */
    @Column(name = "over_short_requirements", length = 500)
    private String overShortRequirements;

    /**
     * 合同内容
     */
    @Column(name = "content", length = 500)
    private String content;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id")
    private MaterialPurchaseOrder materialPurchaseOrder;

    public void submit() {
        AssertionUtils.must(this.status == MaterialPurchaseContractStatus.DRAFT, INVALID_STATUS);
        this.status = MaterialPurchaseContractStatus.SUBMITTED;
    }

}
