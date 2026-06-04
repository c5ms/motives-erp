import client from '@/framework/util/apiClient.ts';
import type { SinosureDto, SinosureBulkShipmentDto } from '@/application/model/dto/SinosureDto.ts';
import type { SinosureQuery } from '@/application/model/query/SinosureQuery.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const sinosureApi = {
  query(query: SinosureQuery, page: PageQuery) {
    return client.get<PageResult<SinosureDto>>('sinosure.query', { ...query, ...page });
  },

  getById(id: number) {
    return client.get<SinosureDto>(`sinosure.getById?id=${id}`);
  },

  save(dto: SinosureDto) {
    return client.post<SinosureDto>('sinosure.save', dto);
  },

  delete(id: number) {
    return client.post<void>(`sinosure.delete?id=${id}`);
  },

  effective(id: number) {
    return client.post<SinosureDto>(`sinosure.effective?id=${id}`);
  },

  revoke(id: number) {
    return client.post<SinosureDto>(`sinosure.revoke?id=${id}`);
  },

  listAvailableBulkShipments(id: number) {
    return client.get<SinosureBulkShipmentDto[]>(`sinosure.listAvailableBulkShipments?sinosureId=${id}`);
  },

  linkBulkShipments(id: number, bulkShipmentIds: number[]) {
    return client.post<SinosureDto>(`sinosure.linkBulkShipments?sinosureId=${id}`, bulkShipmentIds);
  },

  unlinkBulkShipments(id: number, bulkShipmentIds: number[]) {
    return client.post<void>(`sinosure.unlinkBulkShipments?sinosureId=${id}`, bulkShipmentIds);
  },

  getLinkedBulkShipments(id: number) {
    return client.get<SinosureBulkShipmentDto[]>(`sinosure.listLinkedBulkShipments?sinosureId=${id}`);
  },

  exportBulkShipments(id: number) {
    return client.download(`sinosure.exportBulkShipments?sinosureId=${id}`);
  },
};

export default sinosureApi;