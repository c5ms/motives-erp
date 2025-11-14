package com.motiveschina.erp.domain.common.log;

import cn.hutool.json.JSONObject;
import com.motiveschina.erp.domain.shared.values.BizData;
import com.motiveschina.erp.framework.core.jpa.JSONObjectConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@FieldNameConstants
@Table(name = "sys_operation_history")
public class OperationHistory {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private BizData bizData;

    @Column(name = "operation")
    private String operation;

    @Column(name = "trace_id")
    private String traceId;

    @Convert(converter = JSONObjectConverter.class)
    @Column(name = "attrs")
    private JSONObject attrs;

    @Column(name = "description")
    private String description;

    @Column(name = "operator_id")
    private Long operatorId;

    @Column(name = "operation_time")
    private LocalDateTime operationTime;

    public OperationHistory() {
    }
}
