package com.motiveschina.erp.application.controller;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.application.service.support.DingUploadClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "钉钉审批", description = "钉钉审批流程接口")
@RequiredArgsConstructor
public class DingApprovalController {

    private final DingClient dingClient;
    private final DingUploadClient uploadClient;


    @Operation(summary = "发起审批实例")
    @GetMapping("dingApproval.startProcessInstance")
    public String startProcessInstance()  {
        //返回审批实例ID
       return dingClient.startProcessInstance(null,null,null,null);
    }

    @Operation(summary = "test")
    @GetMapping("dingApproval.test")
    public void test() throws Exception {
        //查询目录文件
        uploadClient.searchFile(null,null);
        //上传附件
        uploadClient.uploadFile(null, null);
    }
}

