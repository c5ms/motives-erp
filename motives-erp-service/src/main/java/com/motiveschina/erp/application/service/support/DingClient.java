package com.motiveschina.erp.application.service.support;

import com.aliyun.dingtalkcontact_1_0.models.GetUserHeaders;
import com.aliyun.dingtalkcontact_1_0.models.GetUserResponse;
import com.aliyun.dingtalkcontact_1_0.models.GetUserResponseBody;
import com.aliyun.dingtalkoauth2_1_0.models.*;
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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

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

    @Nonnull
    private DefaultDingTalkClient createClient(String url) throws Exception {
        var token = this.getAccessToken();
        return new DefaultDingTalkClient(url + "?access_token=" + token);
    }

    private synchronized String getAccessToken() throws Exception {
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
