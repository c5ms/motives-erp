package com.motiveschina.erp.domain.common.partner;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "com_third_company_contact")
public class ThirdCompanyContact extends AbstractContact{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "third_party_company_id",nullable = false)
    private ThirdCompany thirdCompany;

}
