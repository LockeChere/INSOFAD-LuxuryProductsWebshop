import {OrderItem} from './OrderItem';

export type ReturnStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'COMPLETED';

export interface ReturnPhoto {
  id: number;
  photoUrl: string;
  fileName: string;
}

export interface Order {
  id: number;
  user: {
    id: number;
    email: string;
  },
  orderItems: OrderItem[];
  shippingAddress: string;
  totalPrice: number;
  orderDate: string;
  returnStatus?: ReturnStatus;
  status: OrderStatus;
  returnPhotos?: ReturnPhoto[];
}

export type OrderStatus = 'PENDING' | 'PROCESSING' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';
