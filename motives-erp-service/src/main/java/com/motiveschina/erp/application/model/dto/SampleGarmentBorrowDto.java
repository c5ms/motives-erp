package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.application.model.vo.WarehouseVo;
import com.motiveschina.erp.domain.inventory.sample.BorrowObjectType;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "样衣借样单")
public class SampleGarmentBorrowDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "借样单号")
    private String no;

    @Schema(description = "状态")
    private SampleGarmentBorrowStatus status;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库信息", accessMode = Schema.AccessMode.READ_ONLY)
    private WarehouseVo warehouse;

    @Schema(description = "借样人")
    private BigDecimal borrowQty;

    @Schema(description = "已归还数量")
    private BigDecimal returnedQty;

    @Schema(description = "已丢失数量")
    private BigDecimal lostQty;

    @Schema(description = "借样人")
    private String borrower;

    @Schema(description = "借样日期")
    private LocalDate borrowDate;

    @Schema(description = "借样对象")
    private BorrowObjectType borrowObject;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "归还日期")
    private LocalDate returnDueDate;

    @Schema(description = "签收时间")
    private LocalDateTime receivedTime;

    @Schema(description = "签收备注")
    private String receivedRemark;

    @Schema(description = "丢失备注")
    private String lostRemark;

    @Schema(description = "原因")
    private String reason;

    @Schema(description = "借样明细列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SampleGarmentBorrowItemDto> items;
}