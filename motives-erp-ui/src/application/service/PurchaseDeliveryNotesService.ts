import type PurchaseDeliveryNotesDto from "@/application/model/dto/PurchaseDeliveryNotesDto.ts";
import MaterialDeliveryNotesStatus from "@/application/model/enums/MaterialDeliveryNotesStatus.ts";
import MaterialDeliveryProgress from "@/application/model/enums/MaterialDeliveryProgress.ts";

export default {
  isCancelled(notes: PurchaseDeliveryNotesDto) {
    return notes.status === MaterialDeliveryNotesStatus.CANCELLED.name;
  },

  canEdit(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === MaterialDeliveryNotesStatus.DRAFT.name;
  },

  canSubmit(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === MaterialDeliveryNotesStatus.DRAFT.name;
  },

  canMarkSent(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === MaterialDeliveryNotesStatus.EFFECTIVE.name && notes.deliveryProgress === MaterialDeliveryProgress.NOT_SENT.name;
  },

  canMarkReceived(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.deliveryProgress === MaterialDeliveryProgress.SENT.name;
  },

  canDelete(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.deliveryProgress !== MaterialDeliveryProgress.RECEIVED.name;
  },

  canCancel(notes: PurchaseDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === MaterialDeliveryNotesStatus.EFFECTIVE.name && notes.deliveryProgress !== MaterialDeliveryProgress.RECEIVED.name;
  },
};

