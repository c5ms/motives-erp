import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';

export interface AuthenticationDto {
  user?: AuthedUserDto;
  subject?: Subject;
}