package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.production.schedule.ProductionContractStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "加工合同简单信息")
public class ProductionContractVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "合同编号")
    private OrderNo no;

    @Schema(description = "生产工厂ID")
    private Long productionFactoryId;

    @Schema(description = "生产工厂名称")
    private String productionFactoryName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "收款工厂ID")
    private Long paymentFactoryId;

    @Schema(description = "收款工厂名称")
    private String paymentFactoryName;

    @Schema(description = "公司ID")
    private Long companyId;

    @Schema(description = "状态")
    private ProductionContractStatus status;

    @Schema(description = "合同条款内容")
    private String clauseContent;

    @Schema(description = "签约地点")
    private String signingPlace;

    @Schema(description = "签约日期")
    private LocalDate signingDate;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "税率")
    private BigDecimal taxRate;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "合同账期")
    private String paymentTerm;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal productAmount;

    @Schema(description = "附加费用金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal extraAmount;

    @Schema(description = "本合同下已付款预付款单剩余可抵扣合计（来源于付款申请）")
    private BigDecimal advanceRemainingPoolAmount;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private java.time.LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private java.time.LocalDateTime updateAt;
}
