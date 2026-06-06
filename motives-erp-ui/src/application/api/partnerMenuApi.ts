import client from '@/framework/util/apiClient.ts';

const partnerMenuApi = {
  save(partnerId: number, partnerType: string, menuIds: number[]) {
    return client.post('partnerMenu.save', { partnerId, partnerType, menuIds });
  },

  getByPartner(partnerId: number, partnerType: string) {
    return client.get<number[]>(`partnerMenu.getByPartner?partnerId=${partnerId}&partnerType=${partnerType}`);
  },
};

export default partnerMenuApi;
