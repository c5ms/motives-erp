package com.motiveschina.erp.domain.customs.export;

import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// 出口报关申请
@Entity
@Table(name = "cus_exp_request")
@Getter
@Setter
@FieldNameConstants
public class CusExpRequest extends AbstractDomainRoot {

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    // 相关发票
    @Convert(converter = StringListConverter.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_profile_id")
    private CompanyProfile companyProfile;

    @Column(name = "exchange_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exchangeRate;

    // 报关单（草稿）ID
    @Column(name = "cus_exp_dec_id")
    private Long cusExpDecId;

    @OneToMany(mappedBy = "cusExpRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CusExpRequestGood> goods = new ArrayList<>();
}
