import { Permission } from '@/framework/util/Security.ts';

/**
 * 菜单
 */
export default interface Menu {
  name?: string;
  path?: string;
  label?: string;
  openMode?: 'iframe' | 'blank' | 'component';
  url?: string | null;
  icon?: any;
  children?: Array<Menu>;
  component?: any;
  detailPath?: string;
  detailComponent?: any;
  isDeveloping?: boolean;
  permission?: Permission;
  isForbidden?: boolean;
}
