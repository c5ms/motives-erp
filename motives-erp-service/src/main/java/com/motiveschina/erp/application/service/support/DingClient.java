package com.motiveschina.erp.application.service.support;

import cn.hutool.json.JSONUtil;
import com.aliyun.dingtalkcontact_1_0.models.GetUserHeaders;
import com.aliyun.dingtalkcontact_1_0.models.GetUserResponse;
import com.aliyun.dingtalkcontact_1_0.models.GetUserResponseBody;
import com.aliyun.dingtalkoauth2_1_0.models.*;
import com.aliyun.dingtalkstorage_2_0.Client;
import com.aliyun.dingtalkstorage_2_0.models.*;
import com.aliyun.tea.TeaException;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.Common;
import com.aliyun.teautil.models.RuntimeOptions;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.request.*;
import com.dingtalk.api.response.*;
import com.motiveschina.erp.application.config.DingProperties;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import javax.annotation.Nonnull;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@RequiredArgsConstructor
@Component
public class DingClient {

    private final DingProperties dingProperties;

    private final com.aliyun.dingtalkoauth2_1_0.Client dingOauth2Client;
    private final com.aliyun.dingtalkcontact_1_0.Client dingContactClient;

    private final TokenStore tokenStore = new TokenStore();
    // 钉钉文件上传的父级目录
    private final String parentDentryUuid = "gwva2dxOW4qg7KYotA61ZN0oVbkz3BRL";

