import { Component, EventEmitter, inject, Input, OnInit, Output } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { NgForOf, NgIf } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { FormsModule } from '@angular/forms';
import { Product, Variant } from '../../../models/Product';
import { ProductService } from '../../../services/product.service';
import { VariantService } from '../../../services/variant.service';

@Component({
  selector: 'app-product-edit',
  imports: [NgIf, NgForOf, TranslateModule, FormsModule],
  templateUrl: './product-edit.component.html',
  styleUrls: ['./product-edit.component.scss']
})
export class ProductEditComponent implements OnInit {
  @Input({ required: true }) product!: Product;
  @Output() onSave = new EventEmitter<Product>();
  @Output() onClose = new EventEmitter<void>();

  constructor(private variantService: VariantService) {}

  private route = inject(ActivatedRoute);
  private productService = inject(ProductService);
  private nextTempId = -1;
  public newVariantOptionCount = 1;
  public editModalOpen = false;
  newVariant: Variant = {
    sku: '',
    color: '',
    price: 0,
    stock: 0,
    type: '',
    id: 0
  };

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const productId = +params['productId'];
      if (!isNaN(productId)) {
        this.loadProduct(productId);
      } else {
        console.error("Invalid product ID:", params['productId']);
      }
    });
  }

  private loadProduct(id: number): void {
    this.productService.getProductById(id).subscribe({
      next: (product) => {
        console.log('Loaded product:', product);
        this.product = product;
      },
      error: (err) => {
        console.error("Error loading product:", err);
      }
    });
  }

  openEditModal() {
    this.editModalOpen = true;
  }

  closeEditModal() {
    this.editModalOpen = false;
  }

  resetNewVariant() {
  this.newVariant = {
    sku: '',
    color: '',
    price: 0,
    stock: 0,
    type: '',
    id: 0
  };
}

  addVariant(): void {
    const newVariant = {
      sku: '',
      color: '',
      type: '',
      price: 0,
      currency: 'EUR',
      stock: 0,
      id: 0
    };

    this.product.variants.push(newVariant);
  }

  deleteVariant(variantId: number, index: number): void {
    if (!confirm('Are you sure you want to delete this variant?')) return;

    const productId = this.product.id;

    this.variantService.deleteVariant(productId, variantId).subscribe({
      next: () => {
        this.product.variants.splice(index, 1);
      },
      error: (err: any) => {
        console.error('Failed to delete variant', err);
      }
    });
  }

  saveVariants(): void {
    const cleanedVariants = this.product.variants
      .filter(v => v && v.sku && v.sku.trim() !== '');

    this.variantService.updateVariants(this.product.id, cleanedVariants).subscribe({
      next: () => {
        console.log('Variants updated successfully');
        this.closeEditModal();
      },
      error: (error) => {
        console.error('Failed to update variants', error);
      }
    });
  }
}
