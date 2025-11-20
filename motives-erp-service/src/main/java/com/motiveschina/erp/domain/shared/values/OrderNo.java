package com.motiveschina.erp.domain.shared.values;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.motiveschina.erp.domain.shared.enums.OrderType;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Getter
public class OrderNo {
    public static final String DATE_FORMAT = "yyyyMMdd";
    private static final String SPLITTER = "-";

    private final OrderType type;
    private final LocalDate date;
    private final long no;

    private OrderNo(OrderType type, LocalDate date, long no) {
        this.type = type;
        this.date = date;
        this.no = no;
    }

    public static OrderNo of(OrderType type, LocalDate date, long no) {
        return new OrderNo(type, date, no);
    }

    @JsonCreator
    public static OrderNo parse(String orderNo) {
        var partials = StringUtils.split(orderNo, SPLITTER);
        if (partials.length < 3) {
            throw new IllegalArgumentException("Invalid order no");
        }
        var type = OrderType.ofCode(partials[0]).orElseThrow(() -> new IllegalArgumentException("Invalid order no"));
        var date = LocalDate.parse(partials[1], DateTimeFormatter.ofPattern(DATE_FORMAT));
        var seq = Integer.parseInt(partials[2]);
        return new OrderNo(type, date, seq);
    }

    @JsonValue
    @Override
    public String toString() {
        String orderTypeCode = type.getCode();
        String dateStr = date.format(DateTimeFormatter.ofPattern(DATE_FORMAT));
        String sequenceStr = String.format("%05d", no);
        return String.join(SPLITTER, orderTypeCode, dateStr, sequenceStr);
    }
}
