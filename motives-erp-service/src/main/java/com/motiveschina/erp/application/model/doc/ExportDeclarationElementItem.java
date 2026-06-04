package com.motiveschina.erp.application.model.doc;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@FieldNameConstants
public class ExportDeclarationElementItem {

    private Long id;

    private Long exportDeclarationElementId;

    private Integer itemNo;

    private String hsCode;

    private String goodsNameCn;

    private String goodsNameEn;

    private String specification;

    private String compositionCn;

    private String compositionEn;

    private String technique;

    private String gdsModelDesc;

    private String customsUnit;

    private String purchaseUnit;

    private String baseUnit;

    private String supplierArticle;

    private String internalArticle;

    private String customerArticle;

    private String colorCn;

    private String colorEn;

    private String construction;

    private String density;

    private String weight;

    private String domesticSource;

    private Long materialShipmentId;

    private Long bulkShipmentId;

    private String po;
}
