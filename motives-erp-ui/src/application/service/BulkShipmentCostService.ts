import type { BulkCostDto } from '@/application/model/dto/BulkCostDto';

export class BulkShipmentCostService {
  static canSchedule(cost: BulkCostDto) {
    return cost?.id != null && cost?.status !== 'COMPLETED';
  }
}
