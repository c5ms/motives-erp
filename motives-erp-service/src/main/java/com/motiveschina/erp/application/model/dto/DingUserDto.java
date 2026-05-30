package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SystemGroupVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户 DTO。
 */
@Data
@Schema(description = "用户")
public class DingUserDto implements Serializable {

    private long id;
    private String userId;
    private String unionId;
    private String jobNumber;
    private LocalDate hiredDate;
    private String name;
    private String avatar;
    private String email;
    private String mobile;
    private String departmentName;
    private String level1Dept;
    private String level2Dept;
    private String level3Dept;
    private String deptManager;
    private String directSupervisor;
    private String directSupervisorId;
    private String position;
    private String officeLocation;
    private String remark;
    private Integer companyAge;
    private String alias;
    private Boolean active;
    private LocalDateTime lastLoginTime;

    @Schema(description = "授权角色 ID 列表")
    private List<Long> roleIds;

    @Schema(description = "采购岗位 ID 列表")
    private List<Long> purchasePositionIds;

    @Schema(description = "系统组织架构ID列表")
    private List<Long> systemGroupIds;

    @Schema(description = "系统组织架构信息列表")
    private List<SystemGroupVo> systemGroups;

    @Schema(description = "系统组织架构名称（多个用逗号分隔）")
    private String systemGroupNames;

    @Schema(description = "授权有效起始日期")
    private LocalDate systemGroupValidFrom;

    @Schema(description = "授权有效结束日期")
    private LocalDate systemGroupValidTo;
}