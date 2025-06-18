import { Component, inject, Input, OnInit, SimpleChanges} from '@angular/core';
import { Product } from '../../models/Product';
import { ShoppingCartService } from '../../services/shopping-cart.service';
import { Router, ActivatedRoute } from '@angular/router';
import { ProductService } from '../../services/product.service';
import { Observable } from 'rxjs';
import {Component, inject, Input, OnInit, signal} from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Product, VariantOption } from '../../models/Product';
import { ProductService } from '../../services/product.service';
import {NgForOf, NgIf} from '@angular/common';
import {ShoppingCartService} from '../../services/shopping-cart.service';
import {TranslateModule} from '@ngx-translate/core';
import {ToastrService} from 'ngx-toastr';
import {TranslateModule, TranslateService} from '@ngx-translate/core';
import {NgIf, NgClass} from '@angular/common';
import {UserService} from '../../services/user.service';

@Component({
  selector: 'app-product-details',
  standalone: true,
  imports: [TranslateModule, NgIf, NgClass],
  selector: 'app-product-detail',
  imports: [NgIf, NgForOf, TranslateModule],
  templateUrl: './product-details.component.html',
  styleUrls: ['./product-details.component.scss']
})
export class ProductDetailsComponent implements OnInit {
  product: Product | null = null;
  isAdmin = false;
  stockStatus: string = '';
  private cartService = inject(ShoppingCartService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private productService = inject(ProductService);
  private toastrService = inject(ToastrService);
  private userService = inject(UserService);
  private translateService = inject(TranslateService);

  ngOnInit(): void {
    this.isAdmin = this.userService.hasValidToken() && this.userService.isAdmin();
    const productId = this.route.snapshot.paramMap.get('id');
  public selectedOptions: { [variantId: number]: VariantOption } = {};
  public totalPrice: number = 0;

    if (productId) {
      this.productService.getProductById(+productId).subscribe({
        next: (product: Product) => {
          this.product = product;
          this.updateStockStatus();
        },
        error: (error: any) => {
          console.error('Error loading product:', error);
          // Handle error appropriately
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
    });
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

    console.log()
    return basePrice + variantsPrice;
  }

  public onVariantOptionChange(variantId: number, event: Event): void {
    const selectElement = event.target as HTMLSelectElement | null;
    if (!selectElement) return;

    const optionIndex = selectElement.selectedIndex;

    if (!this.product?.variants) return;

    const variant = this.product.variants.find(v => v.id === variantId);
    if (!variant) return;

    const selectedOption = variant.options[optionIndex];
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

  private loadProduct(id: number): void {
    this.productService.getProductById(id).subscribe({
      next: (product) => {
        console.log('Loaded product:', product);
        this.product = product;
        this.initializeSelectedOptions();
      },
      error: (err) => {
        console.error("Error loading product:", err);
      }
    });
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

  addToCart(): void {
    if (this.product && this.product.stock > 0) {
      this.cartService.addToCart(this.product);
      this.showSuccess('Product added successfully.');
    } else {
      this.toastrService.error('Product is out of stock', 'Error');
    }
  protected addToCart(): void {
    const productWithVariants = {
      ...this.product,
      selectedOptions: this.selectedOptions,
      price: this.getTotalPrice()
    };

    this.cartService.addToCart(productWithVariants);
    this.showSuccess('Product added successfully!');
  }

  showSuccess(message: string): void {
    this.toastrService.success(`<b>${message}</b>`, 'Success!', {
      toastClass: 'custom-toast-class',
      enableHtml: true,
    });
  }
}

