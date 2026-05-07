package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "工厂简单信息")
public class FactoryVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "工厂名称")
    private String name;

    @Schema(description = "工厂英文名称")
    private String nameEn;

    @Schema(description = "工厂编码")
    private String code;

    @Schema(description = "工厂简称")
    private String shortName;

    @Schema(description = "所在国家")
    private String country;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "英文地址")
    private String addressEn;

    @Schema(description = "电话")
    private String phone;

    @Schema(description = "法人代表")
    private String legalRepresentative;

    @Schema(description = "法人代表电话")
    private String legalRepresentativePhone;

    @Schema(description = "税号")
    private String taxNumber;

    @Schema(description = "生产联系人")
    private String productionContact;

    @Schema(description = "生产联系人电话")
    private String productionContactPhone;

    @Schema(description = "生产联系人邮箱")
    private String productionContactEmail;

    @Schema(description = "仓库联系人")
    private String warehouseContact;

    @Schema(description = "仓库联系人电话")
    private String warehouseContactPhone;

    @Schema(description = "仓库联系人邮箱")
    private String warehouseContactEmail;

    @Schema(description = "生产规模")
    private String monthlyCapacity;

    @Schema(description = "员工人数")
    private Integer employeeNumber;

    @Schema(description = "进出口权")
    private Boolean hasImportExportRight;

    @Schema(description = "厂房类型")
    private String factoryType;

    @Schema(description = "工厂面积")
    private BigDecimal factoryArea;

    @Schema(description = "主要客户")
    private String majorCustomers;

    @Schema(description = "主要产品类型")
    private String mainProductTypes;

    @Schema(description = "验厂资格有效期")
    private String auditQualificationExpiry;

    @Schema(description = "加工贸易手册")
    private Boolean canProcessTradeManual;

    @Schema(description = "样品工厂")
    private Boolean isSampleFactory;

    @Schema(description = "全额成衣发票")
    private Boolean canAcceptFullGarmentInvoice;

    @Schema(description = "全额成衣发票说明")
    private String fullGarmentInvoiceRemark;

    @Schema(description = "地域")
    private Region region;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "付款账期")
    private String paymentTerm;

    @Schema(description = "结算币种")
    private String settlementCurrency;

    @Schema(description = "收款银行")
    private String bank;

    @Schema(description = "收款行地址")
    private String bankAddress;

    @Schema(description = "账号")
    private String bankAccount;

    @Schema(description = "Swift Code")
    private String swiftCode;

    @Schema(description = "评估结果")
    private String evaluationResult;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private PartnerStatus status;
}