    @SneakyThrows
    public String getDingSsoLoginUrl(String redirectTo) {
        var redirectUrl = UriComponentsBuilder.fromUriString(redirectTo)
            .queryParam("is_ding_login", "yes")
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
     *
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
     * @param deptId
     * @param formComponentValues
     * @return
     */
    public String startProcessInstance(String processCode , String originatorUserId , String deptId ,
                                       List<OapiProcessinstanceCreateRequest.FormComponentValueVo> formComponentValues) {
        try {
            processCode = "PROC-9FCCD355-6CB1-4C0A-B1FA-EC38FCA444EF";
            originatorUserId = "17612670030328591";
            //todo 后续用户可能更换部门，要考虑什么调用接口时刷新
            deptId = "933267181";
            var token = getAccessToken();
            OapiProcessinstanceCreateRequest request = new OapiProcessinstanceCreateRequest();
            request.setProcessCode(processCode);
            request.setOriginatorUserId(originatorUserId);
            request.setDeptId(Long.parseLong(deptId));
            //暂时模拟测试表单参数,后续根据实际参数进行封装
            request.setFormComponentValues(formComponentValues());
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
     * 上传文件(使用OSS的header加签方式上传文件)
     * @param unionId
     * @param filePath
     * @return
     */
    public CommitFileResponseBody uploadFile(String unionId, String filePath) throws Exception {
        //todo 后面改成数据流
        filePath = "C:\\Users\\Lenovo\\Desktop\\123.png";
        String fileName = "123.png";
        unionId = "JXksPmtt8oI0vGPkYyphtAiEiE";
        GetFileUploadInfoResponseBody response = getUploadInfo(unionId);
        // 从接口返回信息中拿到url
        String resourceUrl = response.getHeaderSignatureInfo().resourceUrls.get(0);
        // 从接口返回信息中拿到headers
        Map<String, String> headers = response.getHeaderSignatureInfo().getHeaders();
        URL url = new URL(resourceUrl);
        HttpURLConnection connection = (HttpURLConnection)url.openConnection();
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                connection.setRequestProperty(entry.getKey(), entry.getValue());
            }
        }
        connection.setDoOutput(true);
        connection.setRequestMethod("PUT");
        connection.setUseCaches(false);
        connection.setReadTimeout(10000);
        connection.setConnectTimeout(10000);
        connection.connect();
        OutputStream out = connection.getOutputStream();
        InputStream is = new FileInputStream(filePath);
        byte[] b =new byte[1024];
        int temp;
        while ((temp=is.read(b))!=-1){
            out.write(b,0,temp);
        }
        out.flush();
        out.close();
        int responseCode = connection.getResponseCode();
        connection.disconnect();
        if (responseCode == 200) {
             log.info("上传成功");
            return uploadFileToDingTalk(unionId,response.getUploadKey(),fileName);
        } else {
            log.info("上传失败");
        }
        return null;
    }

    /**
     * 获取钉钉文件上传信息
     * @param unionId
     * @return
     */
    public GetFileUploadInfoResponseBody getUploadInfo(String unionId)  {
        try {
            Client client = createClient();
            GetFileUploadInfoHeaders getFileUploadInfoHeaders = new GetFileUploadInfoHeaders();
            getFileUploadInfoHeaders.xAcsDingtalkAccessToken = getAccessToken();
//        GetFileUploadInfoRequest.GetFileUploadInfoRequestOptionPreCheckParam optionPreCheckParam = new GetFileUploadInfoRequest.GetFileUploadInfoRequestOptionPreCheckParam()
//            .setSize(512L)
//            .setName("dentry_name");
            GetFileUploadInfoRequest.GetFileUploadInfoRequestOption option = new GetFileUploadInfoRequest.GetFileUploadInfoRequestOption()
                .setStorageDriver("DINGTALK")
//            .setPreCheckParam(optionPreCheckParam)
                .setPreferRegion("ZHANGJIAKOU")
                .setPreferIntranet(true);
            GetFileUploadInfoRequest getFileUploadInfoRequest = new GetFileUploadInfoRequest()
                .setUnionId(unionId)
                .setProtocol("HEADER_SIGNATURE")
                .setOption(option);

            GetFileUploadInfoResponse response = client.getFileUploadInfoWithOptions(parentDentryUuid, getFileUploadInfoRequest, getFileUploadInfoHeaders, new RuntimeOptions());
            return response.getBody();
        } catch (TeaException err) {
            if (!Common.empty(err.code) && !Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
                log.error(err.code, err.message);
            }

        } catch (Exception _err) {
            TeaException err = new TeaException(_err.getMessage(), _err);
            if (!Common.empty(err.code) && !Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
                log.error(err.code, err.message);
            }
        }
        return null;
    }

    /**
     * 提交文件
     * @param unionId
     * @param uploadKey
     * @param fileName
     * @return
     */
    public CommitFileResponseBody uploadFileToDingTalk(String unionId, String uploadKey, String fileName) {
     try {
        Client client = createClient();
        CommitFileHeaders commitFileHeaders = new CommitFileHeaders();
        commitFileHeaders.xAcsDingtalkAccessToken = getAccessToken();
//        CommitFileRequest.CommitFileRequestOptionAppProperties optionAppProperties0 = new CommitFileRequest.CommitFileRequestOptionAppProperties()
//            .setName("test_name")
//            .setValue("test_value")
//            .setVisibility("PUBLIC");
//        CommitFileRequest.CommitFileRequestOption option = new CommitFileRequest.CommitFileRequestOption()
//            .setSize(512L)
//            .setConflictStrategy("AUTO_RENAME")
//            .setAppProperties(java.util.Arrays.asList(
//                optionAppProperties0
//            ))
//            .setConvertToOnlineDoc(false);
          CommitFileRequest commitFileRequest = new CommitFileRequest()
              .setUnionId(unionId)
              .setUploadKey(uploadKey)
              .setName(fileName);
//            .setOption(option);
           CommitFileResponse response = client.commitFileWithOptions(parentDentryUuid, commitFileRequest, commitFileHeaders, new RuntimeOptions());
            return response.getBody();
        } catch (TeaException err) {
            if (!Common.empty(err.code) && !Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
                log.error(err.code, err.message);
            }
        } catch (Exception _err) {
            TeaException err = new TeaException(_err.getMessage(), _err);
            if (!Common.empty(err.code) && !Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
                log.error(err.code, err.message);
            }
        }
        return  null;
    }

    /**
     * 搜索文件
     * @param operatorId
     * @param keyword
     */
    public SearchDentriesResponseBody searchFile(String operatorId , String keyword)  {
    try {
        operatorId = "JXksPmtt8oI0vGPkYyphtAiEiE";
        keyword = "信息中心测试";
        Client client = createClient();
        SearchDentriesHeaders searchDentriesHeaders = new SearchDentriesHeaders();
        searchDentriesHeaders.xAcsDingtalkAccessToken = getAccessToken();
//        SearchDentriesRequest.SearchDentriesRequestOptionVisitTimeRange optionVisitTimeRange = new SearchDentriesRequest.SearchDentriesRequestOptionVisitTimeRange();
//        SearchDentriesRequest.SearchDentriesRequestOptionCreateTimeRange optionCreateTimeRange = new SearchDentriesRequest.SearchDentriesRequestOptionCreateTimeRange();
//        SearchDentriesRequest.SearchDentriesRequestOption option = new SearchDentriesRequest.SearchDentriesRequestOption()
//           .setNextToken("next_token")
//           .setMaxResults(20)
//            .setDentryCategories(java.util.Arrays.asList(
//                "category"
//            ))
//            .setCreatorIds(java.util.Arrays.asList(
//                "creator_id"
//            ))
//            .setModifierIds(java.util.Arrays.asList(
//                "modifier_id"
//            ))
//            .setCreateTimeRange(optionCreateTimeRange)
//            .setVisitTimeRange(optionVisitTimeRange);
          SearchDentriesRequest searchDentriesRequest = new SearchDentriesRequest()
            .setOperatorId(operatorId)
            .setKeyword(keyword);
          //.setOption(option);

       SearchDentriesResponse response = client.searchDentriesWithOptions(searchDentriesRequest, searchDentriesHeaders, new RuntimeOptions());
        return response.getBody();
        } catch (TeaException err) {
            if (!Common.empty(err.code) && !Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
                log.error(err.code, err.message);
            }
        } catch (Exception _err) {
            TeaException err = new TeaException(_err.getMessage(), _err);
            if (!Common.empty(err.code) && !Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
                log.error(err.code, err.message);
            }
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
    private static OapiProcessinstanceCreateRequest.FormComponentValueVo buildTextComponent(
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
    private static OapiProcessinstanceCreateRequest.FormComponentValueVo buildMultiSelectComponent(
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
    private static OapiProcessinstanceCreateRequest.FormComponentValueVo buildAttachmentComponent(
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
