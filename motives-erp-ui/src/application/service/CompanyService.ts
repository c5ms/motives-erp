import type CompanyDto from "@/application/model/dto/CompanyDto.ts";
import CompanyStatus from "@/application/model/enums/CompanyStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(company: CompanyDto) {
  return allTrue([
    isExisting(company.id),
    isStatusEqual(company.status, CompanyStatus.DRAFT)
  ]);
}

function canEdit(company: CompanyDto) {
  return true;
}

function canSubmit(company: CompanyDto) {
  return allTrue([
    isExisting(company.id),
    isStatusEqual(company.status, CompanyStatus.DRAFT)
  ]);
}

function canEnable(company: CompanyDto) {
  return allTrue([
    isExisting(company.id),
    isStatusEqual(company.status, CompanyStatus.DISABLED)
  ]);
}

function canDisable(company: CompanyDto) {
  return allTrue([
    isExisting(company.id),
    isStatusEqual(company.status, CompanyStatus.ENABLED)
  ]);
}

export default {
  canDelete,
  canEdit,
  canSubmit,
  canEnable,
  canDisable,
};
