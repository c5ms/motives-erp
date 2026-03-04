import type { InvtListTypeDto } from '@/application/model/dto/InvtListTypeDto.ts';

export interface InvtHeadTypeDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  bondInvtNo?: string;
  seqNo?: string;
  putrecNo?: string;
  etpsInnerInvtNo?: string;
  bizopEtpsSccd?: string;
  bizopEtpsno?: string;
  bizopEtpsNm?: string;
  rcvgdEtpsno?: string;
  rvsngdEtpsSccd?: string;
  rcvgdEtpsNm?: string;
  dclEtpsSccd?: string;
  dclEtpsno?: string;
  dclEtpsNm?: string;
  invtDclTime?: string;
  entryDclTime?: string;
  entryNo?: string;
  rltInvtNo?: string;
  rltPutrecNo?: string;
  rltEntryNo?: string;
  impexpPort?: string;
  dclPlcCus?: string;
  impexpMark?: string;
  supvMode?: string;
  trspMode?: string;
  listStat?: string;
  inputName?: string;
  inputTime?: string;
  rmk?: string;
  param1?: string;
  listItems?: InvtListTypeDto[];
}

