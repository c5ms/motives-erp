import client from '@/framework/util/apiClient.ts';
import type { MaterialExportDto } from '@/application/model/dto/MaterialExportDto';
import type { MaterialExportQuery } from '@/application/model/query/MaterialExportQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialExportApi = {
  query(params: MaterialExportQuery, page: PageQuery) {
    return client.get<PageResult<MaterialExportDto>>('materialExport.query', { ...params, ...page });
  },
};

export default materialExportApi;
