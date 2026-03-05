import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type {Subject} from "@/framework/util/Permission.ts";

export interface AuthenticationDto {
  user?: AuthedUserDto;
  subject?: Subject;
}
