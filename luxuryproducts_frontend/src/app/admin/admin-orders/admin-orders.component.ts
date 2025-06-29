import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {OrderService} from '../../services/order.service';
import {Order, OrderStatus} from '../../models/Order';
import {TranslateModule} from '@ngx-translate/core';
import {UserService} from '../../services/user.service';
import {Router} from '@angular/router';
import {ToastrService} from 'ngx-toastr';

interface AdminOrder extends Order {
  status: OrderStatus;
}

@Component({
  selector: 'app-admin-orders',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslateModule],
  template: `
    <div class="admin-orders">
      <h2>{{ 'admin.manage-orders' | translate }}</h2>
      
      <div class="orders-list">
        <table>
          <thead>
            <tr>
              <th>{{ 'admin.order.id' | translate }}</th>
              <th>{{ 'admin.order.user' | translate }}</th>
              <th>{{ 'admin.order.date' | translate }}</th>
              <th>{{ 'admin.order.status' | translate }}</th>
              <th>{{ 'admin.order.total' | translate }}</th>
              <th>{{ 'admin.order.actions' | translate }}</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let order of orders">
              <td>{{order.id}}</td>
              <td>{{order.user.email}}</td>
              <td>{{order.orderDate | date}}</td>
              <td>
                <select [(ngModel)]="order.status" (change)="onStatusChange(order)">
                  <option value="PENDING">{{ 'admin.order.statuses.pending' | translate }}</option>
                  <option value="PROCESSING">{{ 'admin.order.statuses.processing' | translate }}</option>
                  <option value="SHIPPED">{{ 'admin.order.statuses.shipped' | translate }}</option>
                  <option value="DELIVERED">{{ 'admin.order.statuses.delivered' | translate }}</option>
                  <option value="CANCELLED">{{ 'admin.order.statuses.cancelled' | translate }}</option>
                </select>
              </td>
              <td>{{calculateTotal(order) | currency}}</td>
              <td>
                <button (click)="onViewDetails(order)">{{ 'admin.order.view-details' | translate }}</button>
                <button *ngIf="order.status === 'PENDING'" 
                        (click)="onCancelOrder(order.id)" 
                        class="delete">{{ 'admin.order.cancel' | translate }}</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Order Details Modal -->
      <div class="modal" *ngIf="selectedOrder">
        <div class="modal-content">
          <h3>{{ 'admin.order.view-details' | translate }}</h3>
          <div class="order-details">
            <p><strong>{{ 'admin.order.id' | translate }}:</strong> {{selectedOrder.id}}</p>
            <p><strong>{{ 'admin.order.user' | translate }}:</strong> {{selectedOrder.user.email}}</p>
            <p><strong>{{ 'admin.order.date' | translate }}:</strong> {{selectedOrder.orderDate | date}}</p>
            <p><strong>{{ 'admin.order.status' | translate }}:</strong> {{selectedOrder.status}}</p>
            <p><strong>{{ 'orders.address' | translate }}:</strong> {{selectedOrder.shippingAddress}}</p>
            
            <h4>{{ 'orders.items' | translate }}</h4>
            <table>
              <thead>
                <tr>
                  <th>{{ 'admin.product.name' | translate }}</th>
                  <th>{{ 'cart.amount' | translate }}</th>
                  <th>{{ 'admin.product.price' | translate }}</th>
                  <th>{{ 'admin.order.total' | translate }}</th>
                </tr>
              </thead>
              <tbody>
                <tr *ngFor="let item of selectedOrder.orderItems">
                  <td>{{item.productName}}</td>
                  <td>{{item.quantity}}</td>
                  <td>{{item.price | currency}}</td>
                  <td>{{item.price * item.quantity | currency}}</td>
                </tr>
              </tbody>
            </table>
            
            <div class="modal-actions">
              <button (click)="selectedOrder = null">{{ 'header.cancel' | translate }}</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .admin-orders {
      padding: 20px;
    }

    table {
      width: 100%;
      border-collapse: collapse;
      margin-top: 20px;
    }

    th, td {
      padding: 12px;
      text-align: left;
      border-bottom: 1px solid #ddd;
    }

    th {
      background-color: #f8f9fa;
      font-weight: bold;
    }

    tr:hover {
      background-color: #f5f5f5;
    }

    select {
      padding: 6px;
      border: 1px solid #ddd;
      border-radius: 4px;
    }

    button {
      background: #007bff;
      color: white;
      border: none;
      padding: 8px 16px;
      border-radius: 4px;
      cursor: pointer;
      margin-right: 8px;
    }

    button:hover {
      background: #0056b3;
    }

    button.delete {
      background: #dc3545;
    }

    button.delete:hover {
      background: #c82333;
    }

    .modal {
      position: fixed;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: rgba(0, 0, 0, 0.5);
      display: flex;
      justify-content: center;
      align-items: center;
    }

    .modal-content {
      background: white;
      padding: 20px;
      border-radius: 4px;
      max-width: 800px;
      width: 90%;
      max-height: 90vh;
      overflow-y: auto;
    }

    .order-details {
      margin-top: 20px;
    }

    .modal-actions {
      margin-top: 20px;
      text-align: right;
    }
  `]
})
export class AdminOrdersComponent implements OnInit {
  orders: AdminOrder[] = [];
  selectedOrder: AdminOrder | null = null;
  errorMessage: string | null = null;

