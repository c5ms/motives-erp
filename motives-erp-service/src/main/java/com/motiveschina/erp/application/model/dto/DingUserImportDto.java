package com.motiveschina.erp.application.model.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class DingUserImportDto {


    @Excel(name = "姓名")
    private String name;

    @Excel(name = "英文名")
    private String englishName;

    @Excel(name = "邮箱")
    private String email;

    @Excel(name = "主部门ID")
    private Long mainDeptId;

    @Excel(name = "职位")
    private String position;

    @Excel(name = "手机号")
    private String mobile;

    @Excel(name = "入职时间", format = "yyyy-MM-dd")
    private LocalDate entryDate;

    @Excel(name = "小号")
    private String alias;

    @Excel(name = "员工UserID")
    private String userId;
}
