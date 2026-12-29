export interface RoomTypeRequestDTO {
  name: string;
  capacity: number;
  description: string;
  pricePerNight: number;
}

export interface RoomTypeResponseDTO {
  id: number;
  name: string;
  capacity: number;
  description: string;
  pricePerNight: number;
  active: boolean;
}