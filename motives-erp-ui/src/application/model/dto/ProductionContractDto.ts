import type CompanyProfileVo from "../vo/CompanyProfileVo";
import type SysFileDto from "./SysFileDto";
import type ClauseVo from "../vo/ClauseVo";
import type FactoryVo from "../vo/FactoryVo";
import type ProductionContractItemDto from "./ProductionContractItemDto";

export default interface ProductionContractDto {
  id?: number;
  version?: number;
  no?: string;
  factoryId?: number;
  factory?: FactoryVo;
  contractFileId?: number;
  contractFile?: SysFileDto;
  status?: string;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  extraAmount?: number;
  productAmount?: number;
  companyProfileId?: number;
  companyProfile?: CompanyProfileVo;
  clauseId?: number;
  clause?: ClauseVo;
  clauseContent?: string;
  signingPlace?: string;
  signingDate?: string;
  taxRate?: number;
  paymentMethod?: string;
  receivingFactoryId?: number;
  receivingFactory?: FactoryVo;
  paymentCurrency?: string;
  paymentTerm?: string;
  totalQuantity?: number;
  items?: ProductionContractItemDto[];
  createAt?: string;
  updateAt?: string;
}
