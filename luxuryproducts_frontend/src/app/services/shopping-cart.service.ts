import {Injectable, signal, effect} from '@angular/core';
import {Product} from '../models/Product';
import {CartItem} from '../models/CartItem';

@Injectable({
  providedIn: 'root'
})
export class ShoppingCartService {
  private userId: string | null = null;

  private cart = signal<CartItem[]>([]);

  constructor() {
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

  public setUser(userId: string): void {
    this.userId = userId;
    localStorage.setItem('loggedInUserId', userId);
    this.cart.set(this.loadCartFromLocalStorage());
  }

  public getCart() {
    return this.cart;
  }

  private areOptionsEqual(
    a?: { [variantId: number]: any },
    b?: { [variantId: number]: any }
  ): boolean {
    if (!a || !b) return false;

    const aKeys = Object.keys(a);
    const bKeys = Object.keys(b);

    if (aKeys.length !== bKeys.length) return false;

    return aKeys.every(key => {
      const variantId = +key;

      const optionA = a[variantId];
      const optionB = b[variantId];

      return optionB && optionA.name === optionB.name && optionA.price === optionB.price;
    });
  }

public addToCart(product: Product): void {
    const selectedOptions = product.selectedOptions ?? {};

    const existingItem = this.cart().find(item =>
      item.product.id === product.id &&
      this.areOptionsEqual(item.product.selectedOptions, selectedOptions)
    );

    if (existingItem) {
      existingItem.quantity += 1;
    } else {
      const productWithOptions = {
        ...product,
        selectedOptions: { ...selectedOptions }
      };

      this.cart.set([...this.cart(), { product: productWithOptions, quantity: 1 }]);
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
    this.cart.set([]);
    this.saveCartToLocalStorage();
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
}
