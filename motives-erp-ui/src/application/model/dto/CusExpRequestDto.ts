import type CompanyProfileVo from "@/application/model/vo/CompanyProfileVo.ts";
import type CusExpRequestGoodDto from "@/application/model/dto/CusExpRequestGoodDto.ts";

export default interface CusExpRequestDto {
  id?: number;
  version?: number;
  no?: string;
  invoiceNos?: string[];
  companyProfileId?: number;
  companyProfileVo?: CompanyProfileVo;
  exchangeRate?: number;
  cusExpDecId?: number;
  status?: string;
  goods?: CusExpRequestGoodDto[];
  createAt?: string;
  updateAt?: string;
}
