import client from '@/framework/util/apiClient.ts';
import type { LoginResult } from '@/application/model/dto/LoginResult.ts';
import type { DIngLoginSettingDto } from '@/application/model/dto/DIngLoginSettingDto.ts';
import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type { SystemGroupInfoVo } from '@/application/model/vo/SystemGroupInfoVo.ts';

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

  getAccessibleSystemGroupList() {
    return client.get<SystemGroupInfoVo[]>('auth.getAccessibleSystemGroupList');
  },

  switchIdentity(deptCode: string) {
    return client.post<SystemGroupInfoVo>(`auth.switchIdentity?deptCode=${deptCode}`);
  },

  getCurrentSystemGroup(deptCode?: string) {
    const url = deptCode ? `auth.getCurrentSystemGroup?deptCode=${deptCode}` : 'auth.getCurrentSystemGroup';
    return client.get<SystemGroupInfoVo>(url);
  },
};
