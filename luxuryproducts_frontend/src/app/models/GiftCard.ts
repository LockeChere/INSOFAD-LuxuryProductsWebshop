export interface GiftCard {
  id?: number;
  value: number;
  used: boolean;
  code: string;
  category?: string;
  categoryId?: number | null;
}
