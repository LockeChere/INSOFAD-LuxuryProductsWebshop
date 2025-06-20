import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-promocode-admin',
  standalone: true,
  imports: [CommonModule, TranslateModule],
  templateUrl: './promocode-admin.component.html',
  styleUrls: ['./promocode-admin.component.scss']
})
export class PromocodeAdminComponent implements OnInit {
  constructor(private router: Router) { }

  ngOnInit(): void {}

  goToAdmin() {
    this.router.navigate(['/admin']);
  }
}
