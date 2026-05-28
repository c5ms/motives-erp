import client from '@/framework/util/apiClient.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';
import type { SampleGarmentBorrowRecordDto } from '@/application/model/dto/SampleGarmentBorrowRecordDto.ts';
import type { SampleGarmentBorrowRecordQuery } from '@/application/model/query/SampleGarmentBorrowRecordQuery.ts';

export interface SampleGarmentBorrowRecordReturnCommand {
  borrowId: number;
  borrowLineId: number;
  qty: number;
  remark?: string;
}

export interface SampleGarmentBorrowRecordLostCommand {
  borrowId: number;
  borrowLineId: number;
  qty: number;
  remark?: string;
}

export interface SampleGarmentBorrowRecordRecoverCommand {
  recordId: number;
  remark?: string;
}

const sampleGarmentBorrowRecordApi = {
  query(params: SampleGarmentBorrowRecordQuery, page: PageQuery) {
    return client.get<PageResult<SampleGarmentBorrowRecordDto>>('sampleGarmentBorrowRecord.query', { ...params, ...page });
  },
  queryByBorrowId(borrowId: number) {
    return client.get<SampleGarmentBorrowRecordDto[]>('sampleGarmentBorrowRecord.queryByBorrowId', { borrowId });
  },
  return(data: SampleGarmentBorrowRecordReturnCommand) {
    return client.post('sampleGarmentBorrowRecord.return', data);
  },
  lost(data: SampleGarmentBorrowRecordLostCommand) {
    return client.post('sampleGarmentBorrowRecord.lost', data);
  },
  recover(data: SampleGarmentBorrowRecordRecoverCommand) {
    return client.post('sampleGarmentBorrowRecord.recover', data);
  },
};

export { sampleGarmentBorrowRecordApi };
