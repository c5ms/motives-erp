import {Dictionary} from "@/framework/util/Dictionary.ts";

const CompanyProfileStatus = Dictionary.fromEntries([
  {code: 'DRAFT', label: '草稿'},
  {code: 'ENABLED', label: '已启用', type: 'success'},
  {code: 'DISABLED', label: '已禁用',type:'warning'}
]);

export default CompanyProfileStatus;

