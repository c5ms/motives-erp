import TechnicManualStatus from "@/application/model/enums/TechnicManualStatus.ts";
import type TechnicManualDto from "@/application/model/dto/TechnicManualDto.ts";

class TechnicManualService {
  canEdit(technicManual: TechnicManualDto): boolean {
    return technicManual.status === TechnicManualStatus.DRAFT.name;
  }

  canDelete(technicManual: TechnicManualDto): boolean {
    return technicManual.status === TechnicManualStatus.DRAFT.name;
  }

  canSubmit(technicManual: TechnicManualDto): boolean {
    return technicManual.status === TechnicManualStatus.DRAFT.name;
  }
}

export default new TechnicManualService();