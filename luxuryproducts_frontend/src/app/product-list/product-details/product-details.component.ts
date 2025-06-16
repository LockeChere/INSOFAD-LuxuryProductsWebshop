import {Component, inject, Input, OnInit, signal} from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Product, VariantOption } from '../../models/Product';
import { ProductService } from '../../services/product.service';
import {NgForOf, NgIf} from '@angular/common';
import {ShoppingCartService} from '../../services/shopping-cart.service';
import {TranslateModule} from '@ngx-translate/core';
import {ToastrService} from 'ngx-toastr';

@Component({
  selector: 'app-product-detail',
  imports: [NgIf, NgForOf, TranslateModule],
  templateUrl: './product-details.component.html',
  styleUrls: ['./product-details.component.scss']
})
export class ProductDetailComponent implements OnInit {
  @Input({required: true}) product!: Product;

  private route = inject(ActivatedRoute);
  private productService = inject(ProductService);
  private cartService = inject(ShoppingCartService);
  private toastrService = inject(ToastrService);
  public selectedOptions: { [variantId: number]: VariantOption } = {};
  public totalPrice: number = 0;

  public ngOnInit(): void {
    this.route.params.subscribe(params => {
      const productId = +params['productId'];
      if (!isNaN(productId)) {
        this.loadProduct(productId);
      } else {
        console.error("Invalid product ID:", params['productId']);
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

  protected showSuccess(message: string): void {
    this.toastrService.success(`<b>${message}</b>`, 'Success!', {
      toastClass: 'custom-toast-class',
      enableHtml: true,
    });
  }
}

