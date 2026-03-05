import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type {Subject} from "@/framework/util/security.ts";

export interface AuthenticationDto {
  user?: AuthedUserDto;
  subject?: Subject;
}
