import type Subject from "./Subject";
import type UserDto from "./UserDto";

export default interface AuthenticationDto {
  subject?: Subject;
  user?: UserDto;
}

