package com.motiveschina.erp.develop.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Data
public class TsInterface {
    private String name;
    private List<TsField> fields = new ArrayList<>();
    private Set<ImportInfo> imports = new TreeSet<>((a, b) -> a.getTypeName().compareTo(b.getTypeName()));
    private List<TsInterface> nestedInterfaces = new ArrayList<>();

    public TsInterface(String name) {
        this.name = name;
    }

    public void addField(TsField field) {
        this.fields.add(field);
    }

    public void addImport(ImportInfo importInfo) {
        this.imports.add(importInfo);
    }

    public void addNestedInterface(TsInterface nested) {
        this.nestedInterfaces.add(nested);
    }

    public String toTypeScript() {
        StringBuilder sb = new StringBuilder();
        
        for (ImportInfo imp : imports) {
            sb.append(imp.toImportStatement()).append("\n");
        }
        if (!imports.isEmpty()) {
            sb.append("\n");
        }
        
        sb.append("export interface ").append(name).append(" {\n");
        for (TsField field : fields) {
            sb.append(field.toTypeScript()).append("\n");
        }
        sb.append("}\n");
        
        for (TsInterface nested : nestedInterfaces) {
            sb.append("\n").append(nested.toTypeScriptWithoutImports());
        }
        
        return sb.toString();
    }

    private String toTypeScriptWithoutImports() {
        StringBuilder sb = new StringBuilder();
        sb.append("export interface ").append(name).append(" {\n");
        for (TsField field : fields) {
            sb.append(field.toTypeScript()).append("\n");
        }
        sb.append("}\n");
        return sb.toString();
    }
}
