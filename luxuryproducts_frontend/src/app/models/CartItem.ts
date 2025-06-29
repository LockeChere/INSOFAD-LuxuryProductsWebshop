import { Product, Variant } from './Product';

export interface CartItem {
  product: Product;
  variant?: Variant;
  quantity: number;
}