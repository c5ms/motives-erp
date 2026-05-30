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

  resetPassword(id: number, password: string) {
    return client.post(`collaboratorAccount.resetPassword?id=${id}&password=${encodeURIComponent(password)}`);
  },
};

export default collaboratorAccountApi;