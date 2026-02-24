import {reactive} from "vue";
import authApi from "@/application/api/authApi.ts";
import type {Subject} from "@/application/model/dto/Subject";
import {AbstractStore} from "@/application/store/AbstractStore.ts";
import type {AuthedUserDto} from "@/application/model/dto/AuthedUserDto.ts";

const anonymous: Subject = {
  principal: null,
  userId: '',
  nickName: '匿名用户',
  authorities: [],
  anonymous: true,
  createAt: '',
}

export class AuthStore extends AbstractStore {
  private subject: Subject = anonymous;
  private user?: AuthedUserDto;

  public hasPermission(permission: string) {
    return this.subject.authorities?.includes(permission);
  }

  public hasNoPermission(permission: string) {
    return !this.hasPermission(permission);
  }

  get displayName() {
    return this.user?.nick;
  }
  get displayAvatar() {
    return this.user?.avatar;
  }


  get displayDeptName() {
    return this.user?.departmentName || '未知部门';
  }

  get userId(): number | null {
    return this.user?.id!;
  }

  get isAnonymous() {
    return this.subject.anonymous;
  }

  async load() {
    try {
      this.startLoading()
      const auth = await authApi.current();
      this.subject = auth.subject!;
      this.user = auth.user;
    } finally {
      this.finishLoading()
    }
  }

  async loginByDingDing(code: string) {
    try {
      this.startLoading()
      return await authApi.loginByDingDing(code)
    } finally {
      this.finishLoading()
    }
  }

  async logout() {
    try {
      this.startLoading()
      await authApi.logout();
      this.subject = anonymous;
      this.user = undefined;
    } finally {
      this.finishLoading()
    }
  }

}

let authentication = reactive(new AuthStore()) as AuthStore

export function useAuthentication() {
  return authentication
}
