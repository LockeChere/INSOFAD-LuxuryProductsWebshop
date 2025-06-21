import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ProductVariantAdminComponent } from './product-variant-admin.component';

describe('ProductVariantAdminComponent', () => {
  let component: ProductVariantAdminComponent;
  let fixture: ComponentFixture<ProductVariantAdminComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProductVariantAdminComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ProductVariantAdminComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
