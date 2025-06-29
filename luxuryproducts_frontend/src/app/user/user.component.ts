import {Component, inject, Input, OnInit, signal} from '@angular/core';
import {UserService} from '../services/user.service';
import {ActivatedRoute, RouterModule} from '@angular/router';
import {CustomUser} from '../models/CustomUser';
import {NgFor, NgIf, NgClass} from '@angular/common';
import {OrderService} from '../services/order.service';
import {Order} from '../models/Order';
import {TranslatePipe} from '@ngx-translate/core';
import {ToastrService} from 'ngx-toastr';
import {HttpErrorResponse} from '@angular/common/http';
import {Router} from '@angular/router';
import {TranslateService} from '@ngx-translate/core';

/**
 * Component voor het weergeven en beheren van gebruikersgegevens en bestellingen
 * Toont gebruikersinformatie en een lijst van bestellingen met retour mogelijkheden
 */
@Component({
  selector: 'app-user',
  standalone: true,
  imports: [NgIf, TranslatePipe, NgFor, RouterModule, NgClass],
  templateUrl: './user.component.html',
  styleUrls: ['./user.component.scss']
})
export class UserComponent implements OnInit {
  user: CustomUser | null = null;
  error: string | null = null;

  private userService = inject(UserService);
  private route = inject(ActivatedRoute);
  private orderService = inject(OrderService);
  private toastrService = inject(ToastrService);
  private router = inject(Router);
  private translateService = inject(TranslateService);

  userOrders = signal<Order[]>([]);
  orders: Order[] = [];

  /**
   * Initialiseert de component en laadt de bestellingen van de gebruiker
   */
  public ngOnInit(): void {
    this.route.params.subscribe((params) => {
      const userId = +params['userId'];
      if (!isNaN(userId)) {
        this.loadUser(userId);
        this.loadOrdersByUserId();
      } else {
        console.error("Not logged in");
      }
    });
  }

  private loadUser(id: number): void {
    this.userService.getUserById(id).subscribe({
      next: (user: CustomUser) => {
        this.user = user;
      },
      error: (error: Error) => {
        console.error("Error loading product:", error);
      }
    });
  }

  /**
   * Laadt alle bestellingen van de huidige gebruiker
   */
  protected loadOrdersByUserId(): void {
    const userId = this.userService.getUserId();

    if (!userId) {
      console.log('No user ID found');
      return;
    }

    console.log('Loading orders for user ID:', userId);
    this.error = null;
    this.orderService.fetchOrdersByUserId(userId).subscribe({
      next: (orders: Order[]) => {
        console.log('Full orders data:', JSON.stringify(orders, null, 2));
        this.userOrders.set(orders);
      },
      error: (err: HttpErrorResponse) => {
        if (err.status === 401) {
          this.translateService.get('error.session_expired').subscribe((res: string) => {
            this.error = res;
          });
          this.userService.logout();
          this.router.navigate(['/login']);
        } else if (err.status === 403) {
          this.translateService.get('error.no_permission_orders').subscribe((res: string) => {
            this.error = res;
          });
        } else {
          this.translateService.get('error.no_orders').subscribe((res: string) => {
            this.error = res;
          });
        }
      }
    });
  }

  /**
   * Controleert of een bestelling in aanmerking komt voor retour
   * Een bestelling is alleen retourneerbaar binnen 30 dagen na aankoop
   * @param order De bestelling die gecontroleerd moet worden
   * @returns true als de bestelling binnen 30 dagen is geplaatst, anders false
   */
  isOrderEligibleForReturn(order: Order): boolean {
    if (!order.orderDate) {
      return false;
    }

    const orderDate = new Date(order.orderDate);
    const now = new Date();
    const thirtyDaysAgo = new Date(now.getTime() - (30 * 24 * 60 * 60 * 1000));

    return orderDate > thirtyDaysAgo;
  }

  /**
   * Toont een succesmelding aan de gebruiker
   * @param message Het bericht dat getoond moet worden
   */
  private showSuccess(message: string): void {
    this.toastrService.success(message, 'Success!');
  }

  /**
   * Toont een foutmelding aan de gebruiker
   * @param message Het foutbericht dat getoond moet worden
   */
  private showError(message: string): void {
    this.toastrService.error(message, 'Error!');
  }

  /**
   * Geeft de lijst van bestellingen terug
   * @returns Array van bestellingen
   */
  getUserOrders(): Order[] {
    return this.userOrders();
  }

  goToUser(userId: string | null): void {
    if (!userId) {
      const token = this.userService.getToken();
      const role = this.userService.getRole();
      return;
    }
    this.router.navigate(['/user', userId]);
  }

copySuccess = false;

copyToClipboard(code: string): void {
  navigator.clipboard.writeText(code).then(() => {
    this.copySuccess = true;
    setTimeout(() => {
      this.copySuccess = false;
    }, 2000); 
  });
}

  /**
   * Annuleert een retour aanvraag
   * @param orderId ID van de bestelling waarvan de retour geannuleerd moet worden
   */
  onCancelReturn(orderId: number): void {
    this.orderService.cancelReturn(orderId).subscribe({
      next: () => {
        this.loadOrdersByUserId();
        this.showSuccess(this.translateService.instant('orders.return-cancelled'));
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error cancelling return:', err);
        let errorMessage = 'orders.return-cancel-error';
        if (err.status === 401) {
          errorMessage = 'orders.session-expired';
          this.userService.logout();
          this.router.navigate(['/login']);
        } else if (err.status === 403) {
          errorMessage = 'orders.no-permission';
        }
        this.showError(this.translateService.instant(errorMessage));
      }
    });
  }
}
