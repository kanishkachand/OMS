export type OrderStatus = 'DRAFT' | 'SUBMITTED' | 'COMPLETED' | 'REJECTED' | 'RETURNED_FOR_CHANGES' | 'EXPIRED';

export interface OrderItem {
  id?: string;
  itemName: string;
  quantity: number;
}

export interface OrderStatusHistory {
  id: string;
  fromStatus: OrderStatus | null;
  toStatus: OrderStatus;
  changedBy: string;
  changedByUsername: string;
  reason: string;
  createdAt: string;
}

export interface Order {
  id: string;
  title: string;
  description: string;
  status: OrderStatus;
  expiryDate: string;
  rejectionReason?: string;
  transactionReference?: string;
  creatorId: string;
  creatorName: string;
  creatorUsername: string;
  items: OrderItem[];
  statusHistory: OrderStatusHistory[];
  createdAt: string;
  updatedAt: string;
  submittedAt?: string;
  completedAt?: string;
}

export interface OrderSummary {
  id: string;
  title: string;
  status: OrderStatus;
  expiryDate: string;
  itemCount: number;
  creatorName: string;
  creatorUsername: string;
  createdAt: string;
  submittedAt?: string;
}

export interface DashboardStats {
  totalOrders: number;
  draftOrders: number;
  submittedOrders: number;
  completedOrders: number;
  rejectedOrders: number;
  returnedOrders: number;
  expiredOrders: number;
}
