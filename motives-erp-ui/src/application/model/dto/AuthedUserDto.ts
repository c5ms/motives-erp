export interface AuthedUserDto {
  id: number;
  nick: string;
  avatar?: string;
  departmentId?: number;
  departmentName?: string;
  email?: string;
  mobile?: string;
  purchasePositionIds: number[];
  permissions: string[];
  anonymous: boolean;
}
