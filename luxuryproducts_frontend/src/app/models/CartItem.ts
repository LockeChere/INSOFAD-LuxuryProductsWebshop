import {Product, VariantOption} from './Product';

export interface CartItem {
  product: Product;
  quantity: number;
  selectedOptions?: VariantOption[];
}
