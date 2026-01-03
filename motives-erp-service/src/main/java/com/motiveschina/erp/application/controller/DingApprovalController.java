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
    private final DingUploadClient dingUploadClient;

    @Operation(summary = "发起审批实例")
    @GetMapping("dingApproval.startProcessInstance")
    public String startProcessInstance()  {
        //返回审批实例ID
       return dingClient.startProcessInstance(null,null,null,null);
    }

    @Operation(summary = "test")
    @GetMapping("dingApproval.test")
    public void  test() throws Exception {
//        //查询目录文件
//        dingUploadClient.searchFile(null,null);
//        //上传附件
//        dingClient.uploadFile(null, null);
        //todo 流程改复杂点，看tasks列表的变化,取第一条最新的。

       dingClient.getProcessInstance( null);
//         dingClient.executeTask (null, null, null, null, null, null );
//         dingClient.forwardWorkflowTask(null, null, null, null, null);
//        dingClient.addComment(null, null, null).body
//          dingClient.revokeProcessInstance(null, null, null);
 //       dingClient.forwardWorkflowTask(null, null, null, null, null);
    }
}

