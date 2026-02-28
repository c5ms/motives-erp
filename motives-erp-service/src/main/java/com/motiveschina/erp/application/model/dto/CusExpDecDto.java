package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.customs.export.CusExpDecStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "报关受理")
public class CusExpDecDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "报关单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "相关发票号")
    private List<String> invoiceNos;

    @Schema(description = "公司ID")
    private Long companyId;

    @Schema(description = "公司信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo companyVo;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "汇率")
    private BigDecimal exchangeRate;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "总数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalQuantity;

    @Schema(description = "总毛重", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalGrossWeight;

    @Schema(description = "总净重", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalNetWeight;

    @Schema(description = "总箱数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalBoxes;

    @Schema(description = "总货值", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalValue;

    @Schema(description = "费用明细")
    private List<CusExpDecFeeDto> fees;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private CusExpDecStatus status;

    @Schema(description = "箱单文件ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long packingListFileId;

    @Schema(description = "箱单文件", accessMode = Schema.AccessMode.READ_ONLY)
    private SysFileVo packingListFile;

    @Schema(description = "发票文件ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long invoiceFileId;

    @Schema(description = "发票文件", accessMode = Schema.AccessMode.READ_ONLY)
    private SysFileVo invoiceFile;

    @Schema(description = "合同文件ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long contractFileId;

    @Schema(description = "合同文件", accessMode = Schema.AccessMode.READ_ONLY)
    private SysFileVo contractFile;

    @Schema(description = "报关单文件ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long customsFormFileId;

    @Schema(description = "报关单文件", accessMode = Schema.AccessMode.READ_ONLY)
    private SysFileVo customsFormFile;
}
