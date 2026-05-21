package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.application.model.vo.WarehouseVo;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowStatus;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowTarget;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "样衣借出单据")
public class SampleGarmentBorrowDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "单据编号")
    private String no;

    @Schema(description = "借样对象类型")
    private SampleGarmentBorrowTarget borrowTarget;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库信息", accessMode = Schema.AccessMode.READ_ONLY)
    private WarehouseVo warehouse;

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

    @Schema(description = "借样人")
    private String borrower;

    @Schema(description = "借样日期")
    private LocalDate borrowDate;

    @Schema(description = "借样原因")
    private String reason;

    @Schema(description = "归还期限")
    private LocalDate returnDueDate;

    @Schema(description = "单据状态")
    private SampleGarmentBorrowStatus status;

    @Schema(description = "借出数量（计算属性）", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer borrowQty;

    @Schema(description = "已归还数量（计算属性）", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer returnedQty;

    @Schema(description = "已丢失数量（计算属性）", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer lostQty;

    @Schema(description = "未归还数量（计算属性）", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer unreturnedQty;

    @Schema(description = "借样明细列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SampleGarmentBorrowLineDto> lines;
}
