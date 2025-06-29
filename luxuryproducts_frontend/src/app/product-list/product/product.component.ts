import { Component, inject, Input, OnInit, SimpleChanges} from '@angular/core';
import { Product, Variant } from '../../models/Product';
import { ShoppingCartService } from '../../services/shopping-cart.service';
import { Router, ActivatedRoute } from '@angular/router';
import { ProductService } from '../../services/product.service';
import { Observable } from 'rxjs';
import {ToastrService} from 'ngx-toastr';
import {TranslateModule, TranslateService} from '@ngx-translate/core';
import {NgClass} from '@angular/common';
import {UserService} from '../../services/user.service';

@Component({
  selector: 'app-product',
  standalone: true,
  imports: [TranslateModule, NgClass],
  templateUrl: './product.component.html',
  styleUrls: ['./product.component.scss']
})
export class ProductComponent implements OnInit {
  @Input() product!: Product;
  isAdmin = false;
  stockStatus: string = '';
  private cartService = inject(ShoppingCartService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private productService = inject(ProductService);
  private toastrService = inject(ToastrService);
  private userService = inject(UserService);
  private translateService = inject(TranslateService);
  public selectedVariantId: number | null = null;

  ngOnInit(): void {
    this.isAdmin = this.userService.hasValidToken() && this.userService.isAdmin();
    this.updateStockStatus();
  }

  get selectedVariant(): Variant | null {
    if (!this.product || this.selectedVariantId === null) return null;
    return this.product.variants.find(v => v.id === this.selectedVariantId) ?? null;
  }

  get displayStock(): number {
    if (this.selectedVariant) {
      return this.selectedVariant.stock;
    }
    return this.product?.stock ?? 0;
  }

  private updateStockStatus(): void {
    if (this.isAdmin) {
      if (this.product.stock === 0) {
        this.translateService.get('product.out-of-stock').subscribe(status => {
          this.stockStatus = status;
        });
      } else if (this.product.stock <= 5) {
        this.translateService.get('product.low-stock').subscribe(status => {
          this.stockStatus = `${status}: ${this.product.stock}`;
        });
      } else {
        this.translateService.get('product.in-stock').subscribe(status => {
          this.stockStatus = `${status}: ${this.product.stock}`;
        });
      }
    } else {
      if (this.product.stock === 0) {
        this.translateService.get('product.out-of-stock').subscribe(status => {
          this.stockStatus = status;
        });
      } else if (this.product.stock <= 5) {
        this.translateService.get('product.low-stock').subscribe(status => {
          this.stockStatus = status;
        });
      } else {
        this.translateService.get('product.in-stock').subscribe(status => {
          this.stockStatus = status;
        });
      }
    }
  }

  addToCart(event?: Event): void {
    if (event) {
      event.stopPropagation();
    }
    const hasVariants = this.product?.variants && this.product.variants.length > 0;
    if (hasVariants && !this.selectedVariant) {
      const firstAvailable = this.product.variants.find(v => v.stock > 0);
      if (firstAvailable) {
        this.selectedVariantId = firstAvailable.id;
      }
    }
    const variantSelected = !hasVariants || !!this.selectedVariant;

    if (this.product && this.displayStock > 0 && variantSelected) {
      const cartItem = {
        product: this.product,
        variant: this.selectedVariant ?? undefined,
        quantity: 1
      };
      this.cartService.addToCart(cartItem);
      this.showSuccess('Product added successfully!');
    } else {
      this.toastrService.error('Product is out of stock or variant not selected', 'Error');
    }
  }

  protected goToProduct(productId: number): void {
    this.router.navigate(['/products/' + productId]);
  }

  protected showSuccess(message: string): void {
    this.toastrService.success(`<b>${message}</b>`, 'Success!', {
      toastClass: 'custom-toast-class',
      enableHtml: true,
    });
  }

  getImageUrl(imageUrl: string): string {
    if (!imageUrl) return '';
    if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
      return imageUrl;
    }
    return 'http://localhost:8080/api' + imageUrl;
  }
}
