import {OrderItem} from './OrderItem';
import {Promocode} from "./Promocode";

export type ReturnStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'COMPLETED';

export interface ReturnPhoto {
  id: number;
  photoUrl: string;
  fileName: string;
  photo_data: string;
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
  returnReason?: string;
  totalAmount?: number;
  userEmail?: string;
  promocode?: Promocode | null;
}

export type OrderStatus = 'PENDING' | 'PROCESSING' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';

export interface AdminReturnOrder extends Order {
  returnReasonText: string;
  returnStatusText: string;
}
