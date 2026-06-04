import type { SinosureDto } from '@/application/model/dto/SinosureDto';
import SinosureStatus from '@/application/model/enums/SinosureStatus';

export default class SinosureService {
  static canDelete(sinosure: SinosureDto): boolean {
    return !!sinosure.$action?.delete || sinosure.status === 'DRAFT';
  }

  static canEffective(sinosure: SinosureDto): boolean {
    return !!sinosure.$action?.effective || sinosure.status === 'DRAFT';
  }

  static canRevoke(sinosure: SinosureDto): boolean {
    return !!sinosure.$action?.revoke || sinosure.status === 'EFFECTIVE';
  }
}