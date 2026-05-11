package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.time.LocalDateTime;

@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "sample_garment_borrow_record")
public class SampleGarmentBorrowRecord extends AbstractDomainRoot {

    @Column(name = "borrow_id")
    private Long borrowId;

    @Column(name = "borrow_item_id")
    private Long borrowItemId;

    @Column(name = "operation_type")
    @Enumerated(EnumType.STRING)
    private SampleGarmentBorrowRecordType operationType;

    @Column(name = "qty")
    private Integer qty;

    @Column(name = "remark")
    private String remark;

    @Column(name = "operation_time")
    private LocalDateTime operationTime;

    @Column(name = "operator_id")
    private Long operatorId;

    @Column(name = "operator_name")
    private String operatorName;
}