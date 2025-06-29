import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { PromocodeService } from '../../services/promocode.service';
import { OrderService } from '../../services/order.service';
import { Promocode } from '../../models/Promocode';
import { Order } from '../../models/Order';

@Component({
  selector: 'app-promocode-admin',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslateModule],
  templateUrl: './promocode-admin.component.html',
  styleUrls: ['./promocode-admin.component.scss']
})
export class PromocodeAdminComponent implements OnInit {
  promocodes: Promocode[] = [];
  orders: Order[] = [];

  loading = false;
  error = '';

  // Create
  showCreateForm = false;
  newPromocode: Promocode = this.getEmptyPromocode();

  // Edit
  editingPromocode: Promocode | null = null;
  promocodeEditForm: Partial<Promocode> = {};

  // Errors
  codeError = '';
  limitError = '';
  discountError = '';

  constructor(
      private router: Router,
      private promocodeService: PromocodeService,
      private orderService: OrderService
  ) {}

  ngOnInit(): void {
    this.loadPromocodes();
    this.loadOrders();
  }

  goToAdmin(): void {
    this.router.navigate(['/admin']);
  }

  loadPromocodes(): void {
    this.promocodeService.getPromocodes().subscribe({
      next: data => this.promocodes = data,
      error: err => this.error = 'Failed to load promocodes'
    });
  }

  loadOrders(): void {
    this.orderService.getAllOrders().subscribe({
      next: data => {
        this.orders = data.filter(order => order.promocode && order.promocode.code);
      },
      error: err => this.error = 'Failed to load orders'
    });
  }

  toggleCreateForm(): void {
    this.showCreateForm = !this.showCreateForm;
    this.newPromocode = this.getEmptyPromocode();
    this.clearErrors();
  }

  validatePromocode(p: Promocode): boolean {
    this.clearErrors();

    if (!p.code || p.code.length < 6) {
      this.codeError = 'admin.promocode.code-too-short';
      return false;
    }

    if (this.promocodes.some(pc => pc.code === p.code && pc.id !== p.id)) {
      this.codeError = 'admin.promocode.code-duplicate';
      return false;
    }

    if (p.limit < 0) {
      this.limitError = 'admin.promocode.limit-negative';
      return false;
    }

    if (p.discount < 0) {
      this.discountError = 'admin.promocode.discount-negative';
      return false;
    }

    return true;
  }

  createPromocode(): void {
    if (!this.validatePromocode(this.newPromocode)) return;

    this.promocodeService.createPromocode(this.newPromocode).subscribe({
      next: () => {
        this.loadPromocodes();
        this.showCreateForm = false;
      },
      error: err => this.error = 'admin.promocode.create-failed'
    });
  }

  startEditingPromocode(promocode: Promocode): void {
    this.editingPromocode = { ...promocode };
    this.promocodeEditForm = { ...promocode };
    this.clearErrors();
  }

  savePromocode(): void {
    if (!this.editingPromocode) return;

    const updated = { ...this.editingPromocode, ...this.promocodeEditForm } as Promocode;

    if (!this.validatePromocode(updated)) return;

    this.promocodeService.updatePromocode(updated.id, updated).subscribe({
      next: () => {
        this.editingPromocode = null;
        this.loadPromocodes();
      },
      error: () => this.error = 'admin.promocode.update-failed'
    });
  }


  deletePromocode(id: number): void {
    if (!confirm('Are you sure you want to delete this promocode?')) return;

    this.promocodeService.deletePromocode(id).subscribe({
      next: () => this.promocodes = this.promocodes.filter(p => p.id !== id),
      error: () => this.error = 'admin.promocode.delete-failed'
    });
  }

  cancelEditing(): void {
    this.editingPromocode = null;
    this.clearErrors();
  }

  clearErrors(): void {
    this.codeError = '';
    this.limitError = '';
    this.discountError = '';
    this.error = '';
  }

  private getEmptyPromocode(): Promocode {
    return {
      id: 0,
      code: '',
      expirationDate: '',
      limit: 0,
      type: 'percentage',
      discount: 0,
      usageCount: 0,
      lastUsed: '',
      usedBy: [],
      orders: []
    };
  }
}
