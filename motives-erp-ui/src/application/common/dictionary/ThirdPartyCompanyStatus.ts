import {Dictionary} from "@/framework/util/Dictionary.ts";

const ThirdPartyCompanyStatus = Dictionary.fromEntries([
  {code: 'DRAFT', label: '草稿'},
  {code: 'ENABLED', label: '已启用'},
  {code: 'DISABLED', label: '已禁用'}
]);

export default ThirdPartyCompanyStatus;

