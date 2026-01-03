package com.motiveschina.erp.application.service.support;

import com.aliyun.dingtalkoauth2_1_0.models.*;
import com.aliyun.dingtalkstorage_2_0.Client;
import com.aliyun.dingtalkstorage_2_0.models.*;
import com.aliyun.tea.TeaException;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.Common;
import com.aliyun.teautil.models.RuntimeOptions;
import com.dingtalk.api.request.*;
import com.dingtalk.api.response.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

@Slf4j
@RequiredArgsConstructor
@Component
public class DingUploadClient {

    private final DingClient dingClient;

    // 钉钉文件上传的父级目录
    private final String parentDentryUuid = "gwva2dxOW4qg7KYotA61ZN0oVbkz3BRL";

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
            getFileUploadInfoHeaders.xAcsDingtalkAccessToken = dingClient.getAccessToken();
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
        commitFileHeaders.xAcsDingtalkAccessToken = dingClient.getAccessToken();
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
        searchDentriesHeaders.xAcsDingtalkAccessToken = dingClient.getAccessToken();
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

    public Client createClient() throws Exception {
        Config config = new Config();
        config.protocol = "https";
        config.regionId = "central";
        return new Client(config);
    }
}
