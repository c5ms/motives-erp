import {Permission} from "@/framework/util/Permission.ts";

/** 应用内功能权限枚举（与后端 Permission 一致） */
export default  {
  ADMIN: Permission.of("ADMIN", "系统管理员"),
  MGMT: Permission.of("MGMT", "经营决策"),
  DEV: Permission.of("DEV", "开发跟单"),
  BULK: Permission.of("BULK", "大货跟单"),
  TECH: Permission.of("TECH", "技术工艺"),
  SOURCING: Permission.of("SOURCING", "资源开发"),
  PURCH: Permission.of("PURCH", "采购专员"),
  PROD: Permission.of("PROD", "生产跟单"),
  QC: Permission.of("QC", "质量管理"),
  WH: Permission.of("WH", "仓储管理"),
  SHIP: Permission.of("SHIP", "船务调度"),
  DOCS: Permission.of("DOCS", "单证报关"),
  FIN: Permission.of("FIN", "财务结算"),
};
