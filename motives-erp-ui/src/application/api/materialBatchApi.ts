import client from '@/framework/util/apiClient.ts';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import type { MaterialBatchQuery } from '@/application/model/query/MaterialBatchQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialBatchApi = {
  query(params: MaterialBatchQuery, page: PageQuery) {
    return client.get<PageResult<MaterialBatchDto>>('materialBatch.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<MaterialBatchDto>(`materialBatch.getById?id=${id}`);
  },
};

export default materialBatchApi;
