package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.domain.sys.company.CompanyStatus;
import lombok.Data;

@Data
public class CompanyVo {
    private Long id;
    private String name;
    private String shortName;
    private String nameEn;
    private String unifiedCode;
    private String address;
    private String addressEn;
    private String signingLocation;
    private String phone;
    private String fax;
    private String contactPerson;
    private String email;
    private String bankName;
    private String bankAddress;
    private String swiftCode;
    private String bankAccount;
    private Region region;
    private CompanyStatus status;
}

