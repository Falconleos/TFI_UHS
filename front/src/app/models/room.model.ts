import { RoomTypeResponseDTO } from './room.type.model';

export type RoomState =
  | 'AVAILABLE'
  | 'OCCUPIED'
  | 'TO_MAINTENANCE'
  | 'TO_CLEAN';

export interface RoomCreateRequestDTO {
  number: number;
  state?: RoomState | null;
  roomTypeId: number;
  images?: string[] | null;
}

export interface RoomUpdateRequestDTO {
  number?: number | null;
  state?: RoomState | null;
  roomTypeId?: number | null;
}

export interface RoomResponseDTO {
  id: number;
  number: number;
  state: RoomState;
  active: boolean;
  type: RoomTypeResponseDTO;
  images?: string[] | null;
}