import client from '@/framework/util/apiClient.ts';

const partnerRoleApi = {
  save(partnerId: number, partnerType: string, roleIds: number[]) {
    return client.post('partnerRole.save', { partnerId, partnerType, roleIds });
  },

  getByPartner(partnerId: number, partnerType: string) {
    return client.get<number[]>(`partnerRole.getByPartner?partnerId=${partnerId}&partnerType=${partnerType}`);
  },
};

export default partnerRoleApi;
