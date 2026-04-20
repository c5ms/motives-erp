import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto";
import ShipmentStatus from "@/application/model/enums/ShipmentStatus";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(shipment: BulkShipmentDto) {
  return allTrue([
    isExisting(shipment.id),
    isStatusEqual(shipment.status, ShipmentStatus.DRAFT)
  ]);
}

function canEdit(shipment: BulkShipmentDto) {
  return true;
}

function canEffect(shipment: BulkShipmentDto) {
  return allTrue([
    isExisting(shipment.id),
    isStatusEqual(shipment.status, ShipmentStatus.DRAFT)
  ]);
}

export default {
  canDelete,
  canEdit,
  canEffect,
};
