import http from "@/application/common/http.ts";
import type {LoginResult} from "@/application/model/dto/LoginResult.ts";
import type {DIngLoginSettingDto} from "@/application/model/dto/DIngLoginSettingDto.ts";
import type { AuthenticationDto } from "@/application/model/dto/AuthenticationDto"

export default {
  loginByDingDing(authCode: string) {
    return http.get<LoginResult>(`auth.loginByDingDing?authCode=${authCode}`)
  },

  getDingLoginSetting() {
    const redirect= encodeURIComponent(window.location.toString())
    return http.get<DIngLoginSettingDto>(`auth.getDingLoginSetting?redirect=${redirect}`)
  },

  logout() {
    return http.post('auth.logout')
  },

  current() {
    return http.get<AuthenticationDto>('auth.current')
  },
}
