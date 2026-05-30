import client from '@/framework/util/apiClient.ts';
import type { LoginResult } from '@/application/model/dto/LoginResult.ts';
import type { DIngLoginSettingDto } from '@/application/model/dto/DIngLoginSettingDto.ts';
import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type { SystemGroupDto } from '@/application/model/dto/SystemGroupDto.ts';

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

  listSystemGroups() {
    return client.get<SystemGroupDto[]>('auth.listSystemGroups');
  },

  switchSystemGroup(systemGroupCode: string) {
    return client.post<SystemGroupDto>(`auth.switchSystemGroup?systemGroupCode=${systemGroupCode}`);
  },
};
