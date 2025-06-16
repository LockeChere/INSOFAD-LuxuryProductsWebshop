import {Injectable, signal, effect, inject} from '@angular/core';
import {Product} from '../models/Product';
import {CartItem} from '../models/CartItem';
import { GiftCard } from '../models/GiftCard';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ShoppingCartService {
  private httpClient = inject(HttpClient);
    private userId: string | null = null;

  private cart = signal<CartItem[]>([]);

  private apiUrl = 'http://localhost:8080/api/giftcards'; // adjust URL as needed
  private appliedGiftCard = signal<GiftCard | null>(null);


  constructor(private http: HttpClient) {
    const savedUserId = localStorage.getItem('loggedInUserId');
    if (savedUserId) {
      this.setUser(savedUserId);
    }

    effect(() => {
      if (this.userId) {
        this.saveCartToLocalStorage();
      }
    });
  }

  public getAppliedGiftCard() {
    return this.appliedGiftCard;
  }

   public async applyGiftCard(code: string): Promise<boolean> {
    try {
      const response = await this.http.post<GiftCard>(`${this.apiUrl}/redeem`, { code }).toPromise();
      if (response) {
        this.appliedGiftCard.set(response);
        return true;
      }
      return false;
    } catch (error) {
      console.error('Error applying gift card:', error);
      return false;
    }
  }

  public removeGiftCard(): void {
    this.appliedGiftCard.set(null);
  }


  public setUser(userId: string): void {
    this.userId = userId;
    localStorage.setItem('loggedInUserId', userId);
    this.cart.set(this.loadCartFromLocalStorage());
  }

  public getCart() {
    return this.cart;
  }

  public addToCart(product: Product): void {
    const existingItem = this.cart().find(item => item.product.id === product.id);

    if (existingItem) {
      existingItem.quantity += 1;
    } else {
      this.cart.set([...this.cart(), { product, quantity: 1 }]);
    }

    this.saveCartToLocalStorage();
  }

  public removeFromCart(productId: number): void {
    this.cart.set(this.cart().filter(item => item.product.id !== productId));
    this.saveCartToLocalStorage();
  }

  public increaseQuantity(productId: number): void {
    const removedItem = this.cart().find(item => item.product.id === productId);
    if (!removedItem) {
      this.cart.set(this.cart().map(item =>
        item.product.id === productId ? { ...item, quantity: item.quantity + 1 } : item,
      ));
    }
    this.saveCartToLocalStorage();
  }

  public decreaseQuantity(productId: number): void {
    this.cart.set(this.cart().map(item => {
      if (item.product.id === productId) {
        return item.quantity > 1 ? { ...item, quantity: item.quantity - 1 } : item;
      }
      return item;
    }));
    this.saveCartToLocalStorage();
  }

  public clearCart(): void {

    const currentGiftCard = this.appliedGiftCard();
    if (currentGiftCard) {
      this.httpClient.post(`${environment.baseApiUrl}/giftcards/unreserve`, { code: currentGiftCard.code })
        .subscribe({
          next: () => {
            this.removeGiftCard();
          },
          error: (error) => {
            console.error('Error unreserving gift card:', error);
          }
        });
    }
    this.cart.set([]);
    this.saveCartToLocalStorage();
    this.appliedGiftCard.set(null);
    this.removeGiftCard();
    
  }

  private saveCartToLocalStorage(): void {
    if (this.userId) {
      const key = this.getCartKey();
      localStorage.setItem(key, JSON.stringify(this.cart()));
    }
  }

  private loadCartFromLocalStorage(): CartItem[] {
    if (this.userId) {
      const key = this.getCartKey();
      const savedCart = localStorage.getItem(key);
      return savedCart ? JSON.parse(savedCart) : [];
    }
    return [];
  }

  private getCartKey(): string {
    return `shoppingCart_${this.userId}`;
  }





// shopping-cart.service.ts
public calculateItemPrice(item: CartItem): number {
  const originalPrice = item.product.price * item.quantity;
  const giftCard = this.appliedGiftCard();
  
  if (!giftCard) {
    return originalPrice;
  }

  const cartTotal = this.getTotalPrice();
  if (cartTotal <= 0) {
    return originalPrice;
  }

  // Bereken hoeveel korting dit item krijgt gebaseerd op zijn aandeel in het totaal
  const discountShare = (originalPrice / cartTotal) * giftCard.value;
  return Math.max(0, originalPrice - discountShare);
}

public getTotalPrice(): number {
  return this.cart().reduce((total, item) => 
    total + (item.product.price * item.quantity), 0);
}

public getFinalPrice(): number {
  // Gebruik de nieuwe calculateItemPrice voor elk item
  return this.cart().reduce((total, item) => 
    total + this.calculateItemPrice(item), 0);
}

// Helper methode om de prijs per stuk te krijgen met korting
public getDiscountedUnitPrice(productPrice: number): number {
  const giftCard = this.appliedGiftCard();
  if (!giftCard) {
    return productPrice;
  }

  const cartTotal = this.getTotalPrice();
  if (cartTotal <= 0) {
    return productPrice;
  }

  const discountPercentage = giftCard.value / cartTotal;
  return Math.max(0, productPrice * (1 - discountPercentage));
}

}
