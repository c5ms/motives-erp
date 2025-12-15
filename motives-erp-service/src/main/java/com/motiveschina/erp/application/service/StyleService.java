package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.StyleDto;
import com.motiveschina.erp.application.model.query.StyleQuery;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.style.Style;
import com.motiveschina.erp.domain.common.style.StyleFilter;
import com.motiveschina.erp.domain.common.style.StyleRepository;
import com.motiveschina.erp.domain.common.style.StyleStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StyleService {

    private final StyleRepository styleRepository;

    @Transactional(rollbackFor = Exception.class)
    public Style enable(Long id) {
        var style = styleRepository.require(id);
        style.enable();
        styleRepository.save(style);
        return style;
    }

    @Transactional(rollbackFor = Exception.class)
    public Style disable(Long id) {
        var style = styleRepository.require(id);
        style.disable();
        styleRepository.save(style);
        return style;
    }

    @Transactional(readOnly = true)
    public Page<Style> query(StyleQuery query, Pageable pageable) {
        var filter = StyleFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .styleName(query.getStyleName())
            .status(query.getStatus())
            .build();
        return styleRepository.query(filter, pageable);
    }

}
