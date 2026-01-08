package com.motiveschina.erp.application.service.support;
import cn.hutool.json.JSONUtil;
import com.aliyun.dingtalkcontact_1_0.models.GetUserHeaders;
import com.aliyun.dingtalkcontact_1_0.models.GetUserResponse;
import com.aliyun.dingtalkcontact_1_0.models.GetUserResponseBody;
import com.aliyun.dingtalkoauth2_1_0.models.*;
import com.aliyun.dingtalkworkflow_1_0.Client;
import com.aliyun.dingtalkworkflow_1_0.models.*;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.request.*;
import com.dingtalk.api.response.*;
import com.motiveschina.erp.application.config.DingProperties;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.financial.Settlement;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import javax.annotation.Nonnull;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Slf4j
@RequiredArgsConstructor
@Component
public class DingClient {

    private final DingProperties dingProperties;
    private final com.aliyun.dingtalkoauth2_1_0.Client dingOauth2Client;
    private final com.aliyun.dingtalkcontact_1_0.Client dingContactClient;
    private final TokenStore tokenStore = new TokenStore();


    @SneakyThrows
    public String getDingSsoLoginUrl(String redirectTo) {
        var redirectUrl=UriComponentsBuilder.fromUriString(redirectTo)
            .queryParam("is_ding_login","yes")
            .build(false)
            .toUriString();
        return UriComponentsBuilder.fromUriString("https://login.dingtalk.com/oauth2/auth")
            .queryParam("client_id", dingProperties.getClientId())
            .queryParam("redirect_uri", URLEncoder.encode(redirectUrl, StandardCharsets.UTF_8))
            .queryParam("scope", URLEncoder.encode("openid corpid", StandardCharsets.UTF_8))
            .queryParam("response_type", "code")
            .queryParam("prompt", "consent")
            .build(true)
            .toUriString();
    }

    public GetUserResponseBody getUserForSso(String accessToken) throws Exception {
        GetUserHeaders getUserHeaders = new GetUserHeaders();
        getUserHeaders.xAcsDingtalkAccessToken = accessToken;
        GetUserResponse resp = dingContactClient.getUserWithOptions("me", getUserHeaders, new RuntimeOptions());
        return resp.getBody();
    }


    public GetUserTokenResponseBody getUserTokenForSso(String authCode) throws Exception {
        var getUserTokenRequest = new GetUserTokenRequest()
            .setClientId(dingProperties.getClientId())
            .setClientSecret(dingProperties.getClientSecret())
            .setCode(authCode)
            .setGrantType("authorization_code");
        GetUserTokenResponse getUserTokenResponse = dingOauth2Client.getUserToken(getUserTokenRequest);
        return getUserTokenResponse.getBody();
    }

    public OapiV2DepartmentGetResponse.DeptGetResponse getDeptByDeptId(Long deptId) {
        try {
            var client = createClient("https://oapi.dingtalk.com/topapi/v2/department/get");
            var oapiV2DepartmentGetRequest = new OapiV2DepartmentGetRequest();
            oapiV2DepartmentGetRequest.setDeptId(deptId);
            return client.execute(oapiV2DepartmentGetRequest, dingProperties.getClientId(), dingProperties.getClientSecret()).getResult();
        } catch (Exception e) {
            throw new DingClientException("根据id获取部门详情失败", e);
        }
    }

    public OapiV2DepartmentListparentbyuserResponse.DeptListParentByUserResponse listDeptByUserId(String userid) {
        try {
            var client = createClient("https://oapi.dingtalk.com/topapi/v2/department/listparentbyuser");

            var req = new OapiV2DepartmentListparentbyuserRequest();
            req.setUserid(userid);
            var rsp = client.execute(req, "");
            return rsp.getResult();
        } catch (Exception e) {
            throw new DingClientException("获取用户的所有父级部门失败", e);
        }
    }

    public OapiUserGetbyunionidResponse.UserGetByUnionIdResponse getUserByUnionId(String unionid) {
        try {
            var client = createClient("https://oapi.dingtalk.com/topapi/user/getbyunionid");

            var oapiUserGetbyunionidRequest = new OapiUserGetbyunionidRequest();
            oapiUserGetbyunionidRequest.setUnionid(unionid);
            return client.execute(oapiUserGetbyunionidRequest, dingProperties.getClientId(), dingProperties.getClientSecret()).getResult();
        } catch (Exception e) {
            throw new DingClientException("根据unionId获取用户信息失败", e);
        }
    }

