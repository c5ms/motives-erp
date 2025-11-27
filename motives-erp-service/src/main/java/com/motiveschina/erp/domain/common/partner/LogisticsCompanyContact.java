package com.motiveschina.erp.domain.common.partner;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "logistics_company_contact")
public class LogisticsCompanyContact extends AbstractContact{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_company_id",nullable = false)
    private LogisticsCompany logisticsCompany;

}
