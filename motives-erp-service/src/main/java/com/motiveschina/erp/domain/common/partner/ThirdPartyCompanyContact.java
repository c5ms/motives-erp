package com.motiveschina.erp.domain.common.partner;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "com_third_party_company_contact")
public class ThirdPartyCompanyContact extends AbstractContact{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "third_party_company_id",nullable = false)
    private ThirdPartyCompany thirdPartyCompany;

}
