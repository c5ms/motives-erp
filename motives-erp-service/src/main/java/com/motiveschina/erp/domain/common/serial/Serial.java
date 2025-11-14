package com.motiveschina.erp.domain.common.serial;

import com.motiveschina.erp.domain.shared.enums.OrderType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;

@Table(name = "sys_serial")
@Entity
@Getter
@Setter
@FieldNameConstants
public class Serial {
    @Id
    @Column(name = "id", unique = true, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 20, columnDefinition = "varchar(50)")
    private OrderType orderType;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "current_sequence", nullable = false)
    private Integer currentSequence;

    @Column(name = "last_generated_time")
    private java.time.LocalDateTime lastGeneratedTime;

    public void incrementSequence() {
        this.currentSequence++;
        this.lastGeneratedTime = java.time.LocalDateTime.now();
    }

}
