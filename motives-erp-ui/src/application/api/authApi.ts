import client from "@/framework/util/apiClient.ts";
import type {LoginResult} from "@/application/model/dto/LoginResult.ts";
import type {DIngLoginSettingDto} from "@/application/model/dto/DIngLoginSettingDto.ts";
import type { AuthenticationDto } from "@/application/model/dto/AuthenticationDto"

export default {
  loginByDingDing(authCode: string) {
    return client.get<LoginResult>(`auth.loginByDingDing?authCode=${authCode}`)
  },

  getDingLoginSetting() {
    const redirect= encodeURIComponent(window.location.toString())
    return client.get<DIngLoginSettingDto>(`auth.getDingLoginSetting?redirect=${redirect}`)
  },

  logout() {
    return client.post('auth.logout')
  },

  current() {
    return client.get<AuthenticationDto>('auth.current')
  },
}
