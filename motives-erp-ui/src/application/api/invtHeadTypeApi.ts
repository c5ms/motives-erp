import client from "@/framework/util/apiClient.ts";
import type {PageQuery, PageResult} from "@/framework/util/Query.ts";
import type {InvtHeadTypeDto} from '@/application/model/dto/InvtHeadTypeDto.ts';
import type {InvtHeadTypeQuery} from '@/application/model/query/InvtHeadTypeQuery.ts';

const invtHeadTypeApi = {
  query(params: InvtHeadTypeQuery, page: PageQuery) {
    return client.get<PageResult<InvtHeadTypeDto>>('invtHeadType.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<InvtHeadTypeDto>(`invtHeadType.getById?id=${id}`);
  },

  delete(id: number) {
    return client.post<void>(`invtHeadType.delete?id=${id}`);
  },

  /** 导入核注清单（.xls / .xlsx / .pdf） */
  importExcel(file: File) {
    const formData = new FormData();
    formData.append('file', file);
    return client.post<string>('invtHeadType.importExcel', formData);
  },
};

export default invtHeadTypeApi;

