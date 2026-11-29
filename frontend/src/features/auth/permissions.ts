import type { Role, User } from './api'

// UI hints only; the API enforces every rule on its own.
const isManagerOrAdmin = (role: Role) => role === 'MANAGER' || role === 'ADMIN'

export const can = {
  editMasterData: (user: User) => isManagerOrAdmin(user.role),
  deleteMasterData: (user: User) => user.role === 'ADMIN',
  manageUsers: (user: User) => user.role === 'ADMIN',
}

export const roleLabels: Record<Role, string> = {
  TECHNICIAN: 'Technik',
  MANAGER: 'Kierownik',
  ADMIN: 'Administrator',
}
