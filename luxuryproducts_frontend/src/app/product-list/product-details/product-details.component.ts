import { Component, inject, OnInit } from '@angular/core';
import { Variant, Product } from '../../models/Product';
import { ShoppingCartService } from '../../services/shopping-cart.service';
import { Router, ActivatedRoute } from '@angular/router';
import { ProductService } from '../../services/product.service';
import { TranslateService } from '@ngx-translate/core';
import { ToastrService } from 'ngx-toastr';
import { UserService } from '../../services/user.service';
import { NgIf, NgForOf, NgClass, CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { CartItem } from '../../models/CartItem';

@Component({
  selector: 'app-product-details',
  standalone: true,
  imports: [CommonModule, NgIf, NgForOf, NgClass, TranslateModule],
  templateUrl: './product-details.component.html',
  styleUrls: ['./product-details.component.scss']
})
export class ProductDetailsComponent implements OnInit {
  product: Product | null = null;
  isAdmin = false;
  stockStatus: string = '';

  selectedVariantId: number | null = null;

  private cartService = inject(ShoppingCartService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private productService = inject(ProductService);
  private toastrService = inject(ToastrService);
  private userService = inject(UserService);
  private translateService = inject(TranslateService);

  ngOnInit(): void {
    this.isAdmin = this.userService.hasValidToken() && this.userService.isAdmin();

    const productId = this.route.snapshot.paramMap.get('productId');
    if (productId) {
      this.productService.getProductById(+productId).subscribe({
        next: (product: Product) => {
          this.product = product;
          if (this.product.variants.length > 0) {
            this.selectedVariantId = this.product.variants[0].id;
          }
          this.updateStockStatus();
        },
        error: (error: any) => {
          console.error('Error loading product:', error);
        }
      });
    }
  }

  get selectedVariant(): Variant | null {
    if (!this.product || this.selectedVariantId === null) return null;
    return this.product.variants.find(v => v.id === this.selectedVariantId) ?? null;
  }

  get displayPrice(): number {
    if (this.selectedVariant) {
      return this.selectedVariant.price;
    }
    return this.product?.price ?? 0;
  }

  get displayStock(): number {
    if (this.selectedVariant) {
      return this.selectedVariant.stock;
    }
    return this.product?.stock ?? 0;
  }

  onVariantChange(event: Event): void {
    const selectElement = event.target as HTMLSelectElement;
    this.selectedVariantId = Number(selectElement.value);
    this.updateStockStatus();
  }

  private updateStockStatus(): void {
    if (!this.product) return;

    let stock = this.displayStock;

    if (this.isAdmin) {
      if (stock === 0) {
        this.translateService.get('product.out-of-stock').subscribe(status => {
          this.stockStatus = status;
        });
      } else if (stock <= 5) {
        this.translateService.get('product.low-stock').subscribe(status => {
          this.stockStatus = `${status}: ${stock}`;
        });
      } else {
        this.translateService.get('product.in-stock').subscribe(status => {
          this.stockStatus = `${status}: ${stock}`;
        });
      }
    } else {
      // For non-admin users you might want to show something else or nothing
      this.stockStatus = stock > 0 ? '' : this.translateService.instant('product.out-of-stock');
    }
  }

  addToCart(): void {
  if (this.product && this.displayStock > 0 && (this.product.variants?.length === 0 || this.selectedVariant)) {
    const cartItem: CartItem = {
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

  showSuccess(message: string): void {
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
