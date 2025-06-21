import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { GiftCardService } from '../../services/gift-card.service';
import { CategoryService } from '../../services/category.service';
import { GiftCard } from '../../models/GiftCard';
import { Category } from '../../models/Category';

@Component({
  selector: 'app-giftcard-admin',
  standalone: true,
  imports: [CommonModule, TranslateModule, FormsModule],
  templateUrl: './giftcard-admin.component.html',
  styleUrls: ['./giftcard-admin.component.scss']
})
export class GiftcardAdminComponent implements OnInit {
  giftCards: GiftCard[] = [];
  categories: Category[] = [];
  loading = false;
  error = '';

  // For creating a new gift card
  newGiftCard: { value: number, categoryId: number | null } = { value: 0, categoryId: null };

  // For editing a gift card
  editingGiftCard: GiftCard | null = null;
  editForm: { value: number, used: boolean, categoryId: number | null } = { value: 0, used: false, categoryId: null };

  constructor(
    private router: Router,
    private giftCardService: GiftCardService,
    private categoryService: CategoryService
  ) { }

  ngOnInit(): void {
    this.loadGiftCards();
    this.loadCategories();
  }

  loadGiftCards(): void {
    this.loading = true;
    this.giftCardService.getAllForAdmin().subscribe({
      next: (data) => {
        this.giftCards = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Failed to load gift cards';
        this.loading = false;
        console.error(err);
      }
    });
  }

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

  createGiftCard(): void {
    if (this.newGiftCard.value <= 0) {
      this.error = 'Gift card value must be greater than 0';
      return;
    }

    this.loading = true;
    this.giftCardService.create(this.newGiftCard).subscribe({
      next: (data) => {
        this.giftCards.push(data);
        this.newGiftCard = { value: 0, categoryId: null };
        this.loading = false;
        this.error = '';
      },
      error: (err) => {
        this.error = 'Failed to create gift card';
        this.loading = false;
        console.error(err);
      }
    });
  }

  startEditing(giftCard: GiftCard): void {
    this.editingGiftCard = { ...giftCard };
    this.editForm = {
      value: giftCard.value,
      used: giftCard.used,
      categoryId: giftCard.category?.id || null
    };
  }

  cancelEditing(): void {
    this.editingGiftCard = null;
  }

  saveGiftCard(): void {
    if (!this.editingGiftCard) return;

    this.loading = true;
    this.giftCardService.update(this.editingGiftCard.id!, this.editForm).subscribe({
      next: (data) => {
        const index = this.giftCards.findIndex(g => g.id === data.id);
        if (index !== -1) {
          this.giftCards[index] = data;
        }
        this.editingGiftCard = null;
        this.loading = false;
        this.error = '';
      },
      error: (err) => {
        this.error = 'Failed to update gift card';
        this.loading = false;
        console.error(err);
      }
    });
  }

  deleteGiftCard(id: number): void {
    if (!confirm('Are you sure you want to delete this gift card?')) return;

    this.loading = true;
    this.giftCardService.delete(id).subscribe({
      next: () => {
        this.giftCards = this.giftCards.filter(g => g.id !== id);
        this.loading = false;
        this.error = '';
      },
      error: (err) => {
        this.error = 'Failed to delete gift card';
        this.loading = false;
        console.error(err);
      }
    });
  }

  goToAdmin() {
    this.router.navigate(['/admin']);
  }
}
