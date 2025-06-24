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

  deleteVariant(productId: number, variantId: number): Observable<void> {
    return this.http.delete<void>(`/api/products/${productId}/variants/${variantId}`);
  }


  getVariantById(id: number): Observable<Variant> {
    return this.http.get<Variant>(`${this.apiUrl}/${id}`);
  }

  getAllVariants(): Observable<Variant[]> {
    return this.http.get<Variant[]>(this.apiUrl);
  }

  createVariant(productId: number, variant: any): Observable<any> {
    return this.http.post<any>(`http://localhost:8080/api/products/${productId}/variants`, variant);
  }

  updateVariants(productId: number, variants: any[]): Observable<any> {
    return this.http.put<any>(`http://localhost:8080/api/products/${productId}/variants`, variants);
  }
}
