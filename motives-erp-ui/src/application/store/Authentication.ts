import {reactive} from "vue";
import authApi from "@/application/api/authApi.ts";
import type {LoginCommand} from "@/application/model/command/LoginCommand";
import type {Subject} from "@/application/model/dto/Subject";
import {AbstractStore} from "@/application/store/AbstractStore.ts";

const anonymous: Subject = {
  principal: null,
  userId: '',
  nickName: '匿名用户',
  authorities: [],
  anonymous: true,
  createAt: '',
}

export class AuthenticationStore extends AbstractStore {
  private subject: Subject = anonymous;
  private user?: any;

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

export default reactive(new AuthenticationStore()) as AuthenticationStore
