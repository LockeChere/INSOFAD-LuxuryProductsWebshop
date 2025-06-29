import {inject, Injectable} from '@angular/core';
import {OrderRequest} from '../models/OrderRequest';
import {ShoppingCartService} from './shopping-cart.service';
import {HttpClient, HttpHeaders, HttpErrorResponse} from '@angular/common/http';
import {ResponseOrderData} from '../models/ResponseOrderData';
import {Order, OrderStatus} from '../models/Order';
import {environment} from '../../environments/environment';
import {catchError, tap, map} from 'rxjs';
import {Observable, throwError} from 'rxjs';
import {UserService} from './user.service';
import { ReturnResponse } from '../models/ReturnResponse';

interface ReturnOrderData {
  orderId: number;
  reason: string;
  additionalInfo?: string;
  photo?: File;
}

/**
 * Service voor het beheren van bestellingen in de frontend
 * Handelt alle HTTP-verzoeken af voor het maken, ophalen en retourneren van bestellingen
 */
@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private readonly http = inject(HttpClient);
  private readonly cartService = inject(ShoppingCartService);
  private readonly apiUrl = `${environment.baseApiUrl}/orders`;
  private readonly adminApiUrl = `${environment.baseApiUrl}/admin`;
  private readonly userService = inject(UserService);

  constructor() {}

  private handleError(error: HttpErrorResponse, operation: string): Observable<never> {
    console.error(`Error during ${operation}:`, {
      error,
      status: error.status,
      statusText: error.statusText,
      message: error.message,
      errorResponse: error.error,
      headers: {
        contentType: error.headers?.get('Content-Type'),
        wwwAuthenticate: error.headers?.get('WWW-Authenticate')
      }
    });
    return throwError(() => error);
  }

  /**
   * Haalt alle bestellingen op van een specifieke gebruiker
   * @param userId ID van de gebruiker
   * @returns Observable met een array van bestellingen
   */
  public fetchOrdersByUserId(userId: string | null): Observable<Order[]> {
    if (!userId) {
      console.error('No user ID provided for fetching orders');
      return throwError(() => new Error('No user ID provided'));
    }

    return this.http.get<Order[]>(`${this.apiUrl}/${userId}`).pipe(
      tap(orders => console.log('Successfully fetched orders:', orders)),
      catchError(error => this.handleError(error, 'fetching orders'))
    );
  }

  /**
   * Dient een retour aanvraag in voor een bestelling
   * @param orderId ID van de bestelling
   * @param formData Formuliergegevens met reden, extra info en eventuele foto
   * @returns Observable met de response van de retour aanvraag
   */
  public returnOrder(orderId: number, formData: FormData): Observable<ReturnResponse> {
    const token = this.userService.getToken();
    if (!token) {
      return throwError(() => new Error('No authentication token found'));
    }

    console.log('Attempting to return order:', {
      orderId,
      reason: formData.get('reason'),
      hasPhoto: formData.has('photo')
    });

    return this.http.post<ReturnResponse>(`${this.apiUrl}/${orderId}/return`, formData, {
      observe: 'response'  // Get the full response
    }).pipe(
      tap(response => {
        console.log('Raw response:', response);
        if (!response.body) {
          throw new Error('No response body received');
        }
      }),
      map(response => response.body as ReturnResponse),
      catchError(error => {
        console.error('Error during returning order:', {
          status: error.status,
          statusText: error.statusText,
          error: error.error,
          headers: error.headers,
          message: error.message
        });
        return throwError(() => error);
      })
    );
  }

  /**
   * Haalt alle retour bestellingen op (alleen voor admins)
   * @returns Observable met een array van bestellingen met retour status
   */
  getReturnOrders(): Observable<Order[]> {
    return this.http.get<Order[]>(`${this.adminApiUrl}/returns`);
  }

  /**
   * Werkt de status van een retour aanvraag bij (alleen voor admins)
   * @param orderId ID van de bestelling
   * @param approve true voor goedkeuren, false voor afwijzen
   * @returns Observable met de bijgewerkte bestelling
   */
  updateReturnStatus(orderId: number, approve: boolean): Observable<Order> {
    return this.http.put<Order>(
      `${this.adminApiUrl}/returns/${orderId}/status?approve=${approve}`,
      {}
    );
  }

  /**
   * Haalt een specifieke bestelling op (alleen voor admins)
   * @param orderId ID van de bestelling
   * @returns Observable met de bestelling
   */
  getOrderById(orderId: number): Observable<Order> {
    return this.http.get<Order>(`${this.adminApiUrl}/orders/${orderId}`);
  }

  /**
   * Maakt een nieuwe bestelling aan
   * @param userId ID van de gebruiker
   * @param shippingAddress Afleveradres
   * @returns Observable met de aangemaakte bestelling
   */
  createOrder(userId: number, shippingAddress: string): Observable<ResponseOrderData> {
    const cartItems = this.cartService.getCart()();
    console.log('Creating order with token:', localStorage.getItem('authToken') ? 'Token present' : 'No token');

    // Get the applied gift card if any
    const appliedGiftCard = this.cartService.getAppliedGiftCard()();

    // Log cart information
    console.log('Cart items:');
    cartItems.forEach(item => {
      console.log(`Item: ${item.product.name}, Price: ${item.product.price}, Quantity: ${item.quantity}, Total: ${item.product.price * item.quantity}`);
    });

    // Create order data with original prices (no discount applied here)
    const orderData: OrderRequest = {
      userId,
      shippingAddress,
      orderItems: cartItems.map(item => ({
        productId: item.product.id,
        productName: item.product.name,
        quantity: item.quantity,
        price: item.variant?.price ?? item.product.price
      }))
    };

    // Log the prices being sent to the backend
    console.log('Cart items being sent to backend:');
    orderData.orderItems.forEach(item => {
      console.log(`Item: ${item.productName}, Price: ${item.price}, Quantity: ${item.quantity}, Total: ${item.price * item.quantity}`);
    });

    // Calculate and log the total order value being sent to the backend
    const totalOrderValue = orderData.orderItems.reduce((sum, item) => sum + (item.price * item.quantity), 0);
    console.log('Total order value being sent to backend:', totalOrderValue);

    // Add gift card code if one is applied
    if (appliedGiftCard) {
      orderData.appliedGiftCardCode = appliedGiftCard.code;
      console.log('Applied gift card:', {
        code: appliedGiftCard.code,
        value: appliedGiftCard.value
      });
    }

    return this.http.post<ResponseOrderData>(
      `${this.apiUrl}/create`,
      orderData
    ).pipe(
      tap(response => {
        console.log('Order created successfully:', response);
        // Clear the cart and remove applied gift card after successful order
        this.cartService.clearCart();
        this.cartService.removeGiftCard();
      }),
      catchError(error => this.handleError(error, 'creating order'))
    );
  }

  getAllOrders(): Observable<Order[]> {
    return this.http.get<Order[]>(`${this.adminApiUrl}/orders`);
  }

  updateOrderStatus(orderId: number, status: string): Observable<Order> {
    return this.http.put<Order>(
      `${this.adminApiUrl}/orders/${orderId}/status`,
      { status }
    );
  }

  cancelOrder(orderId: number): Observable<void> {
    return this.http.delete<void>(`${this.adminApiUrl}/orders/${orderId}`);
  }

  private isValidOrderStatus(status: string): status is OrderStatus {
    return ['PENDING', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED'].includes(status);
  }

  getUserId(): number | null {
    const userId = this.userService.getUserId();
    return userId ? +userId : null;
  }

  /**
   * Annuleert een retour aanvraag
   * @param orderId ID van de bestelling
   * @returns Observable met de bijgewerkte bestelling
   */
  cancelReturn(orderId: number): Observable<Order> {
    return this.http.delete<Order>(`${this.apiUrl}/${orderId}/return`).pipe(
      tap(response => console.log('Return cancelled successfully:', response)),
      catchError(error => this.handleError(error, 'cancelling return'))
    );
  }
}
