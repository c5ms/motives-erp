import client from '@/framework/util/apiClient.ts';
import type { LoginResult } from '@/application/model/dto/LoginResult.ts';
import type { DIngLoginSettingDto } from '@/application/model/dto/DIngLoginSettingDto.ts';
import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type { GroupDto } from '@/application/model/dto/GroupDto.ts';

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

  listGroups() {
    return client.get<GroupDto[]>('auth.listGroups');
  },

  switchGroup(groupCode: string) {
    return client.post<GroupDto>(`auth.switchGroup?groupCode=${groupCode}`);
  },
};