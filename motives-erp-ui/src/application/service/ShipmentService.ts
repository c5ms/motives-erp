import type { BulkCostDto } from '@/application/model/dto/BulkCostDto.ts';
import ShipmentStatus from '@/application/model/enums/ShipmentStatus';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canDelete(shipment: BulkCostDto) {
  return allTrue([isExisting(shipment.id), isStatusEqual(shipment.status, ShipmentStatus.DRAFT)]);
}

function canEdit(shipment: BulkCostDto) {
  return true;
}

function canEffect(shipment: BulkCostDto) {
  return allTrue([isExisting(shipment.id), isStatusEqual(shipment.status, ShipmentStatus.DRAFT)]);
}

export default {
  canDelete,
  canEdit,
  canEffect,
};
