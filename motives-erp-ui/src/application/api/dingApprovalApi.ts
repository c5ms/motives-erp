import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { DingApprovalQuery } from "@/application/model/query/DingApprovalQuery";
import type { DingApprovalDto } from "@/application/model/dto/DingApprovalDto";
import type { DingApprovalCommentCommand } from "@/application/model/command/DingApprovalCommentCommand"
import type { DingApprovalExecuteCommand } from "@/application/model/command/DingApprovalExecuteCommand"
import type { DingApprovalForwardCommand } from "@/application/model/command/DingApprovalForwardCommand"
import type { DingApprovalDetailDto } from "@/application/model/dto/DingApprovalDetailDto"

const dingApprovalApi = {
  query(params: DingApprovalQuery, page: PageQuery) {
    return http.get<PageResult<DingApprovalDto>>("approval.queryPurchase", {...params, ...page});
  },

  getDetail(processInstanceId: string) {
    return http.get<DingApprovalDetailDto>("approval.getDetail", {processInstanceId});
  },

  comment(command: DingApprovalCommentCommand) {
    return http.post("approval.comment", command);
  },

  execute(command: DingApprovalExecuteCommand) {
    return http.post("approval.execute", command);
  },

  forward(command: DingApprovalForwardCommand) {
    return http.post("approval.forward", command);
  },

  refresh(id: number) {
    return http.get("approval.refresh", {id});
  }
};

export default dingApprovalApi;

