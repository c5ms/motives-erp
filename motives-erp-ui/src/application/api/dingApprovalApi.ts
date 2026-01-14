import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type DingApprovalQuery from "@/application/model/query/DingApprovalQuery";
import type DingApprovalDto from "@/application/model/dto/DingApprovalDto";
import type DingApprovalSaveCommand from "@/application/model/command/DingApprovalSaveCommand.ts";
import type DingApprovalCommentCommand from "@/application/model/command/DingApprovalCommentCommand.ts";
import type DingApprovalExecuteCommand from "@/application/model/command/DingApprovalExecuteCommand.ts";
import type DingApprovalForwardCommand from "@/application/model/command/DingApprovalForwardCommand.ts";
import type DingApprovalRevokeCommand from "@/application/model/command/DingApprovalRevokeCommand.ts";
import type DingApprovalDetailDto from "@/application/model/dto/DingApprovalDetailDto.ts";

const dingApprovalApi = {
  query(params: DingApprovalQuery, page: PageQuery) {
    return http.get<PageResult<DingApprovalDto>>("dingApproval.query", {...params, ...page});
  },

  save(command: DingApprovalSaveCommand) {
    return http.post<DingApprovalDto>("dingApproval.save", command);
  },

  getDetail(processInstanceId: string) {
    return http.get<DingApprovalDetailDto>("dingApproval.getDetail", {processInstanceId});
  },

  comment(command: DingApprovalCommentCommand) {
    return http.post("dingApproval.comment", command);
  },

  execute(command: DingApprovalExecuteCommand) {
    return http.post("dingApproval.execute", command);
  },

  forward(command: DingApprovalForwardCommand) {
    return http.post("dingApproval.forward", command);
  },

  revoke(command: DingApprovalRevokeCommand) {
    return http.post("dingApproval.revoke", command);
  },

  refresh(id: number) {
    return http.get("dingApproval.refresh", {id});
  }
};

export default dingApprovalApi;

