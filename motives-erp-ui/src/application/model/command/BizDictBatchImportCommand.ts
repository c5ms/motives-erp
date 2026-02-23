import type { BizDictDto } from "../dto/BizDictDto";

export interface BizDictBatchImportCommand {
  items: BizDictDto[];
  autoSubmit?: boolean;
}

