import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type ProductionMaterialReturnDto from "@/application/model/dto/ProductionMaterialReturnDto.ts";
import type ProductionMaterialReturnItemDto from "@/application/model/dto/ProductionMaterialReturnItemDto.ts";
import type {ProductionMaterialReturnQuery} from "@/application/model/query/ProductionMaterialReturnQuery.ts";
import type {CreateProductionMaterialReturnCommand} from "@/application/model/command/CreateProductionMaterialReturnCommand.ts";

const productionMaterialReturnApi = {
  query(params: ProductionMaterialReturnQuery, page: PageQuery) {
    return http.get<PageResult<ProductionMaterialReturnDto>>('productionMaterialReturn.query', {...params, ...page});
  },
  getById(id: number) {
    return http.get<ProductionMaterialReturnDto>(`productionMaterialReturn.getById?id=${id}`);
  },
  create(command: CreateProductionMaterialReturnCommand) {
    return http.post<ProductionMaterialReturnDto>('productionMaterialReturn.create', command);
  },
  delete(id: number) {
    return http.post(`productionMaterialReturn.delete?id=${id}`);
  },
  updateItems(id: number, itemDtos: ProductionMaterialReturnItemDto[]) {
    return http.post<ProductionMaterialReturnDto>(`productionMaterialReturn.updateItems?id=${id}`, itemDtos);
  },
  submit(id: number) {
    return http.post<ProductionMaterialReturnDto>(`productionMaterialReturn.submit?id=${id}`);
  },

  revoke(id: number) {
    return http.post<ProductionMaterialReturnDto>(`productionMaterialReturn.revoke?id=${id}`);
  },
};

export default productionMaterialReturnApi;
