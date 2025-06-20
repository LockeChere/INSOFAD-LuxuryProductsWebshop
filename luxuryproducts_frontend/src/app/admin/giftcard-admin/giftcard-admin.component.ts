import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-giftcard-admin',
  standalone: true,
  imports: [CommonModule, TranslateModule],
  templateUrl: './giftcard-admin.component.html',
  styleUrls: ['./giftcard-admin.component.scss']
})
export class GiftcardAdminComponent implements OnInit {
  constructor(private router: Router) { }

  ngOnInit(): void {}

  goToAdmin() {
    this.router.navigate(['/admin']);
  }
}
