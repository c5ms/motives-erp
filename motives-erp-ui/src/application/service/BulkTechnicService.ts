import BulkTechnicStatus from '@/application/model/enums/BulkTechnicStatus.ts';
import type { BulkTechnicDto } from '@/application/model/dto/BulkTechnicDto';

class BulkTechnicService {
  canEdit(bulkTechnic: BulkTechnicDto): boolean {
    return bulkTechnic.status === BulkTechnicStatus.DRAFT.name;
  }

  canDelete(bulkTechnic: BulkTechnicDto): boolean {
    return bulkTechnic.status === BulkTechnicStatus.DRAFT.name;
  }

  canSubmit(bulkTechnic: BulkTechnicDto): boolean {
    return bulkTechnic.status === BulkTechnicStatus.DRAFT.name;
  }
}

export default new BulkTechnicService();
