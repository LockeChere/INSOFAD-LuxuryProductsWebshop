import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { OrderService } from '../../services/order.service';
import { UserService } from '../../services/user.service';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { AdminReturnOrder } from '../../models/Order';
import { AdminProductsComponent } from '../admin-products/admin-products.component';
import { AdminOrdersComponent } from '../admin-orders/admin-orders.component';
import { AdminUsersComponent } from '../admin-users/admin-users.component';

@Component({
  selector: 'app-admin-returns',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TranslateModule,
    AdminProductsComponent,
    AdminOrdersComponent,
    AdminUsersComponent
  ],
  templateUrl: './admin-returns.component.html',
  styleUrls: ['./admin-returns.component.scss']
})
export class AdminReturnsComponent implements OnInit {
  returnOrders: AdminReturnOrder[] = [];
  selectedOrder: AdminReturnOrder | null = null;
  selectedPhoto: any = null;
  errorMessage: string | null = null;

  activeTab: 'returns' | 'products' | 'orders' | 'users' = 'returns';

  constructor(
    private orderService: OrderService,
    private userService: UserService,
    private router: Router,
    private toastrService: ToastrService,
    private translateService: TranslateService
  ) {
  }

  ngOnInit(): void {
    this.userService.getIsAdmin().subscribe(isAdmin => {
      if (!isAdmin) {
        this.errorMessage = 'You do not have access to this page. Please check if you are logged in as an admin.';
        return;
      }
      this.loadReturnOrders();
    });
  }

  loadReturnOrders(): void {
    this.orderService.getReturnOrders().subscribe({
      next: (data) => {
        this.returnOrders = data.map(order => ({
          ...order,
          returnReasonText: order.returnReason || '',
          returnStatusText: order.returnStatus || 'PENDING'
        }));
      },
      error: (err) => {
        if (err.status === 403) {
          this.errorMessage = 'You do not have access to this page. Please check if you are logged in as an admin.';
        } else {
          this.errorMessage = 'Failed to load return orders';
        }
      }
    });
  }

  viewDetails(order: AdminReturnOrder): void {
    this.selectedOrder = order;
  }

  closeDetails(): void {
    this.selectedOrder = null;
  }

  viewPhoto(photo: any): void {
    this.selectedPhoto = photo;
  }

  closePhoto(): void {
    this.selectedPhoto = null;
  }

  approveReturn(orderId: number): void {
    if (confirm(this.translateService.instant('returns.confirm-approve'))) {
      this.orderService.updateReturnStatus(orderId, true).subscribe({
        next: () => {
          this.toastrService.success(this.translateService.instant('returns.approve-success'));
          this.loadReturnOrders();
        },
        error: () => {
          this.toastrService.error(this.translateService.instant('returns.approve-error'));
        }
      });
    }
  }

  rejectReturn(orderId: number): void {
    if (confirm(this.translateService.instant('returns.confirm-reject'))) {
      this.orderService.updateReturnStatus(orderId, false).subscribe({
        next: () => {
          this.toastrService.success(this.translateService.instant('returns.reject-success'));
          this.loadReturnOrders();
        },
        error: () => {
          this.toastrService.error(this.translateService.instant('returns.reject-error'));
        }
      });
    }
  }

  setActiveTab(tab: 'returns' | 'products' | 'orders' | 'users') {
    this.activeTab = tab;
  }

  goToAdmin() {
    this.router.navigate(['/admin']);
  }

  getReturnPhotoUrl(photo: any): string {
    return `http://localhost:8080/api/returns/photo/${photo.id}`;
  }
} 