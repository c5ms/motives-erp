import client from '@/framework/util/apiClient.ts';
import type { DingApprovalQuery } from '@/application/model/query/DingApprovalQuery';
import type { DingApprovalDto } from '@/application/model/dto/DingApprovalDto';
import type { DingApprovalCommentCommand } from '@/application/model/command/DingApprovalCommentCommand';
import type { DingApprovalExecuteCommand } from '@/application/model/command/DingApprovalExecuteCommand';
import type { DingApprovalForwardCommand } from '@/application/model/command/DingApprovalForwardCommand';
import type { DingApprovalDetailDto } from '@/application/model/dto/DingApprovalDetailDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const dingApprovalApi = {
  query(params: DingApprovalQuery, page: PageQuery) {
    return client.get<PageResult<DingApprovalDto>>('approval.queryPurchase', { ...params, ...page });
  },

  queryProduction(params: DingApprovalQuery, page: PageQuery) {
    return client.get<PageResult<DingApprovalDto>>('approval.queryProduction', { ...params, ...page });
  },

  queryQuotation(params: DingApprovalQuery, page: PageQuery) {
    return client.get<PageResult<DingApprovalDto>>('approval.queryQuotation', { ...params, ...page });
  },

  getDetail(processInstanceId: string) {
    return client.get<DingApprovalDetailDto>('approval.getDetail', { processInstanceId });
  },

  comment(command: DingApprovalCommentCommand) {
    return client.post('approval.comment', command);
  },

  execute(command: DingApprovalExecuteCommand) {
    return client.post('approval.execute', command);
  },

  forward(command: DingApprovalForwardCommand) {
    return client.post('approval.forward', command);
  },

  refresh(id: number) {
    return client.get('approval.refresh', { id });
  },
};

export default dingApprovalApi;
