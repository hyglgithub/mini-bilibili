/**
 * BiLike 管理端 API 客户端：统一通过 /api/admin/** 代理到 admin 模块（8080）。
 */
import { ApiError, api } from '@/lib/api/bilike';

export const ADMIN_DENIED_EVENT = 'bilike-admin-denied';

export interface AdminStats {
  users: number;
  videos: number;
  comments: number;
  collections: number;
}

export interface AdminPage<T> {
  items: T[];
  counts: number;
  page: number;
  pageSize: number;
}

export interface AdminVideo {
  id: number;
  title: string;
  coverImage: string;
  statusId: number;
  sectionName: string;
  typeName: string;
  userNickName: string;
  viewCount: number;
  likes: string;
  coins: string;
  collections: string;
  shares: string;
  createTime: string;
}

export interface AdminComment {
  id: number;
  videoId: number;
  videoTitle: string;
  userId: number;
  userNickName: string;
  content: string;
  likes: number;
  delFlag: number;
  createTime: string;
}

export interface AdminUser {
  id: number;
  userName: string;
  nickName: string;
  status: string;
  email: string;
  phoneNumber: string;
  userType: string;
  createTime: string;
  roleIds: number[];
  roleNames: string[];
}

export interface AdminRole {
  id: number;
  name: string;
  roleKey: string;
  status: string;
  remark: string;
  menuCount: number;
  createTime: string;
}

export interface AdminMenu {
  id: number;
  menuName: string;
  path: string;
  component: string;
  visible: string;
  status: string;
  perms: string;
  icon: string;
  remark: string;
  createTime: string;
}

export interface AdminRoleInput {
  name: string;
  roleKey: string;
  status: string;
  remark?: string;
}

export interface AdminMenuInput {
  menuName: string;
  path?: string;
  component?: string;
  visible: string;
  status: string;
  perms?: string;
  icon?: string;
  remark?: string;
}

export interface AdminUserCreateInput {
  userName: string;
  password: string;
  nickName?: string;
  email?: string;
  phoneNumber?: string;
  roleIds?: number[];
}

export interface AdminUserUpdateInput {
  nickName?: string;
  email?: string;
  phoneNumber?: string;
}

export interface AdminDictionaryItem {
  id: number;
  name: string;
}

export type DictionaryKind = 'section' | 'type' | 'tag';

export interface AdminPageParams {
  pageNo?: number;
  pageSize?: number;
  keyword?: string;
}

export function queryString(params: object): string {
  const q = new URLSearchParams();
  Object.entries(params).forEach(([k, raw]) => {
    const v = raw as string | number | undefined | null;
    if (v !== undefined && v !== null && v !== '') q.set(k, String(v));
  });
  return q.toString();
}

async function adminApi<T>(path: string, init: RequestInit = {}): Promise<T> {
  try {
    return await api<T>(`/admin${path}`, init);
  } catch (err) {
    if (err instanceof ApiError && (err.status === 401 || err.status === 403)) {
      if (typeof window !== 'undefined') {
        window.dispatchEvent(new CustomEvent(ADMIN_DENIED_EVENT, { detail: err.status }));
      }
    }
    throw err;
  }
}

export const admin = {
  overview: () => adminApi<AdminStats>('/overview'),

  videos: (params: AdminPageParams & { statusId?: number } = {}) =>
    adminApi<AdminPage<AdminVideo>>(`/videos/page?${queryString(params)}`),
  updateVideoStatus: (id: number, statusId: number) =>
    adminApi<unknown>(`/videos/${id}/status`, { method: 'PUT', body: JSON.stringify({ statusId }) }),

  comments: (params: AdminPageParams & { delFlag?: number; videoId?: number } = {}) =>
    adminApi<AdminPage<AdminComment>>(`/comments/page?${queryString(params)}`),
  deleteComment: (id: number) => adminApi<unknown>(`/comments/${id}`, { method: 'DELETE' }),
  restoreComment: (id: number) => adminApi<unknown>(`/comments/${id}/restore`, { method: 'PUT' }),

  users: (params: AdminPageParams & { status?: string } = {}) =>
    adminApi<AdminPage<AdminUser>>(`/users/page?${queryString(params)}`),
  updateUserStatus: (id: number, status: string) =>
    adminApi<unknown>(`/users/${id}/status`, { method: 'PUT', body: JSON.stringify({ status }) }),
  createUser: (body: AdminUserCreateInput) =>
    adminApi<AdminUser>('/users/create', { method: 'POST', body: JSON.stringify(body) }),
  updateUser: (id: number, body: AdminUserUpdateInput) =>
    adminApi<AdminUser>(`/users/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteUser: (id: number) => adminApi<unknown>(`/users/${id}`, { method: 'DELETE' }),
  assignUserRoles: (id: number, roleIds: number[]) =>
    adminApi<unknown>(`/users/${id}/roles`, { method: 'PUT', body: JSON.stringify({ roleIds }) }),

  roles: (params: AdminPageParams = {}) =>
    adminApi<AdminPage<AdminRole>>(`/roles/page?${queryString(params)}`),
  createRole: (body: AdminRoleInput) =>
    adminApi<AdminRole>('/roles/create', { method: 'POST', body: JSON.stringify(body) }),
  updateRole: (id: number, body: AdminRoleInput) =>
    adminApi<AdminRole>(`/roles/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteRole: (id: number) => adminApi<unknown>(`/roles/${id}`, { method: 'DELETE' }),
  roleMenus: (id: number) => adminApi<number[]>(`/roles/${id}/menus`),
  assignRoleMenus: (id: number, menuIds: number[]) =>
    adminApi<unknown>(`/roles/${id}/menus`, { method: 'PUT', body: JSON.stringify({ menuIds }) }),

  menus: () => adminApi<AdminMenu[]>('/menus/list'),
  createMenu: (body: AdminMenuInput) =>
    adminApi<AdminMenu>('/menus/create', { method: 'POST', body: JSON.stringify(body) }),
  updateMenu: (id: number, body: AdminMenuInput) =>
    adminApi<AdminMenu>(`/menus/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteMenu: (id: number) => adminApi<unknown>(`/menus/${id}`, { method: 'DELETE' }),

  dictionaries: (kind: DictionaryKind) => adminApi<AdminDictionaryItem[]>(`/dictionaries/${kind}`),
  createDictionary: (kind: DictionaryKind, name: string) =>
    adminApi<unknown>(`/dictionaries/${kind}`, { method: 'POST', body: JSON.stringify({ name }) }),
  renameDictionary: (kind: DictionaryKind, id: number, name: string) =>
    adminApi<unknown>(`/dictionaries/${kind}/${id}`, { method: 'PUT', body: JSON.stringify({ name }) }),
};
