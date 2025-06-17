import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { GiftCardService } from '../services/gift-card.service';
import { GiftCard } from '../models/GiftCard';
import { TranslateModule, TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslateModule],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.scss'
})
export class AdminComponent implements OnInit {
  giftCards: GiftCard[] = [];
  newGiftCard = { value: 0 };
  editingGiftCard: GiftCard | null = null;
  private translateService = inject(TranslateService);

  constructor(private giftCardService: GiftCardService) {}

  ngOnInit(): void {
    this.loadGiftCards();
  }

  loadGiftCards(): void {
    this.giftCardService.getAllForAdmin().subscribe(
      (giftCards) => {
        this.giftCards = giftCards;
      },
      (error) => {
        console.error('Error loading gift cards:', error);
      }
    );
  }

  createGiftCard(): void {
    if (this.newGiftCard.value <= 0) {
      this.translateService.get('admin.value-greater-than-zero').subscribe((res: string) => {
        alert(res);
      });
      return;
    }

    this.giftCardService.create(this.newGiftCard).subscribe(
      (giftCard) => {
        this.giftCards.push(giftCard);
        this.newGiftCard = { value: 0 };
      },
      (error) => {
        console.error('Error creating gift card:', error);
        this.translateService.get('admin.error-creating').subscribe((res: string) => {
          alert(res);
        });
      }
    );
  }

  startEditing(giftCard: GiftCard): void {
    this.editingGiftCard = { ...giftCard };
  }

  cancelEditing(): void {
    this.editingGiftCard = null;
  }

  updateGiftCard(): void {
    if (!this.editingGiftCard) return;

    if (this.editingGiftCard.value <= 0) {
      this.translateService.get('admin.value-greater-than-zero').subscribe((res: string) => {
        alert(res);
      });
      return;
    }

    this.giftCardService.update(this.editingGiftCard.id!, {
      value: this.editingGiftCard.value,
      used: this.editingGiftCard.used
    }).subscribe(
      (updatedGiftCard) => {
        const index = this.giftCards.findIndex(gc => gc.id === updatedGiftCard.id);
        if (index !== -1) {
          this.giftCards[index] = updatedGiftCard;
        }
        this.editingGiftCard = null;
      },
      (error) => {
        console.error('Error updating gift card:', error);
        this.translateService.get('admin.error-updating').subscribe((res: string) => {
          alert(res);
        });
      }
    );
  }

  deleteGiftCard(id: number): void {
    this.translateService.get('admin.confirm-delete').subscribe((confirmMessage: string) => {
      if (confirm(confirmMessage)) {
        this.giftCardService.delete(id).subscribe(
          () => {
            this.giftCards = this.giftCards.filter(gc => gc.id !== id);
          },
          (error) => {
            console.error('Error deleting gift card:', error);
            this.translateService.get('admin.error-deleting').subscribe((errorMessage: string) => {
              alert(errorMessage);
            });
          }
        );
      }
    });
  }
}
