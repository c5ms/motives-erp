import { reactive } from 'vue';
import authApi from '@/application/api/authApi.ts';
import { AbstractStore } from '@/application/store/AbstractStore.ts';
import type { AuthedUserDto } from '@/application/model/dto/AuthedUserDto.ts';
import type { DeptInfoVo } from '@/application/model/vo/DeptInfoVo.ts';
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
  public currentDeptId: number | null = null;
  public accessibleDeptList: DeptInfoVo[] = [];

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

  get displayDeptName() {
    const currentDept = this.accessibleDeptList.find(d => d.deptId === this.currentDeptId);
    return currentDept?.deptName || '未知部门';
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
      await this.loadAccessibleDeptList();
      this.loadCurrentDeptIdFromStorage();
    } finally {
      this.finishLoading();
    }
  }

  async loadAccessibleDeptList() {
    try {
      this.accessibleDeptList = await authApi.getAccessibleDeptList();
    } catch (e) {
      this.accessibleDeptList = [];
    }
  }

  loadCurrentDeptIdFromStorage() {
    const storedDeptId = localStorage.getItem('currentDeptId');
    if (storedDeptId) {
      const deptId = parseInt(storedDeptId);
      if (this.accessibleDeptList.some(d => d.deptId === deptId)) {
        this.currentDeptId = deptId;
      } else {
        this.currentDeptId = this.accessibleDeptList.length > 0 ? this.accessibleDeptList[0].deptId : null;
      }
    } else {
      this.currentDeptId = this.accessibleDeptList.length > 0 ? this.accessibleDeptList[0].deptId : null;
    }
  }

  async switchIdentity(deptId: number) {
    try {
      this.startLoading();
      await authApi.switchIdentity(deptId);
      this.currentDeptId = deptId;
      localStorage.setItem('currentDeptId', deptId.toString());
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
      this.currentDeptId = null;
      this.accessibleDeptList = [];
      localStorage.removeItem('currentDeptId');
    } finally {
      this.finishLoading();
    }
  }
}

const authentication = reactive(new AuthStore()) as AuthStore;

export function useAuthentication() {
  return authentication;
}
