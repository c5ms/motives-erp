/**
 * 完成状态枚举类型
 */
export type IsCompletedType = 'PENDING' | 'ONGOING' | 'COMPLETED';

/**
 * 完成状态枚举常量
 */
export const IsCompletedType = {
  PENDING: 'PENDING' as const,
  ONGOING: 'ONGOING' as const,  
  COMPLETED: 'COMPLETED' as const
} as const;

/**
 * 状态项接口
 */
export interface StatusItem {
  name: string;
  label: string;
  type?: 'success' | 'warning' | 'info' | 'danger';
}

/**
 * 业务状态标签映射接口
 */
export interface BusinessStatusLabels {
  PENDING: StatusItem;
  ONGOING: StatusItem;
  COMPLETED: StatusItem;
}