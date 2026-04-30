package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedgerType;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostFeeType;
import com.motiveschina.erp.domain.shared.model.DeliveryGoodType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "出货成本账")
public class ShipmentCostLedgerDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出货单ID")
    private Long shipmentId;

    @Schema(description = "归属主体-公司ID")
    private Long ownerCompanyId;

    @Schema(description = "归属主体-加工厂ID")
    private Long ownerFactoryId;

    @Schema(description = "归属主体类型")
    private String ownerType;

    @Schema(description = "归属主体名称")
    private String ownerName;

    @Schema(description = "是否国外主体")
    private Boolean isOverseas;

    @Schema(description = "交易对手-公司ID")
    private Long counterpartyCompanyId;

    @Schema(description = "交易对手-供应商ID")
    private Long counterpartySupplierId;

    @Schema(description = "交易对手-加工厂ID")
    private Long counterpartyFactoryId;

    @Schema(description = "交易对手类型")
    private String counterpartyType;

    @Schema(description = "交易对手名称")
    private String counterpartyName;

    @Schema(description = "成本类型")
    private ShipmentCostLedgerType costType;

    @Schema(description = "费用细类")
    private ShipmentCostFeeType feeTypeCate;

    @Schema(description = "商品类型（BULK=成衣/MATERIAL=物料）")
    private DeliveryGoodType goodType;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "金额(原币)")
    private BigDecimal amount;

    @Schema(description = "金额(USD)")
    private BigDecimal amountUsd;

    @Schema(description = "去税金额(人民币)")
    private BigDecimal amountRmbWithoutTax;

    @Schema(description = "含税金额(人民币)")
    private BigDecimal amountRmbWithTax;

    @Schema(description = "成本发生日")
    private String costDate;

    @Schema(description = "关联数量")
    private Integer quantity;
}
