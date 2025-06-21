export interface GiftCard {
  id?: number;
  value: number;
  used: boolean;
  code: string;
  category?: any;
  categoryId?: number | null;
}
