import {Component, inject, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {NgIf} from '@angular/common';
import {TranslateModule, TranslateService} from '@ngx-translate/core';
import {OrderService} from '../services/order.service';
import {ToastrService} from 'ngx-toastr';
import { ReturnResponse } from '../models/ReturnResponse';

/**
 * Component voor het indienen van een retour aanvraag
 * Bevat een formulier voor het specificeren van de retour reden en het uploaden van foto's
 */
@Component({
  selector: 'app-return-order',
  standalone: true,
  imports: [ReactiveFormsModule, NgIf, TranslateModule],
  templateUrl: './return-order.component.html',
  styleUrls: ['./return-order.component.scss']
})
export class ReturnOrderComponent implements OnInit {
  private fb = inject(FormBuilder);
  private orderService = inject(OrderService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private toastrService = inject(ToastrService);
  private translateService = inject(TranslateService);

  orderId: number | null = null;
  returnForm: FormGroup;
  selectedFile: File | null = null;
  showPhotoUpload = false;
  error: string | null = null;

  /**
   * Initialiseert het retour formulier met de benodigde velden
   */
  constructor() {
    this.returnForm = this.fb.group({
      reason: ['', [Validators.required, Validators.minLength(10)]],
      additionalInfo: [''],
      photo: [null]
    });
  }

  /**
   * Initialiseert de component en haalt het order ID op uit de URL
   */
  ngOnInit() {
    console.log('ReturnOrderComponent initialized');
    this.route.params.subscribe(params => {
      console.log('Route params:', params);
      this.orderId = +params['orderId'];
      console.log('Order ID set to:', this.orderId);
    });

    // Watch for changes in the reason field to show/hide photo upload
    this.returnForm.get('reason')?.valueChanges.subscribe(reason => {
      this.showPhotoUpload = reason === 'damaged_or_defective';
      if (!this.showPhotoUpload) {
        this.returnForm.get('photo')?.setValue(null);
        this.selectedFile = null;
      }
    });
  }

  /**
   * Handelt de selectie van een foto bestand af
   * Controleert of het bestand een afbeelding is en niet te groot is
   * @param event Het event object van de file input
   */
  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      const file = input.files[0];
      // Check if file is an image
      if (!file.type.startsWith('image/')) {
        this.showError('orders.return-form.errors.not-an-image');
        return;
      }
      // Check file size (max 5MB)
      if (file.size > 5 * 1024 * 1024) {
        this.showError('orders.return-form.errors.file-too-large');
        return;
      }
      this.selectedFile = file;
      this.returnForm.get('photo')?.setValue(file);
    }
  }

  /**
   * Handelt het indienen van het retour formulier af
   * Verstuurt de retour aanvraag naar de server
   */
  onSubmit() {
    console.log('Submitting return form with order ID:', this.orderId);
    if (!this.orderId) {
      this.showError('orders.return-form.errors.no-order-id');
      return;
    }
    
    if (this.returnForm.valid) {
      const formData = new FormData();
      formData.append('orderId', this.orderId.toString());
      formData.append('reason', this.returnForm.get('reason')?.value);
      formData.append('additionalInfo', this.returnForm.get('additionalInfo')?.value || '');
      
      if (this.selectedFile) {
        formData.append('photo', this.selectedFile);
      }

      console.log('Submitting return form:', {
        orderId: this.orderId,
        reason: this.returnForm.get('reason')?.value,
        hasPhoto: !!this.selectedFile,
        formData: Object.fromEntries(formData.entries())
      });

      this.orderService.returnOrder(this.orderId, formData).subscribe({
        next: (response: ReturnResponse) => {
          console.log('Return request successful:', response);
          if (response && response.message) {
            this.showSuccess(response.message);
          } else {
            this.showSuccess('orders.return-form.success');
          }
          this.navigateBack();
        },
        error: (err) => {
          console.error('Error submitting return:', {
            status: err.status,
            statusText: err.statusText,
            error: err.error,
            message: err.message
          });
          
          if (err.status === 401) {
            this.showError('auth.session-expired');
            this.router.navigate(['/login']);
          } else if (err.status === 403) {
            const errorMessage = err.error?.message || 'orders.return-form.errors.not-authorized';
            this.showError(errorMessage);
          } else if (err.status === 404) {
            this.showError('orders.return-form.errors.order-not-found');
          } else if (err.status === 400) {
            const errorMessage = err.error?.message || 'orders.return-form.errors.invalid-request';
            this.showError(errorMessage);
          } else if (err.status === 200 && err.error) {
            // Handle case where status is 200 but there's an error in the response
            const errorMessage = err.error?.message || 'orders.return-form.errors.unknown';
            this.showError(errorMessage);
          } else {
            this.showError('orders.return-form.errors.submission-failed');
          }
        }
      });
    } else {
      // Form validation failed
      const reasonControl = this.returnForm.get('reason');
      if (reasonControl?.errors?.['required']) {
        this.showError('orders.return-form.errors.reason-required');
      } else if (reasonControl?.errors?.['minlength']) {
        this.showError('orders.return-form.errors.reason-too-short');
      }
    }
  }

  /**
   * Toont een foutmelding aan de gebruiker
   * @param message Het foutbericht dat getoond moet worden
   */
  showError(key: string): void {
    this.translateService.get(key).subscribe(translation => {
      this.toastrService.error(translation);
    });
  }

  /**
   * Navigeert terug naar de gebruikerspagina
   */
  private navigateBack() {
    this.router.navigate(['/user', this.orderService.getUserId()]);
  }

  private showSuccess(key: string): void {
    this.translateService.get(key).subscribe(translation => {
      this.toastrService.success(translation);
    });
  }

  /**
   * Handelt de annulering van het retour formulier af
   * Navigeert terug naar de gebruikerspagina
   */
  onCancel(): void {
    this.navigateBack();
  }
} 