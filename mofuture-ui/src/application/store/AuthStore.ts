import {reactive} from "vue";
import authApi, {type LoginCommand, type Subject} from "@/application/api/authApi.ts";
import {AbstractStore} from "@/application/store/AbstractStore.ts";
import type {User} from "@/application/api/userApi.ts";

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
  private user?: User;

  public hasPermission(permission: string) {
    return this.subject.authorities?.includes(permission);
  }

  public hasNoPermission(permission: string) {
    return !this.hasPermission(permission);
  }

  get displayName() {
    return this.subject?.nickName;
  }

  get displayDeptName() {
    return this.user?.departmentId || '未知部门';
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

  async login(command: LoginCommand) {
    try {
      this.startLoading()
      return await authApi.login(command)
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
