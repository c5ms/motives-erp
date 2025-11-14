package com.motiveschina.erp.application.model.vo;

import lombok.Data;

@Data
public class CompanyProfileVo {
    private Long id;
    private String nameCn;
    private String nameEn;
    private String unifiedCode;
    private String addressCn;
    private String addressEn;
    private String signingLocation;
    private String phone;
    private String fax;
    private String contactPerson;
    private String website;
    private String email;
    private String bankName;
    private String bankAddress;
    private String swiftCode;
    private String bankAccount;
    private Boolean useContractSeal;
    private Boolean useExportContractSeal;
    private Boolean useCustomsSeal;
    private String contractSealImage;
    private String exportContractSealImage;
    private String customsSealImage;
    private Boolean isDefault;
}

