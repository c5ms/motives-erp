import client from '@/framework/util/apiClient.ts';
import type { ProductionMaterialReturnDto } from '@/application/model/dto/ProductionMaterialReturnDto';
import type { MaterialConsumptionDto } from '@/application/model/dto/MaterialConsumptionDto';
import type { ProductionMaterialReturnQuery } from '@/application/model/query/ProductionMaterialReturnQuery.ts';
import type { CreateProductionMaterialReturnCommand } from '@/application/model/command/CreateProductionMaterialReturnCommand.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const productionMaterialReturnApi = {
  query(params: ProductionMaterialReturnQuery, page: PageQuery) {
    return client.get<PageResult<ProductionMaterialReturnDto>>('productionMaterialReturn.query', { ...params, ...page });
  },
  getById(id: number) {
    return client.get<ProductionMaterialReturnDto>(`productionMaterialReturn.getById?id=${id}`);
  },
  getLines(returnId: number) {
    return client.get<MaterialConsumptionDto[]>(`productionMaterialReturn.getLines?returnId=${returnId}`);
  },
  create(command: CreateProductionMaterialReturnCommand) {
    return client.post<ProductionMaterialReturnDto>('productionMaterialReturn.create', command);
  },
  delete(id: number) {
    return client.post(`productionMaterialReturn.delete?id=${id}`);
  },
  addShipments(returnId: number, shipmentIds: number[]) {
    return client.post('productionMaterialReturn.addShipments', { returnId, shipmentIds });
  },
  removeShipment(returnId: number, shipmentId: number) {
    return client.post(`productionMaterialReturn.removeShipment?returnId=${returnId}&shipmentId=${shipmentId}`);
  },
  generateLines(returnId: number) {
    return client.post<MaterialConsumptionDto[]>(`productionMaterialReturn.generateLines?returnId=${returnId}`);
  },
  updateItems(id: number, lineDtos: MaterialConsumptionDto[]) {
    return client.post<ProductionMaterialReturnDto>(`productionMaterialReturn.updateItems?id=${id}`, lineDtos);
  },
  submit(id: number) {
    return client.post<ProductionMaterialReturnDto>(`productionMaterialReturn.submit?id=${id}`);
  },
  revoke(id: number) {
    return client.post<ProductionMaterialReturnDto>(`productionMaterialReturn.revoke?id=${id}`);
  },
  listAvailableShipments(factoryId: number) {
    return client.get<any[]>(`productionMaterialReturn.listAvailableShipments?factoryId=${factoryId}`);
  },
  getLinkedShipments(returnId: number) {
    return client.get<any[]>(`productionMaterialReturn.getLinkedShipments?returnId=${returnId}`);
  },
};

export default productionMaterialReturnApi;
