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

      <div class="admin-menu">
        <button class="menu-button" routerLink="/admin/returns">{{ 'admin.manage-returns' | translate }}</button>
        <button class="menu-button" routerLink="/admin/product-variants">{{ 'admin.manage-product-variants' | translate }}</button>
        <button class="menu-button" routerLink="/admin/giftcards">{{ 'admin.manage-giftcards' | translate }}</button>
        <button class="menu-button" routerLink="/admin/promocodes">{{ 'admin.manage-promocodes' | translate }}</button>
      </div>
    </div>
  `,
  styles: [`
    .admin-container {
      padding: 20px;
      max-width: 1200px;
      margin: 0 auto;
    }

    .admin-menu {
      display: flex;
      flex-wrap: wrap;
      gap: 20px;
      margin: 20px 0;
      justify-content: center;
    }

    .menu-button {
      background-color: #007bff;
      color: white;
      border: none;
      padding: 20px;
      border-radius: 8px;
      font-size: 1.1em;
      cursor: pointer;
      transition: background-color 0.3s;
      text-align: center;
      flex: 1 1 200px;
      max-width: 300px;
    }

    .menu-button:hover {
      background-color: #0056b3;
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