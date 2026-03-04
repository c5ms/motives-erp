package com.motiveschina.erp.application.controller;

import com.volcengine.ark.runtime.model.responses.constant.ResponsesConstants;
import com.volcengine.ark.runtime.model.responses.content.InputContentItemImage;
import com.volcengine.ark.runtime.model.responses.content.InputContentItemText;
import com.volcengine.ark.runtime.model.responses.item.ItemEasyMessage;
import com.volcengine.ark.runtime.model.responses.item.MessageContent;
import com.volcengine.ark.runtime.model.responses.response.ResponseObject;
import com.volcengine.ark.runtime.service.ArkService;
import com.volcengine.ark.runtime.model.responses.request.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

@RestController
@RequiredArgsConstructor
@Deprecated
public class AiDemoController {



    private static String encodeFile(String filePath) throws IOException {
        byte[] fileBytes = Files.readAllBytes(Paths.get(filePath));
        return Base64.getEncoder().encodeToString(fileBytes);
    }

    public static void main(String[] args) {
        ArkService arkService = ArkService.builder().apiKey("448187b9-88e4-4476-8614-80051fe91a93").baseUrl("https://ark.cn-beijing.volces.com/api/v3").build();

        String base64Data = "";
        try {
            base64Data = "data:image/png;base64," + encodeFile("D:\\蒙迪夫\\工艺单\\一部-单晓\\test\\1772249866347.png");
        } catch (IOException e) {
            System.err.println("encode error: " + e.getMessage());
        }

            CreateResponsesRequest request = CreateResponsesRequest.builder()
                .model("doubao-seed-1-8-251228")
                .input(ResponsesInput.builder().addListItem(
                    ItemEasyMessage.builder().role(ResponsesConstants.MESSAGE_ROLE_USER).content(
                        MessageContent.builder()
                            .addListItem(InputContentItemImage.builder().imageUrl(base64Data).build())
                            .addListItem(InputContentItemText.builder().text(text).build())
                            .build()
                    ).build()
                ).build())
                .build();
            ResponseObject resp = arkService.createResponse(request);
            System.out.println(resp);

            arkService.shutdownExecutor();
        }

    private static String text = "帮我生成一个图片：在额外生成一张图片，把图片中英文位置都替换成汉语含义，返回结果需要返回一个Base64的图片流的字符串,额外内容不需要返回，只要结果";

}
