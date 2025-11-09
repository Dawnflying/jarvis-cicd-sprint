export interface Role {
  id: number;
  roleName: string;
  roleCode: string;
  description?: string;
  permissions: string[];
}

export interface UserSummary {
  id: number;
  username: string;
  realName: string;
  avatarUrl?: string;
}

export interface User extends UserSummary {
  email?: string;
  phone?: string;
  feishuUserId?: string;
  department?: string;
  status: 'active' | 'disabled';
  roles: Role[];
}

export interface AuthResponse {
  token: string;
  user: User;
}
