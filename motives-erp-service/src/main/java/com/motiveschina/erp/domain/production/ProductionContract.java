package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "production_contract")
@Getter
@Setter
@FieldNameConstants
public class ProductionContract extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "加工合同状态无效");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_file_id")
    private SysFile contractFile;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProductionContractStatus status = ProductionContractStatus.PENDING;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionContractItem> items = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_profile_id")
    private CompanyProfile companyProfile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clause_id")
    private Clause clause;

    @Lob
    @Column(name = "clause_content")
    private String clauseContent;

    @Column(name = "signing_place", length = 50)
    private String signingPlace;

    public void submit() {
        AssertionUtils.must(this.status == ProductionContractStatus.DRAFT, INVALID_STATUS);
        this.status = ProductionContractStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == ProductionContractStatus.EFFECTIVE, INVALID_STATUS);
        this.status = ProductionContractStatus.DRAFT;
    }

    public boolean isPending() {
        return this.status == ProductionContractStatus.PENDING;
    }

    public boolean canGenerate() {
        if (this.factory == null) {
            return false;
        }
        if (this.items == null || this.items.isEmpty()) {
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

    public void init() {
        this.no = ServiceUtils.nextNo(NoType.PRODUCTION_CONTRACT);
        this.status = ProductionContractStatus.PENDING;
    }

    public void tidy() {
        if (this.items == null || this.items.isEmpty()) {
            this.totalAmount = BigDecimal.ZERO;
            return;
        }
        var totalAmount = this.items.stream()
            .map(ProductionContractItem::getTotalAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalAmount = totalAmount.setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }
}
