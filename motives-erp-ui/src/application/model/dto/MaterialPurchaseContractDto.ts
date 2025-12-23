import type CompanyProfileVo from "../vo/CompanyProfileVo";
import type SysFileDto from "./SysFileDto";
import type ClauseVo from "../vo/ClauseVo";

export default interface MaterialPurchaseContractDto {
  id?: number;
  version?: number;
  no?: string;
  contractFile?: SysFileDto;
  status?: string;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  companyProfileId?: number;
  companyProfile?: CompanyProfileVo;
  clauseId?: number;
  clause?: ClauseVo;
  clauseContent?: string;
  signingPlace?: string;
  customContractNo?: string;
  paymentMethod?: string;
}

