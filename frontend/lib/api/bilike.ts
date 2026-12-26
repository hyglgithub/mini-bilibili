/**
 * BiLike API client — single /api contract.
 * All requests go through Next rewrites to the Spring Boot backend.
 */

export const TOKEN_KEY = 'bilike_token';
export const USER_KEY = 'bilike_user';

export interface Result<T> {
  code: number;
  msg: string;
  data: T;
}

export interface PageData<T> {
  records: T[];
  total: number;
  page?: number;
  pageSize?: number;
}

export interface VideoPageVO {
  id: number;
  coverImage: string;
  title: string;
  duration: number;
  viewCount: number;
  userNickName: string;
  createTime: string;
}

export interface VideoVO {
  id: number;
  coverImage: string;
  title: string;
  type: string;
  section: string;
  description: string;
  duration: number;
  viewCount: number;
  status: string;
  videoPath: string;
  tags: string[];
  userId: number;
  userNickName: string;
  likes: string;
  coins: string;
  collections: string;
  shares: string;
  createTime: string;
  updateTime: string;
}

export interface VideoCommentVO {
  id: number;
  videoId: number;
  userId: number;
  userName: string | null;
  parentId: number;
  replyUserId: number;
  replyUserName: string | null;
  replyCommentId: number;
  content: string;
  likes: number;
  createTime: string;
  children: VideoCommentVO[];
}

export interface AddCommentBody {
  videoId: number;
  content: string;
  parentId?: number;
  replyUserId?: number;
  replyCommentId?: number;
}

export interface OperationVO {
  isLike: boolean;
  isCoin: boolean;
  isCollect: boolean;
}

export interface LoginData {
  token: string;
  [key: string]: unknown;
}

export function getToken(): string {
  if (typeof window === 'undefined') return '';
  return localStorage.getItem(TOKEN_KEY) || '';
}

export function setSession(token: string, username: string): void {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, username);
}

export function clearSession(): void {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

export function getUsername(): string {
  if (typeof window === 'undefined') return '';
  return localStorage.getItem(USER_KEY) || '';
}

export function getUserId(): number {
  const token = getToken();
  if (!token) return 0;
  try {
    const part = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const payload = JSON.parse(atob(part + '='.repeat((4 - part.length % 4) % 4)));
    return Number(payload.subject ?? payload.sub) || 0;
  } catch {
    return 0;
  }
}

export class ApiError extends Error {
  readonly status: number;
  readonly code: number;

  constructor(message: string, status: number, code: number) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
  }
}

export async function api<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers || {});
  const token = getToken();
  if (token) headers.set('Authorization', `Bearer ${token}`);
  if (init.body && !(init.body instanceof FormData) && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  const response = await fetch(`/api${path}`, { ...init, headers });
  const text = await response.text();
  let payload: Result<T> | T;
  try {
    payload = JSON.parse(text) as Result<T>;
  } catch {
    throw new ApiError(`服务响应异常 (${response.status}): ${text.slice(0, 120)}`, response.status, response.status);
  }
  if (payload && typeof payload === 'object' && 'code' in payload) {
    const result = payload as Result<T>;
    if (result.code !== 200) throw new ApiError(result.msg || `请求失败 (${result.code})`, response.status, result.code);
    return result.data;
  }
  return payload as T;
}

export const bilike = {
  login: (username: string, password: string) =>
    api<LoginData>(`/auth/login?username=${encodeURIComponent(username)}&password=${encodeURIComponent(password)}`, { method: 'POST' }),

  pageVideos: (params: { pageNo?: number; pageSize?: number; title?: string; order?: number; sectionId?: number } = {}) => {
    const q = new URLSearchParams();
    Object.entries(params).forEach(([k, v]) => { if (v !== undefined && v !== '') q.set(k, String(v)); });
    return api<PageData<VideoPageVO>>(`/videos/page?${q.toString()}`);
  },

  getVideo: (id: number | string) => api<VideoVO>(`/videos/${id}`),
  getVideosBatch: (ids: string) => api<VideoVO[]>(`/videos/batch/${ids}`),
  recommendations: (userId: number | string) => api<string[]>(`/discovery/recommendations/${userId}`),
  hotPush: () => api<string[]>(`/discovery/hot-videos/push`),
  hotRank: () => api<string[]>(`/discovery/hot-videos/rank`),

  comments: (videoId: number | string, pageNum = 1, pageSize = 20, order = 1) =>
    api<PageData<VideoCommentVO>>(`/comments/page?videoId=${videoId}&pageNum=${pageNum}&pageSize=${pageSize}&order=${order}`),

  addComment: (body: AddCommentBody) =>
    api<unknown>('/comments', { method: 'POST', body: JSON.stringify(body) }),
  deleteComment: (ids: string) => api<unknown>(`/comments/${ids}`, { method: 'DELETE' }),
  likeComment: (commentId: number) => api<unknown>(`/comments/${commentId}`),

  like: (videoId: number) => api<unknown>(`/videos/like/${videoId}`, { method: 'PUT' }),
  coin: (videoId: number, count = 2) => api<unknown>(`/videos/coin/${videoId}?count=${count}`, { method: 'PUT' }),
  collect: (videoId: number, isCollect: boolean) =>
    api<unknown>(`/videos/collection/${videoId}${isCollect ? '' : '?collectionIds='}`, { method: 'POST' }),
  operation: (videoId: number) => api<OperationVO>(`/videos/operation/${videoId}`),
  share: (videoId: number) => api<string>(`/videos/share/${videoId}`),

  sections: () => api<{ id: number; name: string }[]>('/video-sections/list'),
  types: () => api<{ id: number; name: string }[]>('/video-types/list'),
  tags: () => api<{ id: number; name: string }[]>('/video-tags/list'),
  collections: () => api<{ id: number; name: string }[]>('/collections/list'),
  collectedVideoIds: () => api<number[]>('/collections/videos'),
  products: () => api<unknown[]>('/products/list'),

  uploadMedia: (file: File) => {
    const fd = new FormData();
    fd.append('filedata', file);
    return api<{ id: string }>('/media/coursefile', { method: 'POST', body: fd });
  },
  playUrl: (mediaId: string) => api<string>(`/media/open/preview/${mediaId}`),

  addVideo: (body: Record<string, unknown>) =>
    api<unknown>('/videos/add', { method: 'POST', body: JSON.stringify(body) }),

  emailCode: (email: string) => api<unknown>(`/auth/email-code?email=${encodeURIComponent(email)}`),
  verifyEmailCode: (email: string, code: string) =>
    api<unknown>(`/auth/verify-email-code?email=${encodeURIComponent(email)}&code=${encodeURIComponent(code)}`, { method: 'POST' }),
};
