import { Permission } from '@/framework/util/Security.ts';

/** 应用内功能权限枚举（与后端 Permissions 一致） */
export default {
  // ========== 基础 ==========
  BulkOrderSubmit: Permission.of('大货订单', 'BulkOrder.submit', '提交'),
};
