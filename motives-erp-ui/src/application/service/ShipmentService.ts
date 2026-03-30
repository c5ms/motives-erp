import type { ShipmentDto } from "@/application/model/dto/ShipmentDto";
import ShipmentStatus from "@/application/model/enums/ShipmentStatus";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(shipment: ShipmentDto) {
  return allTrue([
    isExisting(shipment.id),
    isStatusEqual(shipment.status, ShipmentStatus.DRAFT)
  ]);
}

function canEdit(shipment: ShipmentDto) {
  return true;
}

function canEffect(shipment: ShipmentDto) {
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
