import client from '@/framework/util/apiClient.ts';
import type { DingDeptQuery } from '@/application/model/query/DingDeptQuery';
import type { DingDeptDto } from '@/application/model/dto/DingDeptDto';

export default {
  searchDept(params: DingDeptQuery) {
    return client.get<DingDeptDto[]>('dept.search', params);
  },

  list() {
    return client.get<DingDeptDto[]>('dept.list');
  },

  sync() {
    return client.post<number>('dept.sync');
  },
};
