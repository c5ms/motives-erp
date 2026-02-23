import type Subject from "./Subject";
import type { UserDto } from "./UserDto";

export interface AuthenticationDto {
  subject?: Subject;
  user?: UserDto;
}

