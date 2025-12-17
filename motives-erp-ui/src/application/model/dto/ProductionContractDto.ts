import type CompanyProfileVo from "../vo/CompanyProfileVo";
import type SysFileDto from "./SysFileDto";
import type ClauseDto from "@/application/model/dto/ClauseDto.ts";

export interface ProductionContractDto {
  id?: number;
  version?: number;
  no?: string;
  contractFile?: SysFileDto;
  status?: string;
  unitPrice?: number;
  totalAmount?: number;
  companyProfileId?: number;
  companyProfile?: CompanyProfileVo;
  clauseId?: number;
  clause?: ClauseDto;
  clauseContent?: string;
  signingPlace?: string;
}
