import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { SasInvtHeadDto } from '@/application/model/dto/SasInvtHeadDto.ts';
import type { SasInvtHeadQuery } from '@/application/model/query/SasInvtHeadQuery.ts';

const sasInvtHeadApi = {
  query(params: SasInvtHeadQuery, page: PageQuery) {
    return client.get<PageResult<SasInvtHeadDto>>('sasInvtHead.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<SasInvtHeadDto>(`sasInvtHead.getById?id=${id}`);
  },

  delete(id: number) {
    return client.post<void>(`sasInvtHead.delete?id=${id}`);
  },

  /** 导入核注清单（.xls / .xlsx / .pdf） */
  importExcel(file: File) {
    const formData = new FormData();
    formData.append('file', file);
    return client.post<string>('sasInvtHead.importExcel', formData);
  },
};

export default sasInvtHeadApi;
