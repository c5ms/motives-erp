package com.motiveschina.erp.develop.model;

import lombok.Data;

@Data
public class ImportInfo {
    private String typeName;
    private String modulePath;

    public ImportInfo(String typeName, String modulePath) {
        this.typeName = typeName;
        this.modulePath = modulePath;
    }

    public String toImportStatement() {
        return "import type { " + typeName + " } from '" + modulePath + "';";
    }
}
