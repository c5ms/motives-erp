package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkTechnicDto;
import com.motiveschina.erp.application.model.vo.BulkTechnicVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnic;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnicRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkTechnicConverter {

    private final BulkTechnicRepository bulkTechnicRepository;
    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    public BulkTechnicDto toDto(BulkTechnic bulkTechnic) {
        if (bulkTechnic == null) return null;
        var customerId = bulkTechnic.getCustomer() != null ? bulkTechnic.getCustomer().getId() : null;
        return modelMapper.map(bulkTechnic, BulkTechnicDto.class)
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setFileIds(bulkTechnic.getFiles());
    }

    public Optional<BulkTechnicVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return bulkTechnicRepository.findById(id).map(this::toVo);
    }

    public BulkTechnicVo toVo(BulkTechnic bulkTechnic) {
        if (bulkTechnic == null) return null;
        return modelMapper.map(bulkTechnic, BulkTechnicVo.class);
    }
}
