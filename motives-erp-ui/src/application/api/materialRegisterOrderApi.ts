import client from '@/framework/util/apiClient.ts';
import type { MaterialRegisterOrderQuery } from '@/application/model/query/MaterialRegisterOrderQuery';
import type { MaterialRegisterOrderDto } from '@/application/model/dto/MaterialRegisterOrderDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialRegisterOrderApi = {
  query(params: MaterialRegisterOrderQuery, page: PageQuery) {
    return client.get<PageResult<MaterialRegisterOrderDto>>('materialRegisterOrder.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<MaterialRegisterOrderDto>(`materialRegisterOrder.getById?id=${id}`);
  },

  save(dto: MaterialRegisterOrderDto) {
    return client.post<MaterialRegisterOrderDto>('materialRegisterOrder.save', dto);
  },

  delete(id: number) {
    return client.post(`materialRegisterOrder.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<MaterialRegisterOrderDto>(`materialRegisterOrder.submit?id=${id}`);
  },
};

export default materialRegisterOrderApi;
