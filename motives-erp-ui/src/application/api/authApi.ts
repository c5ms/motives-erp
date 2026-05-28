import client from '@/framework/util/apiClient.ts';
import type { LoginResult } from '@/application/model/dto/LoginResult.ts';
import type { DIngLoginSettingDto } from '@/application/model/dto/DIngLoginSettingDto.ts';
import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type { DeptInfoVo } from '@/application/model/vo/DeptInfoVo.ts';

export default {
  loginByDingDing(authCode: string) {
    return client.get<LoginResult>(`auth.loginByDingDing?authCode=${authCode}`);
  },

  getDingLoginSetting() {
    const redirect = encodeURIComponent(window.location.toString());
    return client.get<DIngLoginSettingDto>(`auth.getDingLoginSetting?redirect=${redirect}`);
  },

  logout() {
    return client.post('auth.logout');
  },

  current() {
    return client.get<AuthedUserDto>('auth.current');
  },

  getAccessibleDeptList() {
    return client.get<DeptInfoVo[]>('auth.getAccessibleDeptList');
  },

  switchIdentity(deptId: number) {
    return client.post<DeptInfoVo>(`auth.switchIdentity?deptId=${deptId}`);
  },

  getCurrentDept(currentDeptId?: number) {
    const url = currentDeptId ? `auth.getCurrentDept?currentDeptId=${currentDeptId}` : 'auth.getCurrentDept';
    return client.get<DeptInfoVo>(url);
  },
};
