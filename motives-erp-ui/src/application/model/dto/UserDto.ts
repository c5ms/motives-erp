export default interface UserDto {
  id?: number;
  version?: number;
  username?: string;
  realName?: string;
  email?: string;
  mobile?: string;
  departmentId?: number;
  enabled?: boolean;
  lastLoginTime?: string;
  roles?: string[];
}

