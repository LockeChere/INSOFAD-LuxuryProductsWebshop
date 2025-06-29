import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { Promocode } from '../models/Promocode';

@Injectable({
    providedIn: 'root'
})
export class PromocodeService {
    private apiUrl = `${environment.baseApiUrl}/promocode`;

    constructor(private http: HttpClient) {}

    getPromocodes(): Observable<Promocode[]> {
        return this.http.get<Promocode[]>(this.apiUrl).pipe(
            catchError(this.handleError)
        );
    }

    getPromocodeByCode(code: string): Observable<Promocode> {
        return this.http.get<Promocode>(`${this.apiUrl}/${code}`).pipe(
            catchError(this.handleError)
        );
    }

    createPromocode(promocode: Promocode): Observable<void> {
        return this.http.post<void>(this.apiUrl, promocode);
    }

    updatePromocode(id: number, promocode: Promocode): Observable<void> {
        return this.http.put<void>(`${this.apiUrl}/${id}`, promocode).pipe(
            catchError(this.handleError)
        );
    }

    deletePromocode(id: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
            catchError(this.handleError)
        );
    }

    private handleError(error: any) {
        console.error('PromocodeService error:', error);
        return throwError(() => error);
    }
}
