import http from "@/application/common/http.ts";

const devTestApi = {
  randomFulfill(planId: string) {
    return http.post<string>(`devTest.randomFulfill?planId=${planId}`);
  },
  randomSchedule(planId: string) {
    return http.get<string>(`devTest.randomSchedule?planId=${planId}`);
  },
  randomReport(planId: string) {
    return http.get<string>(`devTest.randomReport?planId=${planId}`);
  },
  randomDeliverySchedule(planId: string) {
    return http.get<string>(`devTest.randomDeliverySchedule?planId=${planId}`);
  },
  randomCreateSalesOrders(count: number = 5) {
    return http.get<string>(`devTest.randomCreateSalesOrders?count=${count}`);
  }
};

export default devTestApi;
