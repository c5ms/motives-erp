package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyProfileVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.production.ProductionContractStatus;
import com.motiveschina.erp.domain.production.ProductionMode;
import com.motiveschina.erp.domain.production.ProductionOrderStatus;
import com.motiveschina.erp.domain.production.ProductionOrderType;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "加工单")
public class ProductionOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "编号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @Schema(description = "加工厂ID")
    @NotNull
    private Long factoryId;

    @Schema(description = "加工厂信息")
    private FactoryVo factory;

    @Schema(description = "客户ID")
    @NotNull
    private Long customerId;

    @Schema(description = "客户信息")
    private CustomerVo customer;

    @Schema(description = "公司抬头ID")
    private Long companyProfileId;

    @Schema(description = "公司抬头")
    private CompanyProfileVo companyProfile;

    @Schema(description = "款号")
    @NotBlank
    @Size(max = 50, message = "款号长度不能超过50个字符")
    private String styleNo;

    @Schema(description = "加工模式")
    private ProductionMode productionMode;

    @Schema(description = "加工单类型")
    private ProductionOrderType type;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "签约地点")
    private String signingPlace;

    @Schema(description = "合同条款ID")
    private Long clauseId;

    @Schema(description = "合同条款内容")
    private String clauseContent;

    @Schema(description = "加工合同文件", accessMode = Schema.AccessMode.READ_ONLY)
    private SysFileVo contractFile;

    @Schema(description = "合同编号", accessMode = Schema.AccessMode.READ_ONLY)
    private No contractNo;

    @Schema(description = "合同状态", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionContractStatus contractStatus;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "加工单价")
    private BigDecimal unitPrice;

    @Schema(description = "总价", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "总加工数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalQuantity;

    @Schema(description = "状态")
    private ProductionOrderStatus status;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "加工项列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<ProductionOrderItemDto> items;
}
