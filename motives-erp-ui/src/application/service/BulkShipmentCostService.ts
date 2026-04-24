import type { BulkShipmentCostDto } from '@/application/model/dto/BulkShipmentCostDto';

export class BulkShipmentCostService {
  static canSchedule(cost: BulkShipmentCostDto) {
    return cost?.id != null && cost?.status !== 'COMPLETED';
  }
}
