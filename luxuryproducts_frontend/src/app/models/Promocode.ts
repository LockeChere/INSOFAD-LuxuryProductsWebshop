import { Order } from './Order';

export interface Promocode {
    id: number;
    code: string;
    expirationDate: string; // ISO-formatted date
    limit: number;
    type: 'percentage' | 'price';
    discount: number;
    usageCount: number;
    lastUsed: string;
    usedBy: string[];
    orders: Order[];
}
