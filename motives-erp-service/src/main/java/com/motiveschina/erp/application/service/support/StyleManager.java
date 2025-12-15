package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.style.Style;
import com.motiveschina.erp.domain.common.style.StyleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StyleManager {

    private final StyleRepository styleRepository;

    public Style registerStyle(Customer customer, String styleNo) {
        return registerStyle(customer, styleNo, null, null);
    }

    public Style registerStyle(Customer customer, String styleNo, String styleName, String styleDescription) {
        var style = styleRepository.findByCustomerAndStyleNo(customer, styleNo)
            .orElseGet(Style::new);

        style.setCustomer(customer);
        style.setStyleNo(styleNo);
        style.setStyleName(styleName);
        style.setStyleDescription(styleDescription);
        styleRepository.save(style);
        return style;
    }


}
