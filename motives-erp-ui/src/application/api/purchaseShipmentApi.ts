import http from "@/application/common/http.ts";
import type {PurchaseShipmentDto} from "@/application/model/dto/PurchaseShipmentDto";

const purchaseShipmentApi = {
  listByContractId(contractId: number) {
    return http.get<PurchaseShipmentDto[]>(`purchaseShipment.listByContractId?contractId=${contractId}`)
  },

  getById(id: number) {
    return http.get<PurchaseShipmentDto>(`purchaseShipment.getById?id=${id}`)
  },

  save(dto: PurchaseShipmentDto) {
    return http.post<PurchaseShipmentDto>('purchaseShipment.save', dto)
  },

  delete(id: number) {
    return http.post(`purchaseShipment.delete?id=${id}`)
  },
};

export default purchaseShipmentApi;

