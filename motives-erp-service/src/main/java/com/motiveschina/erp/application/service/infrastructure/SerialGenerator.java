package com.motiveschina.erp.application.service.infrastructure;

import com.motiveschina.erp.domain.common.serial.Serial;
import com.motiveschina.erp.domain.common.serial.SerialRepository;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoType;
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
    public No nextSerialNumberString(NoType noType) {
        var serial = nextSerialNumber(noType);
        return No.of(noType, serial.getDate(), serial.getCurrentSequence());
    }

    private Serial nextSerialNumber(NoType noType) {
        var today = LocalDate.now();

        // 使用悲观锁获取或创建当天的流水号记录
        var serialNumber = serialRepository.findByOrderTypeAndDateWithLock(noType, today).orElseGet(() -> createNewSerialNumber(noType, today));

        // 递增序列号
        serialNumber.incrementSequence();

        // 保存更新
        serialRepository.save(serialNumber);

        return serialNumber;
    }

    private Serial createNewSerialNumber(NoType noType, LocalDate date) {
        var serialNumber = new Serial();
        serialNumber.setNoType(noType);
        serialNumber.setDate(date);
        serialNumber.setCurrentSequence(0); // 从0开始，第一次调用会变成1
        serialNumber.setLastGeneratedTime(java.time.LocalDateTime.now());

        return serialRepository.save(serialNumber);
    }

}
