import client from '@/framework/util/apiClient.ts';
import type { MaterialImportDto } from '@/application/model/dto/MaterialImportDto';
import type { MaterialImportQuery } from '@/application/model/query/MaterialImportQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialImportApi = {
  query(params: MaterialImportQuery, page: PageQuery) {
    return client.get<PageResult<MaterialImportDto>>('materialImport.query', { ...params, ...page });
  },
};

export default materialImportApi;
