package com.motiveschina.erp.domain.common.partner;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "com_logistics_company_contact")
public class LogisticsCompanyContact extends AbstractContact{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_company_id",nullable = false)
    private LogisticsCompany logisticsCompany;

}
