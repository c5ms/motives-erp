import { Permission } from '@/framework/util/Security.ts';

/** 应用内功能权限枚举（与后端 Permission 一致） */
export default {
  BulkOrderMgr: Permission.of('大货订单', 'BulkOrderMgr', '查询'),
};
