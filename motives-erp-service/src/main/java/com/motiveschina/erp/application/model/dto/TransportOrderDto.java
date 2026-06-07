package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.core.model.TransportMode;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.shipment.brokerage.TransportOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "运输委托单")
public class TransportOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "委托单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "出货账户ID")
    private Long companyId;

    @Schema(description = "出货账户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo companyVo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customerVo;

    @Schema(description = "运输方式")
    private TransportMode transportMode;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private TransportOrderStatus status;

    @Schema(description = "起运地地址")
    private String pickupAddress;

    @Schema(description = "装货联系人")
    private String pickupContact;

    @Schema(description = "装货联系电话")
    private String pickupContactPhone;

    @Schema(description = "通知人")
    private String notifier;

    @Schema(description = "目的地地址")
    private String deliveryAddress;

    @Schema(description = "到货联系人")
    private String deliveryContact;

    @Schema(description = "到货联系电话")
    private String deliveryContactPhone;

    @Schema(description = "要求完成日期")
    private LocalDate requiredCompletionDate;

    @Schema(description = "货物描述")
    private String goodsDescription;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "毛重")
    private BigDecimal grossWeight;

    @Schema(description = "体积")
    private BigDecimal volume;

    @Schema(description = "货值金额")
    private BigDecimal goodsValue;

    @Schema(description = "货值币种")
    private String goodsValueCurrency;

    @Schema(description = "出运理由")
    private String transportReason;

    @Schema(description = "费用承担方")
    private String feeBearer;

    @Schema(description = "审核人ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long approvedById;

    @Schema(description = "审核人姓名", accessMode = Schema.AccessMode.READ_ONLY)
    private String approvedByName;

    @Schema(description = "创建日期")
    private LocalDate createdDate;

    @Valid
    @Schema(description = "费用明细")
    private List<TransportFeeDto> fees;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private Object action;
}
