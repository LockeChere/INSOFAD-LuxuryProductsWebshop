import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap, catchError } from 'rxjs';
import { ResponseAuthData } from '../models/ResponseAuthData';
import {environment} from '../../environments/environment';
import {UserService} from './user.service';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class RegistrationService {

  private httpClient = inject(HttpClient);
  private userService = inject(UserService);
  private loggedIn: boolean = false;
  private token: string | null = null;

  constructor() {
    this.loadTokenFromLocalStorage();
    if (this.token != null) {
      this.loggedIn = true;
    }
  }

  public register(registerData: { email: string | null | undefined; password: string | null | undefined }) {
    return this.httpClient.post<ResponseAuthData>(
      environment.baseApiUrl + '/auth/register',
      registerData
    ).pipe(
      tap(resData => {
        if (resData.token) {
          this.loggedIn = true;
          this.token = resData.token;
          this.userService.saveTokenInLocalStorage(resData.token)
        }
      },
      error => {
        if (error.status === 400) {
          throw error;
        }
      })
    );
  }

  private loadTokenFromLocalStorage(){
    this.token = localStorage.getItem('authToken');
  }
}
