import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { SampleGarmentBorrowDto } from '@/application/model/dto/SampleGarmentBorrowDto.ts';
import type { SampleGarmentBorrowQuery } from '@/application/model/query/SampleGarmentBorrowQuery.ts';
import type { SampleGarmentBorrowCommand } from '@/application/model/command/SampleGarmentBorrowCommand.ts';

const sampleGarmentBorrowApi = {
  query(params: SampleGarmentBorrowQuery, page: PageQuery) {
    return client.get<PageResult<SampleGarmentBorrowDto>>('sampleGarmentBorrow.query', { ...params, ...page });
  },
  getById(id: number) {
    return client.get<SampleGarmentBorrowDto>(`sampleGarmentBorrow.getById?id=${id}`);
  },
  create(data: SampleGarmentBorrowCommand) {
    return client.post<SampleGarmentBorrowDto>('sampleGarmentBorrow.create', data);
  },
  update(data: SampleGarmentBorrowCommand) {
    return client.post<SampleGarmentBorrowDto>('sampleGarmentBorrow.update', data);
  },
  delete(id: number) {
    return client.post(`sampleGarmentBorrow.delete?id=${id}`);
  },
  submit(id: number) {
    return client.post(`sampleGarmentBorrow.submit?id=${id}`);
  },
  approve(id: number) {
    return client.post(`sampleGarmentBorrow.approve?id=${id}`);
  },
  complete(id: number) {
    return client.post(`sampleGarmentBorrow.complete?id=${id}`);
  },
  close(id: number) {
    return client.post(`sampleGarmentBorrow.close?id=${id}`);
  },
};

export { sampleGarmentBorrowApi };
