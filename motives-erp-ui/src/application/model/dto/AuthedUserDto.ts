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
  deptCode?: string;
  deptScope?: Array<string>;
  collaborator?: boolean;
  partnerId?: number;
  partnerType?: string;
  partnerName?: string;
}