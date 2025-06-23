import { Component, inject, Input, OnInit, SimpleChanges} from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import {ToastrService} from 'ngx-toastr';
import {TranslateModule} from '@ngx-translate/core';
import {NgIf} from '@angular/common';
import { Product } from '../../../models/Product';
import { ProductService } from '../../../services/product.service';
import { ShoppingCartService } from '../../../services/shopping-cart.service';

@Component({
  selector: 'app-admin-product',
  imports: [TranslateModule, NgIf],
  templateUrl: './admin-product.component.html',
  styleUrls: ['./admin-product.component.scss']
})
export class AdminProductComponent implements OnInit {
  @Input() product!: Product;
  private cartService = inject(ShoppingCartService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private productService = inject(ProductService);
  private toastrService = inject(ToastrService);

  public ngOnInit(): void {
    const productId = this.route.snapshot.paramMap.get('id');

    if (productId) {
      this.productService.getProductById(+productId).subscribe(
        (product) => {
          if (product) {
            this.product = product;
          } else {
            console.error('Product not found');
          }
        },
        (error) => {
          console.error('Error fetching product:', error);
        }
      );
    }
  }

  protected goToProductEdit(productId: number): void{
    this.router.navigate(['/product-edit/' + productId]);
  }

}

