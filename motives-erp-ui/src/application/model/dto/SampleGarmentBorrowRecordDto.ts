export interface SampleGarmentBorrowRecordDto {
  id?: number;
  borrowId?: number;
  borrowLineId?: number;
  stockId?: number;
  styleNo?: string;
  color?: string;
  size?: string;
  operationType?: string;
  qty?: number;
  remark?: string;
  operationTime?: string;
  operatorId?: number;
  operatorName?: string;
}
