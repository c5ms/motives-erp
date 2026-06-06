import client from '@/framework/util/apiClient.ts';
import type { CollaboratorAccountQuery } from '@/application/model/query/CollaboratorAccountQuery';
import type { CollaboratorAccountDto } from '@/application/model/dto/CollaboratorAccountDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const collaboratorAccountApi = {
  query(params: CollaboratorAccountQuery, page: PageQuery) {
    return client.get<PageResult<CollaboratorAccountDto>>('collaboratorAccount.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<CollaboratorAccountDto>(`collaboratorAccount.getById?id=${id}`);
  },

  getByPartner(partnerId: number, partnerType: string) {
    return client.get<CollaboratorAccountDto>(`collaboratorAccount.getByPartner?partnerId=${partnerId}&partnerType=${partnerType}`);
  },

  listByPartners(partnerType: string, partnerIds: number[]) {
    const idsParam = partnerIds.map(id => `partnerIds=${id}`).join('&');
    return client.get<CollaboratorAccountDto[]>(`collaboratorAccount.listByPartners?partnerType=${partnerType}&${idsParam}`);
  },

  save(dto: CollaboratorAccountDto) {
    return client.post<CollaboratorAccountDto>('collaboratorAccount.save', dto);
  },

  delete(id: number) {
    return client.post(`collaboratorAccount.delete?id=${id}`);
  },

  enable(id: number) {
    return client.post<CollaboratorAccountDto>(`collaboratorAccount.enable?id=${id}`);
  },

  disable(id: number) {
    return client.post<CollaboratorAccountDto>(`collaboratorAccount.disable?id=${id}`);
  },

  resetPassword(id: number, newPassword: string) {
    return client.post(`collaboratorAccount.resetPassword?id=${id}&newPassword=${encodeURIComponent(newPassword)}`);
  },
};

export default collaboratorAccountApi;