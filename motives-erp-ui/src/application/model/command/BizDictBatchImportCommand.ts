import type BizDictDto from "../dto/BizDictDto";

export default interface BizDictBatchImportCommand {
  items: BizDictDto[];
  autoSubmit?: boolean;
}

