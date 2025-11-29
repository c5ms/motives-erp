import {Dictionary} from "@/framework/util/Dictionary.ts";

const CompanyProfileStatus = Dictionary.fromEnums({
  DRAFT: {name: 'DRAFT', label: '草稿'},
  ENABLED: {name: 'ENABLED', label: '已启用', type: 'success'},
  DISABLED: {name: 'DISABLED', label: '已禁用', type: 'warning'}
});

export default CompanyProfileStatus;

