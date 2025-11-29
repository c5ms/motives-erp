import {Dictionary} from "@/framework/util/Dictionary.ts";

const CompanyProfileStatus = Dictionary.fromEnums({
  DRAFT: {label: '草稿'},
  ENABLED: {label: '已启用', type: 'success'},
  DISABLED: {label: '已禁用', type: 'warning'}
});

export default CompanyProfileStatus;

