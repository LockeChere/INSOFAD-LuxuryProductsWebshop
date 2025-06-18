import {inject, Injectable} from '@angular/core';
import {BehaviorSubject, catchError, map, Observable, tap, mergeMap} from 'rxjs';
import {CustomUser} from '../models/CustomUser';
import {HttpClient, HttpHeaders} from '@angular/common/http';
import {environment} from '../../environments/environment';
import {User} from '../models/User';
import {HttpErrorResponse} from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private httpClient = inject(HttpClient);

  private authTokenKey = 'authToken';
  private roleKey = 'role';
  private userIdKey = 'loggedInUserId';
  private apiUrl = environment.baseApiUrl;

  private loggedInSubject = new BehaviorSubject<boolean>(this.hasValidToken());
  private isAdminSubject = new BehaviorSubject<boolean>(this.isAdmin());

  constructor() {
    this.checkAdminStatus();
  }

  private checkAdminStatus(): void {
    const role = localStorage.getItem(this.roleKey);
    const isAdmin = role === 'ROLE_ADMIN';
    this.isAdminSubject.next(isAdmin);
  }

  public getUserById(id: string | number): Observable<CustomUser> {
    const token = this.getToken();

    return this.httpClient.get<CustomUser>(`${this.apiUrl}/users/${id}`, {
      headers: new HttpHeaders().set('Authorization', `Bearer ${token}`)
    }).pipe(
      tap(user => {
        if (user.role) {
          this.setRole(user.role);
        }
      }),
      catchError(error => {
        throw error;
      })
    );
  }

  public getUserId(): string | null{
    console.log("User ID Get Called! " + localStorage.getItem(this.userIdKey))
    return localStorage.getItem(this.userIdKey);
  public getUserId(): string | null {
    const userId = localStorage.getItem(this.userIdKey);
    return userId;
  }

  public getToken(): string | null {
    console.log("User Token Get Called! " + localStorage.getItem(this.authTokenKey))
    return localStorage.getItem(this.authTokenKey);
    const token = localStorage.getItem(this.authTokenKey);
    return token;
  }

  public isAdmin(): boolean {
    const role = localStorage.getItem(this.roleKey);
    const isAdmin = role === 'ROLE_ADMIN';
    return isAdmin;
  }

  public getUserRole(): string | null {
    console.log("User Role Get Called! " + localStorage.getItem(this.roleKey))
    return localStorage.getItem(this.roleKey)
  }

  public getIsAdmin(): Observable<boolean> {
    return this.isAdminSubject.asObservable();
  }

  public setRole(role: string): void {
    localStorage.setItem(this.roleKey, role);
    const isAdmin = role === 'ROLE_ADMIN';
    this.isAdminSubject.next(isAdmin);
  }

  public logout(): void {
    localStorage.removeItem(this.userIdKey);
    localStorage.removeItem(this.roleKey);
    localStorage.removeItem(this.authTokenKey);
    this.loggedInSubject.next(false);
    this.isAdminSubject.next(false);
  }

  public clearToken(): void {
    localStorage.removeItem(this.authTokenKey);
    this.loggedInSubject.next(false);
  }

  public hasValidToken(): boolean {
    const token = localStorage.getItem(this.authTokenKey);
    return token !== null && !this.isTokenExpired(token);
  }

  private isTokenExpired(token: string): boolean {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const expiry = payload.exp * 1000;
      return Date.now() > expiry;
    } catch (e) {
      return true;
    }
  }

  public saveTokenInLocalStorage(token: string): void {
    localStorage.setItem(this.authTokenKey, token);
  }

  public login(email: string, password: string): Observable<any> {
    return this.httpClient.post<any>(`${this.apiUrl}/auth/login`, { email, password })
      .pipe(
        tap(response => {
          if (response.token) {
            this.saveTokenInLocalStorage(response.token);

            // Decode and log token payload immediately
            try {
              const payload = JSON.parse(atob(response.token.split('.')[1]));

              // Check for role in different possible locations
              const role = payload.role ||
                          (payload.authorities && payload.authorities[0]) ||
                          (payload.scope && payload.scope.split(' ')[0]);

              if (!role) {
              } else {
                this.setRole(role);
              }
            } catch (e) {
            }
          }
          if (response.userId) {
            localStorage.setItem(this.userIdKey, response.userId);
          }
        }),
        map(response => {
          if (!response.token || !response.userId) {
            throw new Error('Invalid login response: missing token or userId');
          }

          // Get user details to check role
          return this.getUserById(response.userId).pipe(
            tap(user => {
              if (!user.role) {
                return;
              }

              // Compare role from user data with role from token
              const token = this.getToken();
              if (token) {
                try {
                  const payload = JSON.parse(atob(token.split('.')[1]));
                  const tokenRole = payload.role ||
                                  (payload.authorities && payload.authorities[0]) ||
                                  (payload.scope && payload.scope.split(' ')[0]);

                  if (!tokenRole) {
                  } else if (tokenRole !== user.role) {
                  }
                } catch (e) {
                }
              }

              // Always set role from user data as fallback
              this.setRole(user.role);
            }),
            map(() => response)
          );
        }),
        catchError(error => {
          throw error;
        })
      ).pipe(
        mergeMap(x => x)
      );
  }

  public decodeToken(token: string): any {
    try {
      const base64Url = token.split('.')[1];
      const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
      const jsonPayload = decodeURIComponent(atob(base64).split('').map(function(c) {
        return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
      }).join(''));
      return JSON.parse(jsonPayload);
    } catch (e) {
      return null;
    }
  }

  public debugToken(): void {
    const token = this.getToken();
    if (!token) {
      return;
    }

    try {
    } catch (e) {
    }
  }

  getAllUsers(): Observable<User[]> {
    this.debugToken();

    const token = this.getToken();
    if (!token) {
      return new Observable(subscriber => {
        subscriber.error(new Error('No authentication token available'));
        subscriber.complete();
      });
    }

    // Decode and log token payload before request
    try {
    } catch (e) {
    }

    // Log the current role from localStorage
    const currentRole = localStorage.getItem(this.roleKey);

    // Use the admin endpoint
    const url = `${this.apiUrl}/admin/users`;

    return this.httpClient.get<User[]>(url, {
      headers: new HttpHeaders().set('Authorization', `Bearer ${token}`),
      withCredentials: true
    }).pipe(
      tap(users => {
      }),
      catchError(error => {
        if (error instanceof HttpErrorResponse) {
          // Debug token again when we get an error
          this.debugToken();

          // If it's a 403, log additional token information
          if (error.status === 403) {
            const tokenPayload = this.decodeToken(token);
          }
        }
        throw error;
      })
    );
  }

  updateUserRole(userId: number, role: string): Observable<User> {
    const token = this.getToken();
    return this.httpClient.patch<User>(`${this.apiUrl}/users/${userId}/role`,
      {role},
      { headers: new HttpHeaders().set('Authorization', `Bearer ${token}`) }
    );
  }

  deleteUser(userId: number): Observable<void> {
    const token = this.getToken();
    return this.httpClient.delete<void>(`${this.apiUrl}/users/${userId}`, {
      headers: new HttpHeaders().set('Authorization', `Bearer ${token}`)
    });
  }

  public getRole(): string | null {
    return localStorage.getItem('role');
  }
}
