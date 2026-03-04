import http from '@/application/common/http.ts';
import type { PageQuery, PageResult } from '@/framework/util/useApiClient.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { SasNptsEmlQuery } from '@/application/model/query/SasNptsEmlQuery.ts';

const sasNptsEmlApi = {
  query(params: SasNptsEmlQuery, page: PageQuery) {
    return http.get<PageResult<SasNptsEmlHeadDto>>('sasNptsEml.query', { ...params, ...page });
  },

  getById(id: number) {
    return http.get<SasNptsEmlHeadDto>(`sasNptsEml.getById?id=${id}`);
  },
};

export default sasNptsEmlApi;
