package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.model.vo.ClauseVo;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.actions.ProductionContractAction;
import com.motiveschina.erp.domain.production.schedule.ProductionContractStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "加工合同")
public class ProductionContractDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY,value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionContractAction action;

    @Schema(description = "合同编号")
    private OrderNo no;

    @Schema(description = "工厂ID")
    private Long productionFactoryId;

    @Schema(description = "生产工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo productionFactory;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "合同文件ID")
    private Long contractFileId;

    @Schema(description = "合同文件信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SysFileDto contractFile;

    @Schema(description = "状态")
    private ProductionContractStatus status;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "附加费用金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal extraAmount;

    @Schema(description = "加工费金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal productAmount;

    @Schema(description = "公司抬头ID")
    private Long companyId;

    @Schema(description = "公司抬头信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;

    @Schema(description = "合同条款ID")
    private Long clauseId;

    @Schema(description = "合同条款信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ClauseVo clause;

    @Schema(description = "合同条款内容")
    private String clauseContent;

    @Schema(description = "签约地点")
    private String signingPlace;

    @Schema(description = "签订日期")
    private LocalDate signingDate;

    @Schema(description = "税率")
    private BigDecimal taxRate;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "收款工厂ID")
    private Long paymentFactoryId;

    @Schema(description = "收款工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo paymentFactory;

    @Schema(description = "付款币种")
    private String paymentCurrency;

    @Schema(description = "付款期限")
    private String paymentTerm;

    @Schema(description = "总加工数量")
    private Integer totalQuantity;



}
