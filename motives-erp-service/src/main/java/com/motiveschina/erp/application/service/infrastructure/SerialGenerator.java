package com.motiveschina.erp.application.service.infrastructure;

import com.motiveschina.erp.domain.sys.serial.Serial;
import com.motiveschina.erp.domain.sys.serial.SerialRepository;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class SerialGenerator {

    private final SerialRepository serialRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public OrderNo nextNo(String typeCode) {
        var serial = nextSerial(typeCode);
        return OrderNo.of(typeCode, serial.getDate(), serial.getCurrentSequence());
    }

    private Serial nextSerial(String typeCode) {
        var today = LocalDate.now();
        var serial = serialRepository.findByOrderTypeAndDateWithLock(typeCode, today)
            .orElseGet(() -> createSerial(typeCode, today));
        serial.incrementSequence();
        return serialRepository.save(serial);
    }

    private Serial createSerial(String typeCode, LocalDate date) {
        var serial = new Serial();
        serial.setOrderType(typeCode);
        serial.setDate(date);
        serial.setCurrentSequence(0);
        serial.setLastGeneratedTime(java.time.LocalDateTime.now());
        return serialRepository.save(serial);
    }

}
