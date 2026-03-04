import http from '@/application/common/http.ts';
import type { PageQuery, PageResult } from '@/framework/util/useApiClient.ts';
import type { InvtHeadTypeDto } from '@/application/model/dto/InvtHeadTypeDto.ts';
import type { InvtHeadTypeQuery } from '@/application/model/query/InvtHeadTypeQuery.ts';

const invtHeadTypeApi = {
  query(params: InvtHeadTypeQuery, page: PageQuery) {
    return http.get<PageResult<InvtHeadTypeDto>>('invtHeadType.query', { ...params, ...page });
  },

  getById(id: number) {
    return http.get<InvtHeadTypeDto>(`invtHeadType.getById?id=${id}`);
  },
};

export default invtHeadTypeApi;

