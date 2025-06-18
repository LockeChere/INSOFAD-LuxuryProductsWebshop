import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {RouterModule} from '@angular/router';
import {UserService} from '../services/user.service';
import {Observable} from 'rxjs';
import {TranslateModule} from '@ngx-translate/core';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, RouterModule, TranslateModule],
  template: `
    <div class="admin-container">
      <h1>{{ 'admin.dashboard' | translate }}</h1>
      <nav class="admin-nav">
        <ul>
          <li><a routerLink="products" routerLinkActive="active">{{ 'admin.manage-products' | translate }}</a></li>
          <li><a routerLink="orders" routerLinkActive="active">{{ 'admin.manage-orders' | translate }}</a></li>
          <li><a routerLink="returns" routerLinkActive="active">{{ 'admin.manage-returns' | translate }}</a></li>
          <li><a routerLink="users" routerLinkActive="active">{{ 'admin.manage-users' | translate }}</a></li>
        </ul>
      </nav>
      <div class="admin-content">
        <router-outlet></router-outlet>
      </div>
    </div>
  `,
  styles: [`
    .admin-container {
      padding: 20px;
      max-width: 1200px;
      margin: 0 auto;
    }

    .admin-nav {
      margin: 20px 0;
      background: #f5f5f5;
      padding: 10px;
      border-radius: 4px;
    }

    .admin-nav ul {
      list-style: none;
      padding: 0;
      margin: 0;
      display: flex;
      gap: 20px;
    }

    .admin-nav a {
      text-decoration: none;
      color: #333;
      padding: 8px 16px;
      border-radius: 4px;
      transition: background-color 0.3s;
    }

    .admin-nav a:hover {
      background-color: #e0e0e0;
    }

    .admin-nav a.active {
      background-color: #007bff;
      color: white;
    }

    .admin-content {
      margin-top: 20px;
      padding: 20px;
      background: white;
      border-radius: 4px;
      box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    }
  `]
})
export class AdminComponent implements OnInit {
  isAdmin$: Observable<boolean>;

  constructor(private userService: UserService) {
    this.isAdmin$ = this.userService.getIsAdmin();
  }

  ngOnInit(): void {
    // Check if user is admin, if not redirect to home
    this.isAdmin$.subscribe(isAdmin => {
      if (!isAdmin) {
        // Handle non-admin access
      }
    });
  }
} 