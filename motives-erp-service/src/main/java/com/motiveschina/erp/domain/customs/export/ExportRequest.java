package com.motiveschina.erp.domain.customs.export;

import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "export_request")
@Getter
@Setter
@FieldNameConstants
public class ExportRequest extends AbstractDomainRoot {

    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_profile_id")
    private CompanyProfile companyProfile;

    @Column(name = "exchange_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exchangeRate;

    @OneToMany(mappedBy = "exportRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExportRequestGood> goods = new ArrayList<>();
}
