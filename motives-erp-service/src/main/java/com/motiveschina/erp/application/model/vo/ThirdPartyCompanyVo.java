package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.common.partner.ThirdPartyCompanyStatus;
import lombok.Data;

@Data
public class ThirdPartyCompanyVo {
    private Long id;
    private String fullName;
    private String fullNameEn;
    private String shortName;
    private String country;
    private String region;
    private String legalRepresentative;
    private String unifiedCode;
    private String address;
    private String addressEn;
    private String phone;
    private String fax;
    private String contactPerson;
    private String email;
    private String bankName;
    private String bankAddress;
    private String swiftCode;
    private String bankAccount;
    private String remarks;
    private ThirdPartyCompanyStatus status;
}


