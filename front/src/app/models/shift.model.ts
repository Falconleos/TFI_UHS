export type Shift = 'MORNING' | 'AFTERNOON' | 'NIGHT' | 'ROTATIVE';

export const ShiftEnum = {
  MORNING: 'MORNING',
  AFTERNOON: 'AFTERNOON',
  NIGHT: 'NIGHT',
  ROTATIVE: 'ROTATIVE',
} as const satisfies Record<Shift, Shift>;