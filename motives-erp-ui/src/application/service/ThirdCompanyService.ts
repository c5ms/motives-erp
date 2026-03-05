import type { ThirdCompanyDto } from "@/application/model/dto/ThirdCompanyDto"
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(thirdCompany: ThirdCompanyDto) {
  return allTrue([
    isExisting(thirdCompany.id),
    isStatusEqual(thirdCompany.status, PartnerStatus.DRAFT)
  ]);
}

function canEdit(thirdCompany: ThirdCompanyDto) {
  return true;
}

function canDisable(thirdCompany: ThirdCompanyDto) {
  return allTrue([
    isExisting(thirdCompany.id),
    isStatusEqual(thirdCompany.status, PartnerStatus.ENABLED)
  ]);
}

function canEnable(thirdCompany: ThirdCompanyDto) {
  return allTrue([
    isExisting(thirdCompany.id),
    isStatusEqual(thirdCompany.status, PartnerStatus.DISABLED)
  ]);
}

function canSubmit(thirdCompany: ThirdCompanyDto) {
  return allTrue([
    isExisting(thirdCompany.id),
    isStatusEqual(thirdCompany.status, PartnerStatus.DRAFT)
  ]);
}

export default {
  canDelete,
  canEdit,
  canDisable,
  canEnable,
  canSubmit,
};
