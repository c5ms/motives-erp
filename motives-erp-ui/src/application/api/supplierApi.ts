import client from '@/framework/util/apiClient.ts';
import type { SupplierQuery } from '@/application/model/query/SupplierQuery';
import type { SupplierDto } from '@/application/model/dto/SupplierDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const supplierApi = {
  query(params: SupplierQuery, page: PageQuery) {
    return client.get<PageResult<SupplierDto>>('supplier.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<SupplierDto>(`supplier.getById?id=${id}`);
  },

  save(supplier: SupplierDto) {
    return client.post<SupplierDto>('supplier.save', supplier);
  },

  delete(id: number) {
    return client.post(`supplier.delete?id=${id}`);
  },

  disable(id: number) {
    return client.post<SupplierDto>(`supplier.disable?id=${id}`);
  },

  enable(id: number) {
    return client.post<SupplierDto>(`supplier.enable?id=${id}`);
  },

  submit(id: number) {
    return client.post<SupplierDto>(`supplier.submit?id=${id}`);
  },

  search(keyword: string) {
    return client.get<PageResult<SupplierDto>>('supplier.search', { keyword: keyword || '' });
  },
};

export default supplierApi;
