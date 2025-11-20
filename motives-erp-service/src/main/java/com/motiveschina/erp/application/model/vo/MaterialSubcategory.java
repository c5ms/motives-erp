package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.application.model.dto.MaterialDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialSubcategory {

    private String subcategory;
    private List<MaterialDto> children = new ArrayList<>();
}

