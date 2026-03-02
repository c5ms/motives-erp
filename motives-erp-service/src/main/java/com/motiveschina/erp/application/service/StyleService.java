package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.StyleConverter;
import com.motiveschina.erp.application.model.dto.StyleDto;
import com.motiveschina.erp.application.model.query.StyleQuery;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.domain.sys.style.StyleStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NonNull;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StyleService {

    private final StyleRepository styleRepository;
    private final CustomerRepository customerRepository;
    private final StyleConverter styleConverter;
    private final ModelMapper modelMapper;

    @Transactional(readOnly = true)
    public Optional<StyleDto> getById(Long id) {
        return styleRepository.findById(id).map(styleConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<StyleDto> query(StyleQuery query, Pageable pageable) {
        var spec = Specifications.query(Style.class)
            .and(Objects.nonNull(query.getCustomerId()), (r, q, b) -> b.equal(r.get(Style.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getStyleNo()), (r, q, b) -> b.like(r.get(Style.Fields.styleNo), "%" + query.getStyleNo() + "%"))
            .and(StringUtils.isNotBlank(query.getStyleName()), (r, q, b) -> b.like(r.get(Style.Fields.styleName), "%" + query.getStyleName() + "%"))
            .and(StringUtils.isNotBlank(query.getStyleSeason()), (r, q, b) -> b.like(r.get(Style.Fields.styleSeason), "%" + query.getStyleSeason() + "%"))
            .and(Objects.nonNull(query.getStyleYear()), (r, q, b) -> b.equal(r.get(Style.Fields.styleYear), query.getStyleYear()))
            .and(Objects.nonNull(query.getStatus()), (r, q, b) -> b.equal(r.get(Style.Fields.status), query.getStatus()))
            .getSpec();
        return styleRepository.findAll(spec, pageable).map(styleConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<StyleDto> search(@NonNull String keyword, Pageable pageable) {
        var kw = "%" + keyword + "%";
        var spec = Specifications.query(Style.class)
            .or((root, q, b) -> b.like(root.get(Style.Fields.styleNo), kw))
            .or((root, q, b) -> b.like(root.get(Style.Fields.styleName), kw))
            .or((root, q, b) -> b.like(root.get(Style.Fields.styleSeason), kw))
            .getSpec();
        return styleRepository.findAll(spec, pageable).map(styleConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public StyleDto save(StyleDto dto) {
        var style = java.util.Optional.ofNullable(dto.getId()).map(styleRepository::require).orElseGet(Style::new);
        modelMapper.map(dto, style);
        style.setCustomer(customerRepository.require(dto.getCustomerId()));
        if (style.isNew()) {
            style.setStatus(StyleStatus.DRAFT);
            styleRepository.findByCustomerIdAndStyleNoAndStyleSeasonAndStyleYear(
                dto.getCustomerId(), dto.getStyleNo(), dto.getStyleSeason(), dto.getStyleYear()
            ).ifPresent(existing -> {
                throw new IllegalArgumentException("该客户、款号、季节、年份的组合已存在，不能重复创建");
            });
        }
        styleRepository.save(style);
        return styleConverter.toDto(style);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var style = styleRepository.require(id);
        AssertionUtils.must(style.getStatus() == StyleStatus.DRAFT, "只有草稿状态可删除");
        styleRepository.delete(style);
    }

    @Transactional(rollbackFor = Exception.class)
    public StyleDto submit(Long id) {
        var style = styleRepository.require(id);
        style.submit();
        styleRepository.save(style);
        return styleConverter.toDto(style);
    }

    @Transactional(rollbackFor = Exception.class)
    public StyleDto enable(Long id) {
        var style = styleRepository.require(id);
        style.enable();
        styleRepository.save(style);
        return styleConverter.toDto(style);
    }

    @Transactional(rollbackFor = Exception.class)
    public StyleDto disable(Long id) {
        var style = styleRepository.require(id);
        style.disable();
        styleRepository.save(style);
        return styleConverter.toDto(style);
    }

}
