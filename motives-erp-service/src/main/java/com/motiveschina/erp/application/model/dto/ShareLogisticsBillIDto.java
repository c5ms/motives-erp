package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 账单明细导入结果
 */
@Data
@Schema(description = "账单明细导入结果")
public class ShareLogisticsBillIDto implements Serializable {

    @Schema(description = "是否成功")
    private boolean success;

    @Schema(description = "结果消息")
    private String message;

    @Schema(description = "成功数量")
    private int successCount;

    @Schema(description = "失败数量")
    private int failCount;

    public ShareLogisticsBillIDto(boolean success, String message, int successCount, int failCount) {
        this.success = success;
        this.message = message;
        this.successCount = successCount;
        this.failCount = failCount;
    }
}

