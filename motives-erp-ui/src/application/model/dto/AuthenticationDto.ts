import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type { UserDetails } from '@/framework/util/Security.ts';

export interface AuthenticationDto {
  user?: AuthedUserDto;
  userDetails?: UserDetails;
}