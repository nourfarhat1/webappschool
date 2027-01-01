import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class EcoApiService {
  // Always call the Spring Cloud Gateway (8070)
  private readonly gatewayUrl = 'http://localhost:8070';

  constructor(private http: HttpClient) {}

  getSchools(): Observable<any> {
    return this.http.get(`${this.gatewayUrl}/api/classes/hello`, { responseType: 'text' });
  }

  getActions(): Observable<any> {
    return this.http.get(`${this.gatewayUrl}/api/actions/hello`, { responseType: 'text' });
  }

  getRewards(): Observable<any> {
    return this.http.get(`${this.gatewayUrl}/api/reward`, { responseType: 'text' });
  }

  predictBadge(payload: {
    student_count: number;
    water_actions: number;
    waste_actions: number;
    energy_actions: number;
    avg_quiz_score: number;
  }): Observable<any> {
    return this.http.post<any>(`${this.gatewayUrl}/api/ai/predict`, payload);
  }
}
