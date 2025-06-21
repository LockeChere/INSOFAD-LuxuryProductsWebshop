import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { OrderService } from '../../services/order.service';
import { Order, OrderStatus, ReturnStatus } from '../../models/Order';
import { TranslateModule } from '@ngx-translate/core';
import { UserService } from '../../services/user.service';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { TranslateService } from '@ngx-translate/core';

interface AdminReturnOrder extends Order {
  status: OrderStatus;
  returnStatus: ReturnStatus;
}

@Component({
  selector: 'app-admin-returns',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslateModule],
  templateUrl: './admin-returns.component.html',
  styleUrls: ['./admin-returns.component.scss']
})
export class AdminReturnsComponent implements OnInit {
  returnOrders: AdminReturnOrder[] = [];
  selectedOrder: AdminReturnOrder | null = null;
  selectedPhoto: any = null;
  errorMessage: string | null = null;

  constructor(
    private orderService: OrderService,
    private userService: UserService,
    private router: Router,
    private toastrService: ToastrService,
    private translateService: TranslateService
  ) {
    // Check admin status
    const role = localStorage.getItem('role');
    if (role !== 'ROLE_ADMIN') {
      this.router.navigate(['/']);
    }
  }

  ngOnInit(): void {
    this.loadReturnOrders();
  }

  loadReturnOrders(): void {
    this.errorMessage = null;
    this.orderService.getReturnOrders().subscribe({
      next: (orders) => {
        console.log('Received orders:', orders); // Debug log
        this.returnOrders = orders.map(order => {
          console.log('Order user object:', order.user); // Debug log for each order's user
          return {
            ...order,
            status: order.status || 'PENDING',
            returnStatus: order.returnStatus || 'PENDING'
          };
        }) as AdminReturnOrder[];
      },
      error: (error) => {
        this.errorMessage = 'Error loading return orders';
        if (error.status === 401) {
          this.errorMessage = 'You are not logged in or your session has expired';
          this.userService.logout();
          this.router.navigate(['/login']);
        } else if (error.status === 403) {
          this.errorMessage = 'You do not have access to this page. Please check if you are logged in as admin';
        }
      }
    });
  }

  onViewDetails(order: AdminReturnOrder): void {
    this.selectedOrder = order;
  }

  onApproveReturn(orderId: number): void {
    if (confirm(this.translateService.instant('confirm-approve'))) {
      this.orderService.updateReturnStatus(orderId, true).subscribe({
        next: (order) => {
          this.toastrService.success(this.translateService.instant('approve-success'));
          this.loadReturnOrders();
        },
        error: (error) => {
          this.toastrService.error(this.translateService.instant('approve-error'));
          console.error('Error approving return:', error);
        }
      });
    }
  }

  onRejectReturn(orderId: number): void {
    if (confirm(this.translateService.instant('confirm-reject'))) {
      this.orderService.updateReturnStatus(orderId, false).subscribe({
        next: (order) => {
          this.toastrService.success(this.translateService.instant('reject-success'));
          this.loadReturnOrders();
        },
        error: (error) => {
          this.toastrService.error(this.translateService.instant('reject-error'));
          console.error('Error rejecting return:', error);
        }
      });
    }
  }

  openPhoto(photo: any): void {
    this.selectedPhoto = photo;
  }

  calculateTotal(order: AdminReturnOrder): number {
    return order.orderItems.reduce((total, item) => total + (item.price * item.quantity), 0);
  }

  hasReturnPhotos(order: AdminReturnOrder): boolean {
    return Array.isArray(order.returnPhotos) && order.returnPhotos.length > 0;
  }

  // Add a helper method to safely get user email
  getUserEmail(user: any): string {
    if (!user) return '';
    if (typeof user === 'string') return user;
    if (typeof user === 'object') {
      if (user.email) return user.email;
      if (user.userEmail) return user.userEmail;
      console.log('User object structure:', user); // Debug log for user object
    }
    return '';
  }
} 