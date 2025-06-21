import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-product-variant-admin',
  standalone: true,
  imports: [CommonModule, TranslateModule],
  templateUrl: './product-variant-admin.component.html',
  styleUrls: ['./product-variant-admin.component.scss']
})
export class ProductVariantAdminComponent implements OnInit {

  constructor(private router: Router) { }

  ngOnInit(): void {
  }

  goToAdmin() {
    this.router.navigate(['/admin']);
  }

}
