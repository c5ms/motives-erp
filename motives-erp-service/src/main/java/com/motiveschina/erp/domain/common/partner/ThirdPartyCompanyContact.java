package com.motiveschina.erp.domain.common.partner;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "third_party_company_contact")
public class ThirdPartyCompanyContact extends AbstractContact{

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "third_party_company_id")
    private ThirdPartyCompany thirdPartyCompany;

}
