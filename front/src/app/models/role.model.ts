export type Role =
  | 'ADMIN'
  | 'RECEPCIONIST'
  | 'HOUSE_KEEPING'
  | 'MAINTENANCE'
  | 'RELIEF_STAFF'
  | 'GUEST';

export const RoleEnum = {
  ADMIN: 'ADMIN',
  RECEPCIONIST: 'RECEPCIONIST',
  HOUSE_KEEPING: 'HOUSE_KEEPING',
  MAINTENANCE: 'MAINTENANCE',
  RELIEF_STAFF: 'RELIEF_STAFF',
  GUEST: 'GUEST',
} as const satisfies Record<Role, Role>;

export interface RoleResponseDTO {
  id: number;
  role: Role;
  description: string | null;
}