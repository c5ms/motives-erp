import client from '@/framework/util/apiClient';
import type { UserSystemGroupDto } from '@/application/model/dto/UserSystemGroupDto';

const userSystemGroupApi = {
  getByUserId(userId: string) {
    return client.get<UserSystemGroupDto>(`userSystemGroup.getByUserId?userId=${userId}`);
  },

  set(dto: UserSystemGroupDto) {
    return client.post<UserSystemGroupDto>('userSystemGroup.set', dto);
  },

  delete(userId: string) {
    return client.post(`userSystemGroup.delete?userId=${userId}`);
  },
};

export default userSystemGroupApi;