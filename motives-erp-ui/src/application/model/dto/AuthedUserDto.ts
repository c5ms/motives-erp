export interface AuthedUserDto {
  id?: number;
  nick?: string;
  avatar?: string;
  departmentId?: number;
  departmentName?: string;
  email?: string;
  mobile?: string;
  purchasePositionIds?: Array<number>;
  permissions?: Array<string>;
  anonymous?: boolean;
  groupCode?: string;
  groupScope?: Array<string>;
}