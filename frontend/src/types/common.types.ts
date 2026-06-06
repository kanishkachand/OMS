export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface PagedResponse<T> {
  success: boolean;
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
  timestamp: string;
}

export interface ApiError {
  success: boolean;
  message: string;
  errorCode: string;
  errors?: {
    field: string;
    message: string;
    rejectedValue: any;
  }[];
}
