import http from "@/application/common/http.ts";
import type {LoginCommand} from "@/application/model/command/LoginCommand";
import type {LoginResult} from "@/application/model/dto/LoginResult";
import type {AuthenticationDto} from "@/application/model/dto/AuthenticationDto";
import type {UserDto} from "@/application/model/dto/UserDto";

const authApi = {
  login(command: LoginCommand) {
    return http.post<LoginResult>('auth.login', command)
  },

  logout() {
    return http.post('auth.logout')
  },

  current() {
    return http.get<AuthenticationDto>('auth.current')
  }
};

export default authApi; 
