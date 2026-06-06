export type UserRole = 'ADMIN' | 'CREATOR' | 'PURCHASER';

export interface User {
  id: string;
  username: string;
  email: string;
  fullName: string;
  role: UserRole;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}
