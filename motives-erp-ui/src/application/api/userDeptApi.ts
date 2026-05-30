import client from '@/framework/util/apiClient';
import type { UserDeptDto } from '@/application/model/dto/UserDeptDto';

const userDeptApi = {
  getByUserId(userId: string) {
    return client.get<UserDeptDto>(`userDept.getByUserId?userId=${userId}`);
  },

  set(dto: UserDeptDto) {
    return client.post<UserDeptDto>('userDept.set', dto);
  },

  delete(userId: string) {
    return client.post(`userDept.delete?userId=${userId}`);
  },
};

export default userDeptApi;