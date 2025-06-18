export interface VariantOption {
  name: string;
  price: number;
}

export interface Variant {
  id: number;
  name: string;
  options: VariantOption[];
}

export interface Product {
  id: number,
  name: string,
  description: string,
  price: number,
  imageUrl: string,
  stock: number,
  stockStatus?: 'OUT_OF_STOCK' | 'LOW_STOCK' | 'IN_STOCK',
  category: string,
  brand: string,
  createdAt: string,
  updatedAt: string
  id: number;
  name: string;
  description: string;
  price: number;
  imageUrl: string;
  categoryId: number;
  variants: Variant[];
  selectedOptions?: {
    [variantId: number]: {
      name: string;
      price: number;
    };
  };
}
