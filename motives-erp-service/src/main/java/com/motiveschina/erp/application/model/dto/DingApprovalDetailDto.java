package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "钉钉审批详情")
public class DingApprovalDetailDto {

    @Schema(description = "流程实例ID")
    private String processInstanceId;

    @Schema(description = "钉钉审批号")
    private String businessId;

    @Schema(description = "审批标题")
    private String title;

    @Schema(description = "审批流程名称")
    private String processName;

    @Schema(description = "审批状态")
    private String status;

    @Schema(description = "发起人用户ID")
    private String originatorUserId;

    @Schema(description = "发起人姓名")
    private String originatorUserName;

    @Schema(description = "发起人部门名称")
    private String originatorDeptName;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "完成时间")
    private Long finishTime;

    @Schema(description = "表单组件值")
    private Map<String, String> formComponentValues;

    @Schema(description = "审批流程记录")
    private List<OperationRecordDto> operationRecords;

    @Schema(description = "任务列表")
    private List<TaskDto> tasks;

    @Schema(description = "抄送人列表")
    private List<CcUserDto> ccUsers;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "抄送人信息")
    public static class CcUserDto {
        @Schema(description = "用户ID")
        private String userId;

        @Schema(description = "用户姓名")
        private String userName;

        @Schema(description = "用户头像")
        private String avatar;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "操作记录")
    public static class OperationRecordDto {
        @Schema(description = "操作类型")
        private String operationType;

        @Schema(description = "操作人用户ID")
        private String userId;

        @Schema(description = "操作人姓名")
        private String userName;

        @Schema(description = "操作人别名")
        private String alias;

        @Schema(description = "操作人头像")
        private String avatar;

        @Schema(description = "操作人部门名称")
        private String deptName;

        @Schema(description = "操作时间")
        private Long date;

        @Schema(description = "操作结果")
        private String result;

        @Schema(description = "操作备注")
        private String remark;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "任务信息")
    public static class TaskDto {
        @Schema(description = "任务ID")
        private String taskId;

        @Schema(description = "任务状态")
        private String taskStatus;

        @Schema(description = "任务结果")
        private String taskResult;

        @Schema(description = "处理人用户ID")
        private String userId;

        @Schema(description = "处理人姓名")
        private String userName;

        @Schema(description = "处理人别名")
        private String alias;

        @Schema(description = "处理人头像")
        private String avatar;

        @Schema(description = "处理人部门名称")
        private String deptName;

        @Schema(description = "创建时间")
        private Long createTime;

        @Schema(description = "完成时间")
        private Long finishTime;
    }
}

