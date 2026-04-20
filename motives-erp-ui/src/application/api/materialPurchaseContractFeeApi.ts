import client from '@/framework/util/apiClient.ts';
import type { MaterialPurchaseContractFeeDto } from '@/application/model/dto/MaterialPurchaseContractFeeDto';

const materialPurchaseContractFeeApi = {
  list(contractId: number) {
    return client.get<MaterialPurchaseContractFeeDto[]>('MaterialPurchaseContract.listContractFees', { contractId });
  },

  save(contractId: number, dto: MaterialPurchaseContractFeeDto) {
    return client.post<MaterialPurchaseContractFeeDto>(`MaterialPurchaseContract.saveContractFee?contractId=${contractId}`, dto);
  },

  delete(contractId: number, feeId: number) {
    return client.post(`MaterialPurchaseContract.deleteContractFee?contractId=${contractId}&feeId=${feeId}`);
  },
};

export default materialPurchaseContractFeeApi;
