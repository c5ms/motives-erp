package com.motiveschina.erp.domain.sample.borrow;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;

/**
 * 样衣借样操作记录（结果域：只追加）
 */
@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "sample_garment_borrow_record")
public class SampleGarmentBorrowRecord extends AbstractDomainRoot {

    // ==================== 身份域 ====================

    /**
     * 借样单ID
     */
    @Column(name = "borrow_id")
    private Long borrowId;

    /**
     * 借样明细ID
     */
    @Column(name = "borrow_line_id")
    private Long borrowLineId;

    // ==================== 结果域 ====================

    /**
     * 操作类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type")
    private SampleGarmentBorrowRecordType operationType;

    /**
     * 操作数量
     */
    @Column(name = "qty")
    private Integer qty;

    /**
     * 备注
     */
    @Column(name = "remark")
    private String remark;

    /**
     * 操作时间
     */
    @Column(name = "operation_time")
    private LocalDateTime operationTime;

    // ==================== 执行域 ====================

    /**
     * 操作人ID
     */
    @Column(name = "operator_id")
    private Long operatorId;

    /**
     * 操作人姓名
     */
    @Column(name = "operator_name")
    private String operatorName;
}
