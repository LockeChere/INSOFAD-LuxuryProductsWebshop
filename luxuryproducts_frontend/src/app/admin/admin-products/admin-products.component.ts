import {Component, OnInit, OnDestroy} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {ProductService} from '../../services/product.service';
import {Product} from '../../models/Product';
import {TranslateModule} from '@ngx-translate/core';
import {Subscription} from 'rxjs';

@Component({
  selector: 'app-admin-products',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslateModule],
  templateUrl: './admin-products.component.html',
  styleUrls: ['./admin-products.component.scss']
})
export class AdminProductsComponent implements OnInit, OnDestroy {
  products: Product[] = [];
  filteredProducts: Product[] = [];
  categories: { id: number; name: string; }[] = [];
  newProduct: Partial<Product> = {};
  private subscriptions = new Subscription();

  constructor(private productService: ProductService) {}

  ngOnInit(): void {
    this.loadProducts();
    this.loadCategories();
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }

  loadProducts(): void {
    const subscription = this.productService.loadProducts().subscribe({
      next: (products: Product[]) => {
        this.products = products;
        this.filteredProducts = products;
      },
      error: (error: any) => {
        console.error('Error loading products:', error);
        // Handle error appropriately
      }
    });
    this.subscriptions.add(subscription);
  }

  loadCategories(): void {
    // TODO: Implement category loading
    this.categories = [
      { id: 1, name: 'Electronics' },
      { id: 2, name: 'Clothing' },
      { id: 3, name: 'Accessories' }
    ];
  }

  onAddProduct(): void {
    // TODO: Implement product addition
    console.log('Adding product:', this.newProduct);
  }

  onEditProduct(product: Product): void {
    // TODO: Implement product editing
    console.log('Editing product:', product);
  }

  onDeleteProduct(productId: number): void {
    // TODO: Implement product deletion
    console.log('Deleting product:', productId);
  }
} 