  constructor(
    private orderService: OrderService,
    private userService: UserService,
    private router: Router,
    private toastrService: ToastrService
  ) {
    console.log('AdminOrdersComponent initialized');
    // Check admin status
    const role = localStorage.getItem('role');
    console.log('Current user role:', role);
    if (role !== 'ROLE_ADMIN') {
      console.error('User is not an admin, redirecting...');
      this.router.navigate(['/']);
    }
  }

  ngOnInit(): void {
    console.log('AdminOrdersComponent ngOnInit');
    // Check token
    const token = this.userService.getToken();
    console.log('Auth token present:', !!token);
    
    this.loadOrders();
  }

  loadOrders(): void {
    this.errorMessage = null;
    const token = this.userService.getToken();
    const isAdmin = this.userService.isAdmin();
    if (isAdmin) {
      this.orderService.getAllOrders().subscribe({
        next: (orders) => {
          this.orders = orders.map(order => ({ ...order, status: order.status || 'PENDING' })) as AdminOrder[];
        },
        error: (error) => {
          this.errorMessage = 'Er is een fout opgetreden bij het laden van de bestellingen.';
          if (error.status === 401) {
            this.errorMessage = 'Je bent niet ingelogd of je sessie is verlopen.';
            this.userService.logout();
            this.router.navigate(['/login']);
          } else if (error.status === 403) {
            this.errorMessage = 'Je hebt geen toegang tot deze pagina. Controleer of je bent ingelogd als admin.';
          }
        }
      });
    } else {
      const userId = this.userService.getUserId();
      if (userId) {
        this.orderService.fetchOrdersByUserId(userId).subscribe((orders) => {
          this.orders = orders.map(order => ({ ...order, status: order.status || 'PENDING' })) as AdminOrder[];
        }, (err) => {
          this.errorMessage = 'Er is een fout opgetreden bij het laden van je bestellingen.';
        });
      } else {
        this.errorMessage = 'Je bent niet ingelogd.';
      }
    }
  }

  onStatusChange(order: AdminOrder) {
    // Store the old status in case we need to revert
    const oldStatus = order.status;
    
    this.orderService.updateOrderStatus(order.id, order.status).subscribe({
      next: (response) => {
        // Ensure we have a valid response
        if (!response) {
          this.showError('Failed to update order status: Empty response from server');
          this.revertStatus(order.id, oldStatus);
          return;
        }

        // Check if the response has the expected structure
        if (typeof response !== 'object') {
          this.showError('Failed to update order status: Invalid response type');
          this.revertStatus(order.id, oldStatus);
          return;
        }

        // Update the order in the local array
        const index = this.orders.findIndex(o => o.id === order.id);
        if (index !== -1) {
          this.orders[index] = { ...this.orders[index], status: response.status };
        }
      },
      error: (error) => {
        this.showError('Failed to update order status');
        this.revertStatus(order.id, oldStatus);
      }
    });
  }

  private revertStatus(orderId: number, oldStatus: OrderStatus): void {
    const index = this.orders.findIndex(o => o.id === orderId);
    if (index !== -1) {
      this.orders[index] = { ...this.orders[index], status: oldStatus };
    }
  }

  private showSuccess(message: string): void {
    this.toastrService.success(message);
  }

  private showError(message: string): void {
    this.toastrService.error(message);
  }

  onViewDetails(order: AdminOrder): void {
    this.selectedOrder = order;
  }

  onCancelOrder(orderId: number): void {
    if (confirm('Are you sure you want to cancel this order?')) {
      this.orderService.cancelOrder(orderId).subscribe((cancelledOrder: any) => {
        const index = this.orders.findIndex(o => o.id === orderId);
        if (index !== -1) {
          const updatedOrder: AdminOrder = { ...cancelledOrder, status: cancelledOrder.status as OrderStatus };
          this.orders[index] = updatedOrder;
          this.toastrService.success('Order cancelled successfully');
        }
      }, (error) => {
        this.toastrService.error('Failed to cancel order');
        this.loadOrders();
      });
    }
  }

  calculateTotal(order: AdminOrder): number {
    return order.orderItems.reduce((total, item) => total + (item.price * item.quantity), 0);
  }
} 