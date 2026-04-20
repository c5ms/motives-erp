import type { StockCollateOrderDto } from '@/application/model/dto/StockCollateOrderDto';
import { isExisting } from '@/framework/util/Checks.ts';
import StockCollateOrderStatus from '@/application/model/enums/StockCollateOrderStatus.ts';

function canDelete(order: StockCollateOrderDto) {
  if (!isExisting(order.id)) return false;
  return order.status === StockCollateOrderStatus.DRAFT.name;
}

function canSubmit(order: StockCollateOrderDto) {
  if (!isExisting(order.id)) return false;
  return order.status === StockCollateOrderStatus.DRAFT.name;
}

function canComplete(order: StockCollateOrderDto) {
  if (!isExisting(order.id)) return false;
  return order.status === StockCollateOrderStatus.ONGOING.name;
}

function canEdit(order: StockCollateOrderDto) {
  if (!isExisting(order.id)) return false;
  return order.status === StockCollateOrderStatus.DRAFT.name || order.status === StockCollateOrderStatus.REFUSE.name;
}

function shouldShowCompleted(order: StockCollateOrderDto) {
  return order.status === StockCollateOrderStatus.ONGOING.name;
}

export default {
  canDelete,
  canSubmit,
  canComplete,
  canEdit,
  shouldShowCompleted,
};
