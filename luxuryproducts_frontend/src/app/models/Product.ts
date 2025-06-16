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
