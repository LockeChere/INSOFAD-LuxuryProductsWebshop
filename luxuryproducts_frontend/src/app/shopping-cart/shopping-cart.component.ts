import {Component, inject, signal} from '@angular/core';
import {ShoppingCartService} from '../services/shopping-cart.service';
import { NgIf, NgFor } from '@angular/common';
import {RouterModule} from '@angular/router';
import {ToastrService} from 'ngx-toastr';
import {TranslateModule} from '@ngx-translate/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { GiftCard } from '../models/GiftCard';

@Component({
  selector: 'app-shopping-cart',
  imports: [NgIf, NgFor, RouterModule, TranslateModule, ReactiveFormsModule],
  templateUrl: './shopping-cart.component.html',
  styleUrl: './shopping-cart.component.scss'
})
export class ShoppingCartComponent {
  private cartService = inject(ShoppingCartService);
  private toastrService = inject(ToastrService);

  cart = this.cartService.getCart();
  appliedGiftCard = this.cartService.getAppliedGiftCard(); 
  giftCardCode = new FormControl('');


  protected removeProduct(productId: number): void{
    this.cartService.removeFromCart(productId);
    this.showSuccess("Product removed");
  }

  protected increaseQuantity(productId: number): void {
    this.cartService.increaseQuantity(productId);
  }

  protected decreaseQuantity(productId: number): void {
    this.cartService.decreaseQuantity(productId);
  }

  protected clearCart(): void {
    this.cartService.clearCart();
    this.showSuccess("Cart cleared");
  }

  protected getTotalPrice(): number {
    return this.cart().reduce((total, item) => total + item.product.price * item.quantity, 0);
  }

  public showSuccess(message: string): void {
    this.toastrService.success(`<b>${message}</b>`, 'Success!', {
      toastClass: 'custom-toast-class',
      enableHtml: true,
    });
  }

   protected async applyGiftCard(): Promise<void> {
    const code = this.giftCardCode.value;
    if (!code) {
      this.toastrService.error('Please enter a gift card code');
      return;
    }
    // check for when cart is empty
    if (this.cart().length === 0) {
      this.toastrService.error('Cannot apply gift card to empty cart');
      return;
    }


    const success = await this.cartService.applyGiftCard(code);
    if (success) {
      this.showSuccess('Gift card applied successfully');
      this.giftCardCode.reset();
    } else {
      this.toastrService.error('Invalid or already used gift card');
    }
  }

  protected removeGiftCard(): void {
    this.cartService.removeGiftCard();
    this.showSuccess('Gift card removed');
  }

   protected getFinalPrice(): number {
    const totalPrice = this.getTotalPrice();
    // only apply when cart is not empty otherswise cant use it!!!
    if (this.cart().length > 0) {
      const giftCard = this.cartService.getAppliedGiftCard()();
      if (giftCard) {
        return Math.max(0, totalPrice - giftCard.value);
      }
    }
    return totalPrice;

  }



}


