import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type DeliveryPlanQuery from "@/application/model/query/DeliveryPlanQuery";
import type DeliveryPlanDto from "@/application/model/dto/DeliveryPlanDto";

const deliveryPlanApi = {
  query(params: DeliveryPlanQuery, page: PageQuery) {
    return http.get<PageResult<DeliveryPlanDto>>("deliveryPlan.query", {...params, ...page});
  },
  completeDelivery(planId: number) {
    return http.post(`deliveryPlan.completeDelivery?planId=${planId}`);
  }
};

export default deliveryPlanApi;
