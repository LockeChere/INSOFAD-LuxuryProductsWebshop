import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { GiftCard } from '../models/GiftCard';
import { Product } from '../models/Product';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class GiftCardService {
  private baseUrl = `${environment.baseApiUrl}/giftcards`;
  private adminUrl = `${environment.baseApiUrl}/admin/giftcards`;
  private purchasedGiftCardsUrl = `${environment.baseApiUrl}/admin/purchased-giftcards`;
  private giftCardProductsUrl = `${environment.baseApiUrl}/admin/giftcard-products`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<GiftCard[]> {
    return this.http.get<GiftCard[]>(this.baseUrl);
  }

  redeem(id: number): Observable<string> {
    return this.http.post(`${this.baseUrl}/redeem/${id}`, null, { responseType: 'text' });
  }

  // Admin methods for purchased gift cards (GiftCard entities)
  getAllPurchasedGiftCards(): Observable<GiftCard[]> {
    return this.http.get<GiftCard[]>(this.purchasedGiftCardsUrl);
  }

  createPurchasedGiftCard(giftCard: { value: number, categoryId?: number | null }): Observable<GiftCard> {
    return this.http.post<GiftCard>(this.purchasedGiftCardsUrl, giftCard);
  }

  updatePurchasedGiftCard(id: number, giftCard: { value?: number, used?: boolean, categoryId?: number | null }): Observable<GiftCard> {
    return this.http.put<GiftCard>(`${this.purchasedGiftCardsUrl}/${id}`, giftCard);
  }

  deletePurchasedGiftCard(id: number): Observable<void> {
    return this.http.delete<void>(`${this.purchasedGiftCardsUrl}/${id}`);
  }

  // Admin methods for gift card products (Product entities)
  getAllGiftCardProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(this.giftCardProductsUrl);
  }

  createGiftCardProduct(product: { value: number, categoryId?: number | null, imageUrl?: string, stock?: number }): Observable<Product> {
    return this.http.post<Product>(this.giftCardProductsUrl, product);
  }

  updateGiftCardProduct(id: number, product: { name?: string, description?: string, price?: number, imageUrl?: string, stock?: number, categoryId?: number | null }): Observable<Product> {
    return this.http.put<Product>(`${this.giftCardProductsUrl}/${id}`, product);
  }

  deleteGiftCardProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${this.giftCardProductsUrl}/${id}`);
  }

  // Legacy methods (for backward compatibility)
  getAllForAdmin(): Observable<GiftCard[]> {
    return this.getAllPurchasedGiftCards();
  }

  create(giftCard: { value: number, categoryId?: number | null }): Observable<GiftCard> {
    return this.createPurchasedGiftCard(giftCard);
  }

  update(id: number, giftCard: { value?: number, used?: boolean, categoryId?: number | null }): Observable<GiftCard> {
    return this.updatePurchasedGiftCard(id, giftCard);
  }

  delete(id: number): Observable<void> {
    return this.deletePurchasedGiftCard(id);
  }
}
