import client from '@/framework/util/apiClient.ts';
import type { LoginResult } from '@/application/model/dto/LoginResult.ts';
import type { DIngLoginSettingDto } from '@/application/model/dto/DIngLoginSettingDto.ts';
import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type { DeptDto } from '@/application/model/dto/DeptDto.ts';

export default {
  loginByDingDing(authCode: string) {
    return client.get<LoginResult>(`auth.loginByDingDing?authCode=${authCode}`);
  },

  loginCollaborator(username: string, password: string) {
    return client.post<LoginResult>(`auth.loginCollaborator?username=${encodeURIComponent(username)}&password=${encodeURIComponent(password)}`);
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

  listDepts() {
    return client.get<DeptDto[]>('auth.listDepts');
  },

  switchDept(deptCode: string) {
    return client.post<DeptDto>(`auth.switchDept?deptCode=${deptCode}`);
  },
};