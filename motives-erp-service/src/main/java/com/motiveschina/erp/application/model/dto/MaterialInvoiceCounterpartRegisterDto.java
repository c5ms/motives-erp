package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.financial.invoice.MaterialInvoiceCounterpartRegisterStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "物料发票对开登记单")
public class MaterialInvoiceCounterpartRegisterDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "单据编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "往来账户ID")
    private Long companyId;

    @Schema(description = "往来账户", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;

    @Schema(description = "收款工厂ID")
    private Long paymentFactoryId;

    @Schema(description = "收款工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo paymentFactory;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialInvoiceCounterpartRegisterStatus status;

    @Schema(description = "物料发票金额")
    private BigDecimal materialInvoiceAmount;

    @Schema(description = "加工费发票金额")
    private BigDecimal processingInvoiceAmount;

    @Schema(description = "成衣发票金额")
    private BigDecimal garmentInvoiceAmount;

    @Schema(description = "成衣发票ID列表")
    private List<Long> garmentInvoiceIds = new ArrayList<>();

    @Schema(description = "成衣发票列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<InvoiceDto> garmentInvoices = new ArrayList<>();

    @Schema(description = "校验状态", accessMode = Schema.AccessMode.READ_ONLY)
    private String validationStatus;

    @Schema(description = "差额金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal differenceAmount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "关联走货数据ID列表")
    private List<Long> bulkShipmentIds = new ArrayList<>();

    @Schema(description = "关联物料成本ID列表")
    private List<Long> bulkMaterialCostIds = new ArrayList<>();

    @Schema(description = "登记日期")
    private LocalDate registerDate;

    @Schema(description = "登记人")
    private String registrant;

    @Schema(description = "明细")
    private List<MaterialInvoiceCounterpartRegisterItemDto> items = new ArrayList<>();

    @Schema(description = "走货数据展示行", accessMode = Schema.AccessMode.READ_ONLY)
    private List<AvailableShipmentDto> availableShipments = new ArrayList<>();
}
