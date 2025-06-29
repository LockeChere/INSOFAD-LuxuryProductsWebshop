import {Injectable, signal, effect, inject} from '@angular/core';
import {Product, Variant} from '../models/Product';
import {CartItem} from '../models/CartItem';
import {Injectable, signal, effect, inject} from '@angular/core';
import {Product, Variant} from '../models/Product';
import {CartItem} from '../models/CartItem';
import { GiftCard } from '../models/GiftCard';
import { Promocode } from '../models/Promocode';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ShoppingCartService {
  private httpClient = inject(HttpClient);
    private userId: string | null = null;

  private cart = signal<CartItem[]>([]);

  private apiUrl = `${environment.baseApiUrl}/giftcards`;
  private appliedGiftCard = signal<GiftCard | null>(null);
  private appliedPromoCode = signal<Promocode | null>(null);

  private giftCardApiUrl = `${environment.baseApiUrl}/giftcards`;
  private promoCodeApiUrl = `${environment.baseApiUrl}/promocode`;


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

  public getAppliedPromoCode() {
    return this.appliedPromoCode;
  }

  public async applyPromoCode(code: string): Promise<boolean> {
    try {
      const promo = await this.http.get<Promocode>(`${this.promoCodeApiUrl}/${code}`).toPromise();

      if (promo) {
        const today = new Date();
        const expirationDate = new Date(promo.expirationDate);

        if (promo.limit > 0 && expirationDate >= today) {
          this.appliedPromoCode.set(promo);
          return true;
        }
      }

      return false;
    } catch (error) {
      console.error('Error validating promocode:', error);
      return false;
    }
  }

  public removePromoCode(): void {
    this.appliedPromoCode.set(null);
  }

  public setUser(userId: string): void {
    this.userId = userId;
    localStorage.setItem('loggedInUserId', userId);
    this.cart.set(this.loadCartFromLocalStorage());
  }

  public getCart() {
    return this.cart;
  }

  public addToCart(item: CartItem): void {
    const existingItem = this.cart().find(
      cartItem =>
        cartItem.product.id === item.product.id &&
        cartItem.variant.id === item.variant.id
    );
  public addToCart(item: CartItem): void {
    const existingItem = this.cart().find(
      cartItem =>
        cartItem.product.id === item.product.id &&
        cartItem.variant.id === item.variant.id
    );

    if (existingItem) {
      existingItem.quantity += item.quantity;
      existingItem.quantity += item.quantity;
    } else {
      this.cart.set([...this.cart(), item]);
      this.cart.set([...this.cart(), item]);
    }

    this.saveCartToLocalStorage();
  }

  public removeFromCart(productId: number, variantId: number): void {
    this.cart.set(
      this.cart().filter(
        item => !(item.product.id === productId && item.variant.id === variantId)
      )
    );
  public removeFromCart(productId: number, variantId: number): void {
    this.cart.set(
      this.cart().filter(
        item => !(item.product.id === productId && item.variant.id === variantId)
      )
    );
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
public getTotalPrice(): number {
  return this.cart().reduce((total, item) => 
    total + (item.variant.price * item.quantity), 0);
}

public getFinalPrice(): number {
  let total = this.getTotalPrice();
  const giftCardValue = this.appliedGiftCard()?.value ?? 0;

  const promo = this.appliedPromoCode();
    if (promo) {
      if (promo.type === 'percentage') {
        total -= total * (promo.discount / 100);
      } else {
        total -= promo.discount;
      }
    }

  const finalPrice = total - giftCardValue;

  return finalPrice > 0 ? finalPrice : 0;
}


// shopping-cart.service.ts
public getTotalPrice(): number {
  return this.cart().reduce((total, item) => 
    total + (item.variant.price * item.quantity), 0);
}

public getFinalPrice(): number {
  let total = this.getTotalPrice();
  const giftCardValue = this.appliedGiftCard()?.value ?? 0;

  const promo = this.appliedPromoCode();
    if (promo) {
      if (promo.type === 'percentage') {
        total -= total * (promo.discount / 100);
      } else {
        total -= promo.discount;
      }
    }

  const finalPrice = total - giftCardValue;

  return finalPrice > 0 ? finalPrice : 0;
}

}
