import type { SampleGarmentBorrowRecordCommand } from '@/application/model/command/SampleGarmentBorrowRecordCommand.ts';

export interface SampleGarmentBorrowCompleteCommand {
  id?: number;
  records?: Array<SampleGarmentBorrowRecordCommand>;
}
