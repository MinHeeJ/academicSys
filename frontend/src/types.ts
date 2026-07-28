export interface ApiError {
  code: string;
  message: string;
  canonical_id?: string;
}
export interface ApiResponse<T> {
  success: boolean;
  data: T | null;
  error?: ApiError | null;
  page?: Record<string, unknown> | null;
}
export interface Role {
  roleCode: string;
  roleName: string;
}
export interface CurrentUser {
  loginId: string;
  name?: string;
  roles: Role[];
  permissionBypass?: boolean;
}
export interface ListEnvelope<T> {
  items: T[];
  page: number;
  size: number;
  count: number;
}
export interface AdminItem {
  [key: string]: string | number | boolean | null | undefined | AdminItem[];
  children?: AdminItem[];
}
export interface NavigationItem {
  menuId: string;
  parentMenuId?: string | null;
  menuName: string;
  url?: string | null;
  sortOrder: number;
}
export type ViewState =
  | "loading"
  | "empty"
  | "error"
  | "permission"
  | "success";
