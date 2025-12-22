package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.file.SysFile;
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

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "material_purchase_contract")
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseContract extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购合同状态无效");

    /**
     * 物料采购单
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id", nullable = false, unique = true)
    private MaterialPurchaseOrder materialPurchaseOrder;

    /**
     *  合同编号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     *  合同状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialPurchaseContractStatus status = MaterialPurchaseContractStatus.PENDING;

    /**
     *  合同文件
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_file_id")
    private SysFile contractFile;

    /**
     * 公司名头
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_profile_id")
    private CompanyProfile companyProfile;

    /**
     * 采购合同条款
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clause_id")
    private Clause clause;

    /**
     * 合同条款内容
     */
    @Column(name = "clause_content", length = 500)
    private String clauseContent;

    /**
     * 签约地点
     */
    @Column(name = "signing_place", length = 50)
    private String signingPlace;

    /**
     * 自定义合同号
     */
    @Column(name = "custom_contract_no", length = 50)
    private String customContractNo;

    /**
     * 付款方式
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    /**
     * 采购费用
     */
    @Embedded
    private MaterialPurchaseFee materialPurchaseOrderFee = MaterialPurchaseFee.empty();

    /**
     * 其他费用集合
     */
    @OneToMany(mappedBy = "materialPurchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPurchaseOtherFee> otherFees = new ArrayList<>();

    /**
     * 物料采购合同汇总
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "materialPurchaseContract")
    private List<MaterialPurchaseContractSummary> contractSummaryList = new ArrayList<>();

    public boolean isDraft() {
        return status == MaterialPurchaseContractStatus.DRAFT;
    }

    public void submit() {
        AssertionUtils.must(this.status == MaterialPurchaseContractStatus.DRAFT, INVALID_STATUS);
        AssertionUtils.must(this.materialPurchaseOrder != null && this.materialPurchaseOrder.getStatus() == MaterialPurchaseOrderStatus.EFFECTIVE, INVALID_STATUS.message("只有生效的物料采购单才能提交合同"));
        this.status = MaterialPurchaseContractStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == MaterialPurchaseContractStatus.EFFECTIVE, INVALID_STATUS);
        this.status = MaterialPurchaseContractStatus.DRAFT;
    }

    public boolean isPending() {
        return this.status == MaterialPurchaseContractStatus.PENDING;
    }

    public boolean canGenerate() {
        if (this.materialPurchaseOrder == null) {
            return false;
        }
        if (this.materialPurchaseOrder.getCustomer() == null || this.materialPurchaseOrder.getSupplier() == null) {
            return false;
        }
        if (this.companyProfile == null) {
            return false;
        }
        if (this.clauseContent == null || this.clauseContent.isBlank()) {
            return false;
        }
        return true;
    }
}

