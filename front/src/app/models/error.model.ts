export interface ErrorResponseDTO {
  timestamp: string; // ISO LocalDateTime: 'YYYY-MM-DDTHH:mm:ss'
  status: number;
  error: string;
  message: string;
  path: string;
}