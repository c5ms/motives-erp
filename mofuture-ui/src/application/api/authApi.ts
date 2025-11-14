import http from "@/application/common/http.ts";
import type {User} from "@/application/api/userApi.ts";

export interface LoginCommand {
  username?: string;
  password?: string;
}

export interface LoginResult {
  ok?: boolean;
}

export interface Subject {
  principal?: any;
  userId?: string;
  nickName?: string;
  authorities?: string[];
  createAt?: string;
  anonymous?: boolean;
}

export interface Authentication {
  subject?: Subject;
  user?: User;
}

class AuthApi {

  login(command: LoginCommand) {
    return http.post<LoginResult>('auth.login', command)
  }

  logout() {
    return http.post('auth.logout')
  }

  current() {
    return http.get<Authentication>('auth.current')
  }
}

export default new AuthApi(); 
