import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class EcoApiService {
  private http = inject(HttpClient);
  private base = 'http://localhost:8070/api';

  list<T>(path: string) { return this.http.get<T>(`${this.base}/${path}`); }
  save(path: string, body: { id?: number }) {
    return body.id ? this.http.put(`${this.base}/${path}/${body.id}`, body) : this.http.post(`${this.base}/${path}`, body);
  }
  remove(path: string, id: number) { return this.http.delete(`${this.base}/${path}/${id}`); }
  publish(path: string, message: string) {
    return this.http.post(`${this.base}/${path}/publish`, null, { params: { message }, responseType: 'text' });
  }
  predict(body: object) { return this.http.post<any>(`${this.base}/ai/predict`, body); }
}
