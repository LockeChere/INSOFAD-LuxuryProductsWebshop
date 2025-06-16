import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { GiftCardService } from '../services/gift-card.service';
import { GiftCard } from '../models/GiftCard';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.scss'
})
export class AdminComponent implements OnInit {
  giftCards: GiftCard[] = [];
  newGiftCard = { value: 0 };
  editingGiftCard: GiftCard | null = null;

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
      alert('Value must be greater than 0');
      return;
    }

    this.giftCardService.create(this.newGiftCard).subscribe(
      (giftCard) => {
        this.giftCards.push(giftCard);
        this.newGiftCard = { value: 0 };
      },
      (error) => {
        console.error('Error creating gift card:', error);
        alert('Error creating gift card');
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
      alert('Value must be greater than 0');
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
        alert('Error updating gift card');
      }
    );
  }

  deleteGiftCard(id: number): void {
    if (confirm('Are you sure you want to delete this gift card?')) {
      this.giftCardService.delete(id).subscribe(
        () => {
          this.giftCards = this.giftCards.filter(gc => gc.id !== id);
        },
        (error) => {
          console.error('Error deleting gift card:', error);
          alert('Error deleting gift card');
        }
      );
    }
  }
}