    public OapiV2UserGetResponse.UserGetResponse getUserByUserId(String userId) {
        try {
            var token = this.getAccessToken();
            var client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/v2/user/get?access_token=" + token);
            var userGetRequest = new OapiV2UserGetRequest();
            userGetRequest.setUserid(userId);
            return client.execute(userGetRequest, "").getResult();
        } catch (Exception e) {
            throw new DingClientException("根据id获取用户信息失败", e);
        }
    }


    public OapiV2UserListResponse.PageResult listUserByDept(Long deptId, long from, long size) {
        try {
            var client = createClient("https://oapi.dingtalk.com/topapi/v2/user/list");
            var userListRequest = new OapiV2UserListRequest();
            userListRequest.setDeptId(deptId);
            userListRequest.setCursor(from);
            userListRequest.setSize(size);
            return client.execute(userListRequest, "").getResult();
        } catch (Exception e) {
            throw new DingClientException("根据部门列出所有用户失败", e);
        }
    }

    /**
     * 发送钉钉群聊机器人消息，
     * @ param msg
     * @ param token 群里的那个机器人的准用token
     */
    public void sendRobotMsg(String msg, String token) {
        try {
            var client = new DefaultDingTalkClient("https://oapi.dingtalk.com/robot/send?access_token=" + token);
            OapiRobotSendRequest req = new OapiRobotSendRequest();
            req.setMsgtype("text"); // 消息类型为text
            OapiRobotSendRequest.Text text = new OapiRobotSendRequest.Text();
            text.setContent(msg); // 文本内容
            req.setText(text);
            // 构建@信息
            OapiRobotSendRequest.At at = new OapiRobotSendRequest.At();
            at.setIsAtAll(true); // 是否@所有人
            req.setAt(at);
            // 发送请求
            client.execute(req);
        } catch (Exception e) {
            throw new DingClientException("根据id获取用户信息失败", e);
        }
    }

    /**
     * 发起审批实例
     * @param processCode
     * @param originatorUserId
     * @param deptId 如传其他部门ID,则钉钉显示其他部门信息,如传入的部门ID不存在,则钉钉显示空，但如果审批逻辑为下级主管审批,可能造成数据的错乱指定错误。
     * @param formComponentValues
     * @return
     */
    public String startProcessInstance(String processCode , String originatorUserId , Long deptId ,
                                       List<OapiProcessinstanceCreateRequest.FormComponentValueVo> formComponentValues) {
        String uuid = UUID.randomUUID().toString();
        try {
            var token = getAccessToken();
            OapiProcessinstanceCreateRequest request = new OapiProcessinstanceCreateRequest();
            request.setProcessCode(processCode);
            request.setOriginatorUserId(originatorUserId);
            request.setDeptId(deptId);
            //暂时模拟测试表单参数,后续根据实际参数进行封装
            request.setFormComponentValues(formComponentValues);
            var client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/processinstance/create?access_token=" + token);
            log.info("{}startProcessInstance request:{}", uuid, JSONUtil.toJsonStr(request));
            OapiProcessinstanceCreateResponse response = client.execute(request, token);
            log.info("{}startProcessInstance response:{}", uuid, JSONUtil.toJsonStr(response));
            if (!response.isSuccess()) {
                //todo 接入钉钉通知异常情况
               throw BusinessException.of("钉钉审批发起失败,请联系信息中心排查");
            }
            return response.getProcessInstanceId();
        } catch (Exception e) {
            //todo 接入钉钉通知异常情况
            log.info("startProcessInstance发起钉钉审批实例失败", e);
            throw BusinessException.of("钉钉审批发起失败,请联系信息中心排查");
        }
    }

    /**
     * 撤销审批实例
     * @param processInstanceId
     * @param operatingUserId
     * @param remark
     */
    public void revokeProcessInstance(String processInstanceId, String operatingUserId, String remark )  {
        try {
            operatingUserId = "17612670030328591";
            Client client = createClient();
            TerminateProcessInstanceHeaders terminateProcessInstanceHeaders = new TerminateProcessInstanceHeaders();
            terminateProcessInstanceHeaders.xAcsDingtalkAccessToken = getAccessToken();
            TerminateProcessInstanceRequest terminateProcessInstanceRequest = new TerminateProcessInstanceRequest()
                .setProcessInstanceId(processInstanceId)
                .setIsSystem(false)
                .setRemark(remark)
                .setOperatingUserId(operatingUserId);
            TerminateProcessInstanceResponse response = client.terminateProcessInstanceWithOptions(terminateProcessInstanceRequest, terminateProcessInstanceHeaders, new RuntimeOptions());
            System.out.printf("成功");
        } catch (Exception err) {
            log.error("发起钉钉审批实例失败", err);
        }
    }

