package com.motiveschina.erp.application.service.support;

import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.request.OapiProcessinstanceCreateRequest;
import com.dingtalk.api.request.OapiProcessinstanceGetRequest;
import com.dingtalk.api.response.OapiProcessinstanceCreateResponse;
import com.dingtalk.api.response.OapiProcessinstanceGetResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 钉钉审批流程客户端
 * 封装钉钉OA审批相关的API调用
 * 参考官方文档: https://open.dingtalk.com/document/development/create-an-approval-instance
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DingApprovalClient {

    private final DingClient dingClient;

    /**
     * 发起审批实例
     * @param request 审批实例创建请求
     * @return 审批实例ID
     */
    public  String startProcessInstance(OapiProcessinstanceCreateRequest request) {
        try {
            var token = dingClient.getAccessToken();
            var client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/processinstance/create?access_token=" + token);
            OapiProcessinstanceCreateResponse response = client.execute(request, token);
            if (!response.isSuccess()) {
                throw new DingClientException("发起钉钉审批实例失败: " + response.getErrmsg(), null);
            }
            return response.getProcessInstanceId();
        } catch (Exception e) {
            log.error("发起钉钉审批实例失败", e);
            throw new DingClientException("发起钉钉审批实例失败", e);
        }
    }

    /**
     * 查询审批实例
     * @param processInstanceId 审批实例ID
     * @return 审批实例详情
     */
    public OapiProcessinstanceGetResponse.ProcessInstanceTopVo getProcessInstance(String processInstanceId) {
        try {
            var token = dingClient.getAccessToken();
            var client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/processinstance/get?access_token=" + token);
            var request = new OapiProcessinstanceGetRequest();
            request.setProcessInstanceId(processInstanceId);
            OapiProcessinstanceGetResponse response = client.execute(request, token);
            if (!response.isSuccess()) {
                throw new DingClientException("查询钉钉审批实例失败: " + response.getErrmsg(), null);
            }
            return response.getProcessInstance();
        } catch (Exception e) {
            log.error("查询钉钉审批实例失败, processInstanceId={}", processInstanceId, e);
            throw new DingClientException("查询钉钉审批实例失败", e);
        }
    }

    /**
     * 评论审批实例
     * 注意: 需要根据实际SDK中的类名调整实现
     * 参考官方文档: https://open.dingtalk.com/document/orgapp/add-comments-to-approval-instances
     * @param processInstanceId 审批实例ID
     * @param commentUserId 评论人用户ID
     * @param comment 评论内容
     */
    public void addComment(String processInstanceId, String commentUserId, String comment) {
        try {
            // TODO: 根据实际SDK调整请求类和方法
            // 如果OapiProcessinstanceCommentAddRequest不存在，可能需要使用其他方式实现
            // 参考: https://open.dingtalk.com/document/orgapp/add-comments-to-approval-instances
            // 示例代码（需要根据实际SDK调整）:
            // var token = dingClient.getAccessToken();
            // var client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/processinstance/comment/add?access_token=" + token);
            // var request = new OapiProcessinstanceCommentAddRequest();
            // request.setProcessInstanceId(processInstanceId);
            // request.setCommentUserId(commentUserId);
            // request.setComment(comment);
            // var response = client.execute(request, token);
            log.warn("评论审批实例功能需要根据实际SDK调整实现, processInstanceId={}, commentUserId={}", processInstanceId, commentUserId);
        } catch (Exception e) {
            log.error("评论钉钉审批实例失败, processInstanceId={}, commentUserId={}", processInstanceId, commentUserId, e);
            throw new DingClientException("评论钉钉审批实例失败", e);
        }
    }

    /**
     * 执行审批任务（同意/拒绝）
     * 注意: 需要根据实际SDK中的类名和方法名调整实现
     * 参考官方文档: https://open.dingtalk.com/document/orgapp/approve-or-reject-approval-instances
     * @param processInstanceId 审批实例ID
     * @param taskId 任务ID
     * @param actionerUserId 操作人用户ID
     * @param action 操作类型: "agree" 同意, "refuse" 拒绝
     * @param remark 备注
     */
    public void executeTask(String processInstanceId, Long taskId, String actionerUserId, String action, String remark) {
        try {
            // TODO: 根据实际SDK调整请求类和方法
            // 示例代码（需要根据实际SDK调整）:
            // var token = dingClient.getAccessToken();
            // var client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/processinstance/execute?access_token=" + token);
            // var request = new OapiProcessinstanceExecuteRequest();
            // request.setProcessInstanceId(processInstanceId);
            // request.setTaskId(taskId);
            // request.setActionerUserId(actionerUserId);
            // request.setActionResult(action);
            // request.setRemark(remark);
            // var response = client.execute(request, token);
            log.warn("执行审批任务功能需要根据实际SDK调整实现, processInstanceId={}, taskId={}, action={}", processInstanceId, taskId, action);
        } catch (Exception e) {
            log.error("执行钉钉审批任务失败, processInstanceId={}, taskId={}, action={}", processInstanceId, taskId, action, e);
            throw new DingClientException("执行钉钉审批任务失败", e);
        }
    }

}
