package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "物料发票对开登记单保存命令")
public class MaterialInvoiceCounterpartRegisterCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @Schema(description = "往来账户ID")
    private Long companyId;

    @Schema(description = "收款工厂ID")
    private Long paymentFactoryId;

    @Schema(description = "物料发票金额")
    private BigDecimal materialInvoiceAmount;

    @Schema(description = "加工费发票金额")
    private BigDecimal processingInvoiceAmount;

    @Schema(description = "成衣发票金额")
    private BigDecimal garmentInvoiceAmount;

    @Schema(description = "成衣发票ID列表")
    private List<Long> garmentInvoiceIds;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "关联走货数据ID列表")
    private List<Long> bulkShipmentIds;

    @Schema(description = "登记日期")
    private LocalDate registerDate;

    @Schema(description = "明细")
    private List<MaterialInvoiceCounterpartRegisterItemCommand> items;
}