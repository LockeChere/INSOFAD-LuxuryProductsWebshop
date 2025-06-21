import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { GiftCard } from '../models/GiftCard';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class GiftCardService {
  private baseUrl = `${environment.baseApiUrl}/giftcards`;
  private adminUrl = `${environment.baseApiUrl}/admin/giftcards`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<GiftCard[]> {
    return this.http.get<GiftCard[]>(this.baseUrl);
  }

  redeem(id: number): Observable<string> {
    return this.http.post(`${this.baseUrl}/redeem/${id}`, null, { responseType: 'text' });
  }

  // Admin methods
  getAllForAdmin(): Observable<GiftCard[]> {
    return this.http.get<GiftCard[]>(this.adminUrl);
  }

  create(giftCard: { value: number, categoryId?: number | null }): Observable<GiftCard> {
    return this.http.post<GiftCard>(this.adminUrl, giftCard);
  }

  update(id: number, giftCard: { value?: number, used?: boolean, categoryId?: number | null }): Observable<GiftCard> {
    return this.http.put<GiftCard>(`${this.adminUrl}/${id}`, giftCard);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.adminUrl}/${id}`);
  }
}
