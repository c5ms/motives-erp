import http from '@/application/common/http.ts';
import type { PageQuery, PageResult } from '@/framework/util/useApiClient.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { SasNptsEmlImportResult } from '@/application/model/dto/SasNptsEmlImportResult.ts';
import type { SasNptsEmlQuery } from '@/application/model/query/SasNptsEmlQuery.ts';

const sasNptsEmlApi = {
  query(params: SasNptsEmlQuery, page: PageQuery) {
    return http.get<PageResult<SasNptsEmlHeadDto>>('sasNptsEml.query', { ...params, ...page });
  },

  getById(id: number) {
    return http.get<SasNptsEmlHeadDto>(`sasNptsEml.getById?id=${id}`);
  },

  delete(id: number) {
    return http.post<void>(`sasNptsEml.delete?id=${id}`);
  },

  /** 导入加贸手册（.xls / .xlsx） */
  importExcel(file: File) {
    const formData = new FormData();
    formData.append('file', file);
    return http.post<SasNptsEmlImportResult>('sasNptsEml.importExcel', formData);
  },
};

export default sasNptsEmlApi;
