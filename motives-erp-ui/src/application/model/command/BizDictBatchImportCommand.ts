import type { BizDictDto } from '@/application/model/dto/BizDictDto.ts';

export interface BizDictBatchImportCommand {
  items?: Array<BizDictDto>;
  autoSubmit?: boolean;
}
