package com.motiveschina.erp.framework.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Deprecated
public class ExcelSheetContent {

    private String sheetName;
    private List<List<String>> textRows = new ArrayList<>();
    private List<ExcelSheetImageInfo> images = new ArrayList<>();

    public ExcelSheetContent(String sheetName) {
        this.sheetName = sheetName;
    }
}