    /**
     * 查询单个审批实例
     * @param processInstanceId 审批实例ID
     * @return 审批实例详情
     */
    public OapiProcessinstanceGetResponse.ProcessInstanceTopVo getProcessInstance(String processInstanceId) {
        try {
            var token = getAccessToken();
            var client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/processinstance/get?access_token=" + token);
            var request = new OapiProcessinstanceGetRequest();
            request.setProcessInstanceId(processInstanceId);
            OapiProcessinstanceGetResponse response = client.execute(request, token);
            System.out.printf("完成");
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
     * @param processInstanceId 审批实例ID
     * @param commentUserId 评论人用户ID
     * @param text 评论内容
     */
    public AddProcessInstanceCommentResponse addComment(String processInstanceId, String commentUserId, String text) {
        try {
            commentUserId = "17612670030328591";
            Client client = createClient();
            com.aliyun.dingtalkworkflow_1_0.models.AddProcessInstanceCommentHeaders addProcessInstanceCommentHeaders = new com.aliyun.dingtalkworkflow_1_0.models.AddProcessInstanceCommentHeaders();
            addProcessInstanceCommentHeaders.xAcsDingtalkAccessToken = getAccessToken();
            com.aliyun.dingtalkworkflow_1_0.models.AddProcessInstanceCommentRequest addProcessInstanceCommentRequest = new com.aliyun.dingtalkworkflow_1_0.models.AddProcessInstanceCommentRequest()
                .setProcessInstanceId(processInstanceId)
                .setText(text)
                .setCommentUserId(commentUserId);
            return client.addProcessInstanceCommentWithOptions(addProcessInstanceCommentRequest, addProcessInstanceCommentHeaders, new com.aliyun.teautil.models.RuntimeOptions());
        } catch (Exception err) {
            log.error("添加审批实例评论失败, processInstanceId={}", processInstanceId, err);
        }
        return null;
    }

    /**
     * 执行审批任务（同意/拒绝）
     * @param processInstanceId
     * @param taskId
     * @param result
     * @param actionerUserId
     * @param remark
     */
    public void executeTask(String processInstanceId, Long taskId, String result, String actionerUserId, String remark) {
        try {
            //todo 需要改成当前执行节点的审批人userId和taskId
            actionerUserId = "17612670030328591";
            Client client = createClient();
            ExecuteProcessInstanceHeaders executeProcessInstanceHeaders = new ExecuteProcessInstanceHeaders();
            executeProcessInstanceHeaders.xAcsDingtalkAccessToken = getAccessToken();
//            ExecuteProcessInstanceRequest.ExecuteProcessInstanceRequestFileAttachments fileAttachments0 = new ExecuteProcessInstanceRequest.ExecuteProcessInstanceRequestFileAttachments()
//                .setSpaceId("123")
//                .setFileSize("1024")
//                .setFileId("B1oQixxxx")
//                .setFileName("文件名称。")
//                .setFileType("file");
//            ExecuteProcessInstanceRequest.ExecuteProcessInstanceRequestFile file = new ExecuteProcessInstanceRequest.ExecuteProcessInstanceRequestFile()
//                .setPhotos(java.util.Arrays.asList(
//                    "https://url1"
//                ))
//                .setAttachments(java.util.Arrays.asList(
//                    fileAttachments0
//                ));
            ExecuteProcessInstanceRequest executeProcessInstanceRequest = new ExecuteProcessInstanceRequest()
                .setProcessInstanceId(processInstanceId)
                .setRemark(remark)
                .setResult(result)
                .setActionerUserId(actionerUserId)
                .setTaskId(taskId);
//                .setFile(file);
            ExecuteProcessInstanceResponse response = client.executeProcessInstanceWithOptions(executeProcessInstanceRequest, executeProcessInstanceHeaders, new com.aliyun.teautil.models.RuntimeOptions());
            System.out.printf("完成");
        } catch (Exception e) {
            log.error("执行钉钉审批任务失败, processInstanceId={}, taskId={} ", processInstanceId, taskId, e);
            throw new DingClientException("执行钉钉审批任务失败", e);
        }
    }

    /**
     * 转交审批任务
     * @param processInstanceId
     * @param taskId
     * @param toUserId
     * @param operateUserId
     * @param remark
     */
    public void forwardWorkflowTask(String processInstanceId, Long taskId, String toUserId ,String operateUserId, String remark)  {
        try {
//           toUserId = "17448773609797742";
            operateUserId = "17612670030328591";
            Client client = createClient();
            RedirectWorkflowTaskHeaders redirectWorkflowTaskHeaders = new RedirectWorkflowTaskHeaders();
            redirectWorkflowTaskHeaders.xAcsDingtalkAccessToken = getAccessToken();
//        RedirectWorkflowTaskRequest.RedirectWorkflowTaskRequestFileAttachments fileAttachments0 = new RedirectWorkflowTaskRequest.RedirectWorkflowTaskRequestFileAttachments()
//            .setSpaceId("123")
//            .setFileSize("1024")
//            .setFileId("B1oQixxxx")
//            .setFileName("文件名称")
//            .setFileType("file");
//        RedirectWorkflowTaskRequest.RedirectWorkflowTaskRequestFile file = new RedirectWorkflowTaskRequest.RedirectWorkflowTaskRequestFile()
//            .setPhotos(java.util.Arrays.asList(
//                "\"https://url1\""
//            ))
//            .setAttachments(java.util.Arrays.asList(
//                fileAttachments0
//            ));
            RedirectWorkflowTaskRequest redirectWorkflowTaskRequest = new RedirectWorkflowTaskRequest()
                .setTaskId(taskId)
                .setToUserId(toUserId)
                .setRemark(remark)
                .setOperateUserId(operateUserId);
//            .setActionName("test")
//            .setFile(file);
            client.redirectWorkflowTaskWithOptions(redirectWorkflowTaskRequest, redirectWorkflowTaskHeaders, new com.aliyun.teautil.models.RuntimeOptions());
        } catch (Exception err) {
            log.error("转交审批任务失败, processInstanceId={}, taskId={}, toUserId={}, operateUserId={}", processInstanceId, taskId, toUserId, operateUserId, err);
        }
    }

    public  void getInstanceList(String processCode , Long nextToken)  {
        try {
        Client client = createClient();
        ListProcessInstanceIdsHeaders listProcessInstanceIdsHeaders = new ListProcessInstanceIdsHeaders();
        listProcessInstanceIdsHeaders.xAcsDingtalkAccessToken = getAccessToken();
        ListProcessInstanceIdsRequest listProcessInstanceIdsRequest = new ListProcessInstanceIdsRequest()
            .setProcessCode("PROC-FF6Y2xxxx")
            .setStartTime(1L)
            .setEndTime(1496678400000L)
            .setNextToken(nextToken)
            .setMaxResults(20L)
            .setUserIds(List.of(
                "发起userid"
            ))
            .setStatuses(List.of(
                DingApprovalStatus.COMPLETED.name()
            ));

            ListProcessInstanceIdsResponse response = client.listProcessInstanceIdsWithOptions(listProcessInstanceIdsRequest, listProcessInstanceIdsHeaders, new com.aliyun.teautil.models.RuntimeOptions());
        } catch (Exception err) {
            log.error("获取审批实例列表失败", err);
        }
    }

    public static void main(String[] args) {
        System.out.printf(LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()).toString());
    }
    /**
     * 获取审批Schema
     */
    public QuerySchemaByProcessCodeResponse getSchema(String processCode) {
        try {
            Client client = createClient();
            QuerySchemaByProcessCodeHeaders querySchemaByProcessCodeHeaders = new QuerySchemaByProcessCodeHeaders();
            querySchemaByProcessCodeHeaders.xAcsDingtalkAccessToken = getAccessToken();
            QuerySchemaByProcessCodeRequest querySchemaByProcessCodeRequest = new QuerySchemaByProcessCodeRequest()
                .setProcessCode(processCode);
            return client.querySchemaByProcessCodeWithOptions(querySchemaByProcessCodeRequest, querySchemaByProcessCodeHeaders, new RuntimeOptions());
        } catch (Exception err) {
            log.error("获取审批Schema失败", err);
        }
        return null;
    }

    /**
     * 拼装审批表单组件值列表（含表格控件）
     * @return 表单组件值列表
     */
    public static List<OapiProcessinstanceCreateRequest.FormComponentValueVo> formComponentValues() {
        var request = new OapiProcessinstanceCreateRequest();

        List<OapiProcessinstanceCreateRequest.FormComponentValueVo> formComponentValues = new ArrayList<>();
        formComponentValues.add(buildTextComponent(
            "我是标题内容", // 组件值
            "标题" // 组件名称（可选，建议填写）
        ));
        formComponentValues.add(buildTextComponent(
            "我是多行标题", // 组件值
            "多行标题" // 组件名称（可选，建议填写）
        ));
        formComponentValues.add(buildTextComponent(
            "5", // 组件值
            "天数" // 组件名称（可选，建议填写）
        ));
        formComponentValues.add(buildTextComponent(
            "10.00", // 组件值
            "金额" // 组件名称（可选，建议填写）
        ));
        // 5. 日期组件（示例：申请日期）
        formComponentValues.add(buildTextComponent(
            "2025-12-30", // 日期值,按照模板配置格式化
            "日期"
        ));

        formComponentValues.add(buildTextComponent(
            "选项1", // 单选选项值
            "单选框"
        ));

        formComponentValues.add(buildMultiSelectComponent(
            List.of("选项1", "选项3"), // 多选选项值列表
            "多选框"
        ));
        List<Map<String, String>> attachmentList = new ArrayList<>();
        Map<String, String> fileInfo = new HashMap<>();
        fileInfo.put("spaceId", "1270550483"); // 核心：媒体文件ID
        fileInfo.put("fileId", "194010855343"); // 文件名
        fileInfo.put("fileName", "跟单流程"); // 文件大小（字节）
        fileInfo.put("fileSize", "893590"); // 文件大小（字节）
        attachmentList.add(fileInfo);
//        fileInfo = new HashMap<>();
//        //提交文件接口返回的参数赋值文件附件
//        fileInfo.put("fileId", boby.getDentry().getId());
//        fileInfo.put("fileName", boby.getDentry().getName());
//        fileInfo.put("fileSize", String.valueOf(boby.getDentry().getSize()));
//        attachmentList.add(fileInfo);
        formComponentValues.add(buildAttachmentComponent(
            attachmentList,
            "附件"
        ));
        request.setFormComponentValues(formComponentValues);
        return formComponentValues;
    }

    /**
     * 构造审批字段 (文本、多行文本、数字、金额、日期、单选框)
     * @param value
     * @param name
     * @return
     */
    public static OapiProcessinstanceCreateRequest.FormComponentValueVo buildTextComponent(
        String value, String name) {
        OapiProcessinstanceCreateRequest.FormComponentValueVo component = new OapiProcessinstanceCreateRequest.FormComponentValueVo();
        component.setName(name);
        component.setValue(value);
        return component;
    }

    /**
     * 多选框
     * @param selectValues
     * @param name
     * @return
     */
    public static OapiProcessinstanceCreateRequest.FormComponentValueVo buildMultiSelectComponent(
        List<String> selectValues, String name) {
        OapiProcessinstanceCreateRequest.FormComponentValueVo component = new OapiProcessinstanceCreateRequest.FormComponentValueVo();
        component.setName(name);
        component.setValue(JSONUtil.toJsonStr(selectValues));
        return component;
    }

    /**
     * 构建附件上传组件
     * @param attachmentList 附件列表
     * @param name 组件名称
     * @return 附件组件
     */
    public static OapiProcessinstanceCreateRequest.FormComponentValueVo buildAttachmentComponent(
        List<Map<String, String>> attachmentList, String name) {
        OapiProcessinstanceCreateRequest.FormComponentValueVo component = new OapiProcessinstanceCreateRequest.FormComponentValueVo();
        component.setName(name);
        component.setValue(JSONUtil.toJsonStr(attachmentList));
        return component;
    }


    @Nonnull
    private DefaultDingTalkClient createClient(String url) throws Exception {
        var token = this.getAccessToken();
        return new DefaultDingTalkClient(url + "?access_token=" + token);
    }

    public synchronized String getAccessToken() throws Exception {
        if (this.tokenStore.isExpired()) {
            var token = this.createNewAccessToken();
            this.tokenStore.put(token.getAccessToken());
        }
        return tokenStore.getToken().orElseThrow();
    }

    private synchronized GetAccessTokenResponseBody createNewAccessToken() throws Exception {
        GetAccessTokenRequest getAccessTokenRequest = new GetAccessTokenRequest();
        getAccessTokenRequest.setAppKey(dingProperties.getClientId());
        getAccessTokenRequest.setAppSecret(dingProperties.getClientSecret());
        GetAccessTokenResponse response = dingOauth2Client.getAccessToken(getAccessTokenRequest);
        return response.getBody();
    }


    public Client createClient() throws Exception {
        Config config = new Config();
        config.protocol = "https";
        config.regionId = "central";
        return new Client(config);
    }

    public static class TokenStore {
        public static final long EXPIRE_IN = 1000 * 60 * 60;
        private long putInTime;
        private String token;

        public void put(String token) {
            this.token = token;
            this.putInTime = System.currentTimeMillis();
            log.info("创建新的 accessToken");
        }

        public boolean isExpired() {
            return System.currentTimeMillis() - putInTime > EXPIRE_IN;
        }

        public synchronized Optional<String> getToken() {
            if (isExpired()) {
                return Optional.empty();
            }
            return Optional.of(token);
        }
    }


}
