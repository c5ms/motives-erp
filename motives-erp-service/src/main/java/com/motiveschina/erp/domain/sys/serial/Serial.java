package com.motiveschina.erp.domain.sys.serial;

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
    @Column(name = "id", unique = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_type", length = 20)
    private String orderType;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "current_sequence")
    private Integer currentSequence;

    @Column(name = "last_generated_time")
    private java.time.LocalDateTime lastGeneratedTime;

    public void incrementSequence() {
        this.currentSequence++;
        this.lastGeneratedTime = java.time.LocalDateTime.now();
    }

}
