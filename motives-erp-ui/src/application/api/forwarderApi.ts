import client from '@/framework/util/apiClient.ts';
import type { ForwarderQuery } from '@/application/model/query/ForwarderQuery';
import type { ForwarderDto } from '@/application/model/dto/ForwarderDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const forwarderApi = {
  query(params: ForwarderQuery, page: PageQuery) {
    return client.get<PageResult<ForwarderDto>>('forwarder.query', { ...params, ...page });
  },

  search(keyword: string) {
    return client.get<PageResult<ForwarderDto>>('forwarder.search', { keyword: keyword || '' });
  },

  getById(id: number) {
    return client.get<ForwarderDto>(`forwarder.getById?id=${id}`);
  },

  save(forwarder: ForwarderDto) {
    return client.post<ForwarderDto>('forwarder.save', forwarder);
  },

  delete(id: number) {
    return client.post(`forwarder.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<ForwarderDto>(`forwarder.submit?id=${id}`);
  },

  enable(id: number) {
    return client.post<ForwarderDto>(`forwarder.enable?id=${id}`);
  },

  disable(id: number) {
    return client.post<ForwarderDto>(`forwarder.disable?id=${id}`);
  },
};

export default forwarderApi;
