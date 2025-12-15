import http from "@/application/common/http.ts";

const devTestApi = {
  randomFulfill(planId: number) {
    return http.post<string>(`devTest.randomFulfill?planId=${planId}`);
  },
  randomSchedule(planId: number) {
    return http.get<string>(`devTest.randomSchedule?planId=${planId}`);
  },
  randomReport(planId: number) {
    return http.get<string>(`devTest.randomReport?planId=${planId}`);
  },
  randomFulfillMrp(executionId: number) {
    return http.get<string>(`devTest.randomFulfillMrp?executionId=${executionId}`);
  },
  randomDeliverySchedule(planId: number) {
    return http.get<string>(`devTest.randomDeliverySchedule?planId=${planId}`);
  },
  randomCreateSalesOrders(count: number = 5) {
    return http.get<string>(`devTest.randomCreateSalesOrders?count=${count}`);
  }
};

export default devTestApi;
