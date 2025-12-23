package com.motiveschina.erp.domain.purchasev2;

import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.plan.materialv2.MaterialSchedule;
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
@Table(name = "purchase_contract")
@Getter
@Setter
@FieldNameConstants
public class PurchaseContract extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购合同状态无效");


    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

//    @OneToMany(mappedBy = "purchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    @Transient
    private List<MaterialSchedule> materialSchedules = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    /**
     * 税率
     */
    @Column(name = "tax_rate", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate = BigDecimal.ZERO;

    /**
     * 币种
     */
    @Column(name = "currency", nullable = false, length = 50)
    private String currency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_file_id")
    private SysFile contractFile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_profile_id")
    private CompanyProfile companyProfile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clause_id")
    private Clause clause;

    @Lob
    @Column(name = "clause_content", columnDefinition = "text")
    private String clauseContent;

    @Column(name = "signing_place", length = 50)
    private String signingPlace;

    @Column(name = "custom_contract_no", length = 50)
    private String customContractNo;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Embedded
    private PurchaseFee purchaseFee = PurchaseFee.empty();

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseContractItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "purchaseContract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOtherFee> otherFees = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PurchaseContractStatus status = PurchaseContractStatus.DRAFT;

    public void submit() {
        AssertionUtils.must(this.status == PurchaseContractStatus.DRAFT || this.status == PurchaseContractStatus.REVOKED, INVALID_STATUS);
        AssertionUtils.must(isCompleted(), INVALID_STATUS.message("合同信息不完整"));
        this.status = PurchaseContractStatus.EFFECTIVE;
    }

    public boolean isCompleted() {
        return this.companyProfile != null && (this.clause != null || (this.clauseContent != null && !this.clauseContent.isBlank()));
    }

    public void revoke() {
        AssertionUtils.must(this.status == PurchaseContractStatus.EFFECTIVE, INVALID_STATUS);
        this.status = PurchaseContractStatus.REVOKED;
    }

    public boolean canDelete() {
        return this.status == PurchaseContractStatus.DRAFT || this.status == PurchaseContractStatus.REVOKED;
    }

    public boolean canGenerate() {
        return isCompleted();
    }
}

