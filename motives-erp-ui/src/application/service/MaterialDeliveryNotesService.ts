import type MaterialDeliveryNotesDto from "@/application/model/dto/MaterialDeliveryNotesDto.ts";
import MaterialDeliveryNotesStatus from "@/application/model/enums/MaterialDeliveryNotesStatus.ts";
import MaterialDeliveryProgress from "@/application/model/enums/MaterialDeliveryProgress.ts";

export default {
  isCancelled(notes: MaterialDeliveryNotesDto) {
    return notes.status === MaterialDeliveryNotesStatus.CANCELLED.name;
  },

  canEdit(notes: MaterialDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === MaterialDeliveryNotesStatus.DRAFT.name;
  },

  canSubmit(notes: MaterialDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === MaterialDeliveryNotesStatus.DRAFT.name;
  },

  canMarkSent(notes: MaterialDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === MaterialDeliveryNotesStatus.EFFECTIVE.name && notes.deliveryProgress === MaterialDeliveryProgress.NOT_SENT.name;
  },

  canMarkReceived(notes: MaterialDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.deliveryProgress === MaterialDeliveryProgress.SENT.name;
  },

  canDelete(notes: MaterialDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.deliveryProgress !== MaterialDeliveryProgress.RECEIVED.name;
  },

  canCancel(notes: MaterialDeliveryNotesDto) {
    return !this.isCancelled(notes) && notes.status === MaterialDeliveryNotesStatus.EFFECTIVE.name && notes.deliveryProgress !== MaterialDeliveryProgress.RECEIVED.name;
  },
};
