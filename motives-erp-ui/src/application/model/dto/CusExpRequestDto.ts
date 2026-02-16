import type CompanyVo from "@/application/model/vo/CompanyVo.ts";
import type CusExpRequestGoodDto from "@/application/model/dto/CusExpRequestGoodDto.ts";

export default interface CusExpRequestDto {
  id?: number;
  version?: number;
  no?: string;
  invoiceNos?: string[];
  companyId?: number;
  companyVo?: CompanyVo;
  exchangeRate?: number;
  cusExpDecId?: number;
  status?: string;
  goods?: CusExpRequestGoodDto[];
  createAt?: string;
  updateAt?: string;
}
