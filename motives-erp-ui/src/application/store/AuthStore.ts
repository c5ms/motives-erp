import { reactive } from 'vue';
import authApi from '@/application/api/authApi.ts';
import { AbstractStore } from '@/application/store/AbstractStore.ts';
import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type { SystemGroupInfoVo } from '@/application/model/vo/SystemGroupInfoVo.ts';
import { Permission } from '@/framework/util/Security.ts';

const anonymousUser: AuthedUserDto = {
  id: -1,
  nick: '匿名用户',
  purchasePositionIds: [],
  permissions: ['ROLE_anonymous'],
  anonymous: true,
};

export class AuthStore extends AbstractStore {
  public user: AuthedUserDto = anonymousUser;
  public deptCode: string | null = null;
  public deptScope: string[] = [];
  public accessibleSystemGroupList: SystemGroupInfoVo[] = [];

  public hasPermission(permission: Permission) {
    return this.user.permissions?.includes(permission.code) ?? false;
  }

  public hasNoPermission(permission: Permission) {
    return !this.hasPermission(permission);
  }

  get displayName() {
    return this.user.nick;
  }

  get displayAvatar() {
    return this.user.avatar;
  }

  get displaySystemGroupName() {
    const currentGroup = this.accessibleSystemGroupList.find(g => g.code === this.deptCode);
    return currentGroup?.name || '未知组织';
  }

  get userId(): number | null {
    return this.user.id ?? null;
  }

  get isAnonymous() {
    return this.user.anonymous;
  }

  async load() {
    try {
      this.startLoading();
      this.user = await authApi.current();
      await this.loadAccessibleSystemGroupList();
      this.initDeptCode();
    } finally {
      this.finishLoading();
    }
  }

  initDeptCode() {
    const storedDeptCode = localStorage.getItem('deptCode');
    const backendDeptCode = this.user.deptCode ?? null;

    this.deptScope = this.user.deptScope ?? [];

    if (backendDeptCode && this.deptScope.includes(backendDeptCode)) {
      this.deptCode = backendDeptCode;
      localStorage.setItem('deptCode', backendDeptCode);
    } else if (storedDeptCode && this.deptScope.includes(storedDeptCode)) {
      this.deptCode = storedDeptCode;
    } else {
      this.deptCode = this.deptScope.length > 0 ? this.deptScope[0] : null;
      if (this.deptCode !== null) {
        localStorage.setItem('deptCode', this.deptCode);
      }
    }
  }

  async loadAccessibleSystemGroupList() {
    try {
      this.accessibleSystemGroupList = await authApi.getAccessibleSystemGroupList();
    } catch (e) {
      this.accessibleSystemGroupList = [];
    }
  }

  async switchIdentity(deptCode: string) {
    try {
      this.startLoading();
      await authApi.switchIdentity(deptCode);
      this.deptCode = deptCode;
      localStorage.setItem('deptCode', deptCode);
    } finally {
      this.finishLoading();
    }
  }

  async loginByDingDing(code: string) {
    try {
      this.startLoading();
      return await authApi.loginByDingDing(code);
    } finally {
      this.finishLoading();
    }
  }

  async logout() {
    try {
      this.startLoading();
      await authApi.logout();
      this.user = anonymousUser;
      this.deptCode = null;
      this.deptScope = [];
      this.accessibleSystemGroupList = [];
      localStorage.removeItem('deptCode');
    } finally {
      this.finishLoading();
    }
  }
}

const authentication = reactive(new AuthStore()) as AuthStore;

export function useAuthentication() {
  return authentication;
}
