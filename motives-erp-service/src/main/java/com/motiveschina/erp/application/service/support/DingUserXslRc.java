package com.motiveschina.erp.application.service.support;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class DingUserXslRc {


    @Excel(name = "姓名")
    private String name;

    @Excel(name = "英文名")
    private String englishName;

    @Excel(name = "邮箱")
    private String email;

    @Excel(name = "1级部门")
    private String level1Dept;

    @Excel(name = "2级部门")
    private String level2Dept;

    @Excel(name = "3级部门")
    private String level3Dept;

    @Excel(name = "主部门ID")
    private Long mainDeptId;

    @Excel(name = "部门主管")
    private String deptManager;

    @Excel(name = "直属主管")
    private String directSupervisor;

    @Excel(name = "直属主管id")
    private String directSupervisorId;

    @Excel(name = "职位")
    private String position;

    @Excel(name = "手机号")
    private String mobile;

    @Excel(name = "分机号")
    private String extension;

    @Excel(name = "办公地点")
    private String officeLocation;

    @Excel(name = "备注")
    private String remark;

    @Excel(name = "入职时间", format = "yyyy-MM-dd")
    private LocalDate entryDate;

    @Excel(name = "小号")
    private String alias;

    @Excel(name = "员工UserID")
    private String userId;
}
