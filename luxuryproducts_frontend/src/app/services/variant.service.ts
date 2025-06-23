import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Variant } from '../models/Product';

@Injectable({
  providedIn: 'root',
})
export class VariantService {
  private apiUrl = 'http://localhost:8080/api/variants';
  constructor(private http: HttpClient) {}

  deleteVariant(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }


  getVariantById(id: number): Observable<Variant> {
    return this.http.get<Variant>(`${this.apiUrl}/${id}`);
  }

  getAllVariants(): Observable<Variant[]> {
    return this.http.get<Variant[]>(this.apiUrl);
  }

  createVariant(variant: Variant): Observable<Variant> {
    return this.http.post<Variant>(this.apiUrl, variant);
  }

  updateVariants(productId: number, variants: Variant[]): Observable<void> {
    return this.http.put<void>(`http://localhost:8080/api/products/${productId}/variants`, variants);
  }
}
