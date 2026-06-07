package com.motiveschina.erp.application.model.doc;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@Getter
@Setter
@FieldNameConstants
public class ExportDeclarationElement {

    private Long bulkShipmentOrderId;

    private String no;

    private String customsNo;

    private String domesticSender;

    private String domesticSenderCode;

    private String overseasReceiver;

    private String exportDate;

    private String contractNo;

    private List<ExportDeclarationElementItem> items;
}