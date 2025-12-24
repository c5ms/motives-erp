import type PurchaseDeliveryNotesDto from "@/application/model/dto/PurchaseDeliveryNotesDto.ts";
import PurchaseDeliveryNotesStatus from "@/application/model/enums/PurchaseDeliveryNotesStatus.ts";
import PurchaseDeliveryProgress from "@/application/model/enums/PurchaseDeliveryProgress.ts";

export default {
  isCancelled(notes: PurchaseDeliveryNotesDto) {
    return notes.status === PurchaseDeliveryNotesStatus.CANCELLED.name;
  },

  canEdit(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === PurchaseDeliveryNotesStatus.DRAFT.name;
  },

  canSubmit(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === PurchaseDeliveryNotesStatus.DRAFT.name;
  },

  canMarkSent(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === PurchaseDeliveryNotesStatus.EFFECTIVE.name && notes.deliveryProgress === PurchaseDeliveryProgress.NOT_SENT.name;
  },

  canMarkReceived(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.deliveryProgress === PurchaseDeliveryProgress.SENT.name;
  },

  canDelete(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.deliveryProgress !== PurchaseDeliveryProgress.RECEIVED.name;
  },

  canCancel(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === PurchaseDeliveryNotesStatus.EFFECTIVE.name && notes.deliveryProgress !== PurchaseDeliveryProgress.RECEIVED.name;
  },
};

