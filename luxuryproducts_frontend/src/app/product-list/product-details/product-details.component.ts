import { Component, inject, OnInit } from '@angular/core';
import { Product, VariantOption } from '../../models/Product';
import { ShoppingCartService } from '../../services/shopping-cart.service';
import { Router, ActivatedRoute } from '@angular/router';
import { ProductService } from '../../services/product.service';
import { TranslateService } from '@ngx-translate/core';
import { ToastrService } from 'ngx-toastr';
import { UserService } from '../../services/user.service';
import { NgIf, NgForOf, NgClass } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-product-details',
  standalone: true,
  imports: [NgIf, NgForOf, NgClass, TranslateModule],
  templateUrl: './product-details.component.html',
  styleUrls: ['./product-details.component.scss']
})
export class ProductDetailsComponent implements OnInit {
  product: Product | null = null;
  isAdmin = false;
  stockStatus: string = '';
  public selectedOptions: { [variantId: number]: VariantOption } = {};
  public totalPrice: number = 0;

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
          this.initializeSelectedOptions();
          this.updateStockStatus();
        },
        error: (error: any) => {
          console.error('Error loading product:', error);
        }
      });
    }
  }

  private updateStockStatus(): void {
    if (!this.product) return;
    if (this.isAdmin) {
      if (this.product.stock === 0) {
        this.translateService.get('product.out-of-stock').subscribe(status => {
          this.stockStatus = status;
        });
      } else if (this.product.stock <= 5) {
        this.translateService.get('product.low-stock').subscribe(status => {
          this.stockStatus = `${status}: ${this.product!.stock}`;
        });
      } else {
        this.translateService.get('product.in-stock').subscribe(status => {
          this.stockStatus = `${status}: ${this.product!.stock}`;
        });
      }
    }
  }

  private updateTotalPrice(): void {
    if (!this.product) {
      this.totalPrice = 0;
      return;
    }
    const basePrice = this.product.price;
    const variantsPrice = Object.values(this.selectedOptions).reduce(
      (sum, option) => sum + (option?.price || 0),
      0
    );
    this.totalPrice = basePrice + variantsPrice;
  }

  public getTotalPrice(): number {
    if (!this.product) return 0;
    const basePrice = this.product.price;
    const variantsPrice = Object.values(this.selectedOptions).reduce(
      (sum, option) => sum + (option?.price || 0),
      0
    );
    return basePrice + variantsPrice;
  }

  public onVariantOptionChange(variantId: number, event: Event): void {
    const selectElement = event.target as HTMLSelectElement | null;
    if (!selectElement) return;
    const selectedOptionId = +selectElement.value;
    if (!this.product?.variants) return;
    const variant = this.product.variants.find(v => v.id === variantId);
    if (!variant) return;
    const selectedOption = variant.options.find(opt => opt.id === selectedOptionId);
    if (selectedOption) {
      this.selectedOptions[variantId] = selectedOption;
      this.updateTotalPrice();
    }
  }

  private initializeSelectedOptions(): void {
    if (!this.product?.variants) return;
    this.selectedOptions = {};
    this.product.variants.forEach(variant => {
      if (variant.options && variant.options.length > 0) {
        this.selectedOptions[variant.id] = variant.options[0];
      }
    });
    this.updateTotalPrice();
  }

  addToCart(): void {
    if (this.product && this.product.stock > 0) {
      const productWithVariants = {
        ...this.product,
        selectedOptions: this.selectedOptions,
        price: this.getTotalPrice()
      };
      this.cartService.addToCart(productWithVariants);
      this.showSuccess('Product added successfully!');
    } else {
      this.toastrService.error('Product is out of stock', 'Error');
    }
  }

  showSuccess(message: string): void {
    this.toastrService.success(`<b>${message}</b>`, 'Success!', {
      toastClass: 'custom-toast-class',
      enableHtml: true,
    });
  }
}
