import type CompanyProfileVo from "../vo/CompanyProfileVo";
import type SysFileDto from "./SysFileDto";
import type ClauseVo from "../vo/ClauseVo";
import type FactoryVo from "../vo/FactoryVo";
import type {ProductionContractItemDto} from "./ProductionContractItemDto";

export interface ProductionContractDto {
  id?: number;
  version?: number;
  no?: string;
  factoryId?: number;
  factory?: FactoryVo;
  contractFileId?: number;
  contractFile?: SysFileDto;
  status?: string;
  totalAmount?: number;
  companyProfileId?: number;
  companyProfile?: CompanyProfileVo;
  clauseId?: number;
  clause?: ClauseVo;
  clauseContent?: string;
  signingPlace?: string;
  items?: ProductionContractItemDto[];
}
