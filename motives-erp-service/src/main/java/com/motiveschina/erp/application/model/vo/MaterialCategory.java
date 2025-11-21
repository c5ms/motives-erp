package com.motiveschina.erp.application.model.vo;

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

    private com.motiveschina.erp.domain.common.material.MaterialCategory category;
    private String categoryLabel;
    private List<MaterialSubcategory> children = new ArrayList<>();
}

