package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.common.material.CategoryType;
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
public class MaterialCategory {

    private CategoryType category;
    private String categoryLabel;
    private List<MaterialSubcategory> children = new ArrayList<>();
}

