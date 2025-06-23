import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Product } from '../models/Product';
import { Observable, throwError } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { environment } from '../../environments/environment';

type StockStatus = 'OUT_OF_STOCK' | 'LOW_STOCK' | 'IN_STOCK';

@Injectable({
  providedIn: 'root'
})
export class ProductService {
  private apiUrl = `${environment.baseApiUrl}/products`;

  constructor(private http: HttpClient) {}

  getProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(this.apiUrl).pipe(
      map(products => products.map(product => ({
        ...product,
        stockStatus: this.getStockStatus(product.stock)
      }))),
      catchError(this.handleError)
    );
  }

  loadProducts(): Observable<Product[]> {
    return this.getProducts();
  }

  getProduct(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.apiUrl}/${id}`).pipe(
      map(product => ({
        ...product,
        stockStatus: this.getStockStatus(product.stock)
      })),
      catchError(this.handleError)
    );
  }

  getProductById(id: number): Observable<Product> {
    return this.getProduct(id);
  }

  private getStockStatus(stock: number): StockStatus {
    if (stock <= 0) return 'OUT_OF_STOCK';
    if (stock <= 5) return 'LOW_STOCK';
    return 'IN_STOCK';
  }

  private handleError(error: any) {
    console.error('An error occurred:', error);
    return throwError(() => error);
  }

  public updateProduct(product: Product) {
    return this.http.put<Product>(`/api/products/${product.id}`, product);
  }
}
