import type CompanyProfileVo from "../vo/CompanyProfileVo";
import type SysFileDto from "./SysFileDto";
import type ClauseVo from "../vo/ClauseVo";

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
  clause?: ClauseVo;
  clauseContent?: string;
  signingPlace?: string;
}
