import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { GiftCardService } from '../../services/gift-card.service';
import { CategoryService } from '../../services/category.service';
import { GiftCard } from '../../models/GiftCard';
import { Category } from '../../models/Category';
import { Product } from '../../models/Product';

@Component({
  selector: 'app-giftcard-admin',
  standalone: true,
  imports: [CommonModule, TranslateModule, FormsModule],
  templateUrl: './giftcard-admin.component.html',
  styleUrls: ['./giftcard-admin.component.scss']
})
export class GiftcardAdminComponent implements OnInit {
  // Tab management
  activeTab: 'purchased' | 'products' = 'purchased';

  // Purchased gift cards (GiftCard entities)
  purchasedGiftCards: GiftCard[] = [];
  editingPurchasedGiftCard: GiftCard | null = null;
  newPurchasedGiftCard: { value: number, categoryId: number | null } = { value: 0, categoryId: null };
  purchasedGiftCardEditForm: { value: number, used: boolean, categoryId: number | null } = { 
    value: 0, 
    used: false, 
    categoryId: null 
  };

  // Gift card products (Product entities)
  giftCardProducts: Product[] = [];
  editingGiftCardProduct: Product | null = null;
  newGiftCardProduct: { 
    value: number, 
    categoryId: number | null,
    imageUrl?: string,
    stock?: number
  } = { 
    value: 0, 
    categoryId: null,
    imageUrl: 'https://cdn-icons-png.flaticon.com/512/679/679720.png',
    stock: 100
  };
  giftCardProductEditForm: { 
    name?: string, 
    description?: string, 
    price?: number, 
    imageUrl?: string, 
    stock?: number, 
    categoryId?: number | null 
  } = {};

  // Shared
  categories: Category[] = [];
  loading = false;
  error = '';

  constructor(
    private router: Router,
    private giftCardService: GiftCardService,
    private categoryService: CategoryService
  ) { }

  ngOnInit(): void {
    this.loadCategories();
    this.loadPurchasedGiftCards();
    this.loadGiftCardProducts();
  }

  // Tab management
  setActiveTab(tab: 'purchased' | 'products'): void {
    this.activeTab = tab;
    this.cancelEditing();
  }

  // Shared methods
  loadCategories(): void {
    this.categoryService.loadCategories().subscribe({
      next: (data) => {
        this.categories = data;
      },
      error: (err) => {
        this.error = 'Failed to load categories';
        console.error(err);
      }
    });
  }

  cancelEditing(): void {
    this.editingPurchasedGiftCard = null;
    this.editingGiftCardProduct = null;
  }

  // Purchased gift cards methods
  loadPurchasedGiftCards(): void {
    this.loading = true;
    this.giftCardService.getAllPurchasedGiftCards().subscribe({
      next: (data) => {
        this.purchasedGiftCards = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Failed to load purchased gift cards';
        this.loading = false;
        console.error(err);
      }
    });
  }

  createPurchasedGiftCard(): void {
    if (this.newPurchasedGiftCard.value <= 0) {
      this.error = 'Gift card value must be greater than 0';
      return;
    }

    this.loading = true;
    this.giftCardService.createPurchasedGiftCard(this.newPurchasedGiftCard).subscribe({
      next: (data) => {
        this.purchasedGiftCards.push(data);
        this.newPurchasedGiftCard = { value: 0, categoryId: null };
        this.loading = false;
        this.error = '';
      },
      error: (err) => {
        this.error = 'Failed to create purchased gift card';
        this.loading = false;
        console.error(err);
      }
    });
  }

  startEditingPurchasedGiftCard(giftCard: GiftCard): void {
    this.editingPurchasedGiftCard = { ...giftCard };
    this.purchasedGiftCardEditForm = {
      value: giftCard.value,
      used: giftCard.used,
      categoryId: giftCard.category?.id || null
    };
  }

  savePurchasedGiftCard(): void {
    if (!this.editingPurchasedGiftCard) return;

    this.loading = true;
    this.giftCardService.updatePurchasedGiftCard(
      this.editingPurchasedGiftCard.id!, 
      this.purchasedGiftCardEditForm
    ).subscribe({
      next: (data) => {
        const index = this.purchasedGiftCards.findIndex(g => g.id === data.id);
        if (index !== -1) {
          this.purchasedGiftCards[index] = data;
        }
        this.editingPurchasedGiftCard = null;
        this.loading = false;
        this.error = '';
      },
      error: (err) => {
        this.error = 'Failed to update purchased gift card';
        this.loading = false;
        console.error(err);
      }
    });
  }

  deletePurchasedGiftCard(id: number): void {
    if (!confirm('Are you sure you want to delete this purchased gift card?')) return;

    this.loading = true;
    this.giftCardService.deletePurchasedGiftCard(id).subscribe({
      next: () => {
        this.purchasedGiftCards = this.purchasedGiftCards.filter(g => g.id !== id);
        this.loading = false;
        this.error = '';
      },
      error: (err) => {
        this.error = 'Failed to delete purchased gift card';
        this.loading = false;
        console.error(err);
      }
    });
  }

  // Gift card products methods
  loadGiftCardProducts(): void {
    this.loading = true;
    this.giftCardService.getAllGiftCardProducts().subscribe({
      next: (data) => {
        this.giftCardProducts = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Failed to load gift card products';
        this.loading = false;
        console.error(err);
      }
    });
  }

  createGiftCardProduct(): void {
    if (this.newGiftCardProduct.value <= 0) {
      this.error = 'Gift card product value must be greater than 0';
      return;
    }

    this.loading = true;
    this.giftCardService.createGiftCardProduct(this.newGiftCardProduct).subscribe({
      next: (data) => {
        this.giftCardProducts.push(data);
        this.newGiftCardProduct = { 
          value: 0, 
          categoryId: null,
          imageUrl: 'https://cdn-icons-png.flaticon.com/512/679/679720.png',
          stock: 100
        };
        this.loading = false;
        this.error = '';
      },
      error: (err) => {
        this.error = 'Failed to create gift card product';
        this.loading = false;
        console.error(err);
      }
    });
  }

  startEditingGiftCardProduct(product: Product): void {
    this.editingGiftCardProduct = { ...product };
    this.giftCardProductEditForm = {
      name: product.name,
      description: product.description,
      price: product.price,
      imageUrl: product.imageUrl,
      stock: product.stock,
      categoryId: product.category?.id || null
    };
  }

  saveGiftCardProduct(): void {
    if (!this.editingGiftCardProduct) return;

    this.loading = true;
    this.giftCardService.updateGiftCardProduct(
      this.editingGiftCardProduct.id, 
      this.giftCardProductEditForm
    ).subscribe({
      next: (data) => {
        const index = this.giftCardProducts.findIndex(p => p.id === data.id);
        if (index !== -1) {
          this.giftCardProducts[index] = data;
        }
        this.editingGiftCardProduct = null;
        this.loading = false;
        this.error = '';
      },
      error: (err) => {
        this.error = 'Failed to update gift card product';
        this.loading = false;
        console.error(err);
      }
    });
  }

  deleteGiftCardProduct(id: number): void {
    if (!confirm('Are you sure you want to delete this gift card product?')) return;

    this.loading = true;
    this.giftCardService.deleteGiftCardProduct(id).subscribe({
      next: () => {
        this.giftCardProducts = this.giftCardProducts.filter(p => p.id !== id);
        this.loading = false;
        this.error = '';
      },
      error: (err) => {
        this.error = 'Failed to delete gift card product';
        this.loading = false;
        console.error(err);
      }
    });
  }

  goToAdmin() {
    this.router.navigate(['/admin']);
  }
}
