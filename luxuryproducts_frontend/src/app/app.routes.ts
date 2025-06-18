import { Routes } from '@angular/router';
import {ShoppingCartComponent} from './shopping-cart/shopping-cart.component';
import {HomepageComponent} from './homepage/homepage.component';
import {ProductListComponent} from './product-list/product-list.component';
import {OrderComponent} from './order/order.component';
import {LoginComponent} from './authentication/login/login.component';
import {RegisterComponent} from './authentication/register/register.component';
import {ProductDetailsComponent} from './product-list/product-details/product-details.component';
import {UserComponent} from './user/user.component';
import {ReturnOrderComponent} from './return-order/return-order.component';
import {authGuard} from './auth.guard';
import {adminGuard} from './admin.guard';
import {AdminComponent} from './admin/admin.component';
import {AdminProductsComponent} from './admin/admin-products/admin-products.component';
import {AdminOrdersComponent} from './admin/admin-orders/admin-orders.component';
import {AdminUsersComponent} from './admin/admin-users/admin-users.component';
import {AdminReturnsComponent} from './admin/admin-returns/admin-returns.component';

export const routes: Routes = [
  {
    path: '',
    component: HomepageComponent
  },
  {
    path: 'products',
    component: ProductListComponent
  },
  {
    path: 'cart',
    component: ShoppingCartComponent
  },
  {
    path: 'order',
    component: OrderComponent,
    canActivate: [authGuard]
  },
  {
    path: 'login',
    component: LoginComponent
  },
  {
    path: 'register',
    component: RegisterComponent
  },
  {
    path:"admin",
    component: AdminComponent
  },
  {
    path: 'products/:productId',
    component: ProductDetailsComponent,
  },
  {
    path: 'user/:userId',
    component: UserComponent,
  },
  {
    path: 'user/:userId/return/:orderId',
    component: ReturnOrderComponent,
    canActivate: [authGuard]
  },
  {
    path: 'admin',
    component: AdminComponent,
    canActivate: [adminGuard],
    children: [
      {
        path: 'products',
        component: AdminProductsComponent
      },
      {
        path: 'orders',
        component: AdminOrdersComponent
      },
      {
        path: 'returns',
        component: AdminReturnsComponent
      },
      {
        path: 'users',
        component: AdminUsersComponent
      },
      {
        path: '',
        redirectTo: 'products',
        pathMatch: 'full'
      }
    ]
  }
];
