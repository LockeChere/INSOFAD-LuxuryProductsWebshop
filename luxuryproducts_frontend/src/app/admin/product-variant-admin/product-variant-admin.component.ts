import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import {NgFor} from '@angular/common';
import {TranslateModule} from '@ngx-translate/core';
import { CategoryListComponent } from '../../category-list/category-list.component';
import { Product } from '../../models/Product';
import { ProductComponent } from '../../product-list/product/product.component';
import { CategoryService } from '../../services/category.service';
import { ProductService } from '../../services/product.service';
import { AdminProductComponent } from './product/admin-product.component';
import { Router } from '@angular/router';

@Component({
  selector: 'app-variant-admin',
  imports: [ProductComponent, CategoryListComponent, AdminProductComponent, NgFor, TranslateModule],
  templateUrl: './product-variant-admin.component.html',
  styleUrl: './product-variant-admin.component.scss'
})
export class VariantAdminComponent {
  products = signal<Product[]>([]);
  isFetching = signal(false);
  error = signal('');

  private categoryService = inject(CategoryService);
  private productService = inject(ProductService);
  private destroyRef = inject(DestroyRef);
  private router = inject(Router);

  selectedCategory = computed(() => this.categoryService.selectedCategory());

  displayedProducts = computed(() =>
    this.selectedCategory() ? this.selectedCategory()!.products : this.products()
  );

  public ngOnInit(): void {
    this.isFetching.set(true);
    const subscription = this.productService.loadProducts().subscribe({
        next: (products) => {
          this.products.set(products);
        },
        error: (error: Error) => {
          this.error.set(error.message);
        },
        complete: () => {
          this.isFetching.set(false);
        }
      });

    this.destroyRef.onDestroy(() => {
      subscription.unsubscribe();
    })
  }

  goToAdminDashboard(): void {
    this.router.navigate(['/admin']);
  }
}
