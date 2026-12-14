import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private http = inject(HttpClient);
  private base = 'http://localhost:8081/api/admin';

  overview() { return this.http.get<any>(`${this.base}/overview`); }
  statistics() { return this.http.get<{days: {date:string;registrations:number;subscriptions:number;revenueTnd:number}[]}>(`${this.base}/statistics`); }

  list(status?: string) {
    return this.http.get<any[]>(`${this.base}/professionals`, { params: status ? { status } : {} });
  }
  approve(id: number) {
    return this.http.post<any>(`${this.base}/professionals/${id}/approve`, {});
  }
  reject(id: number, motif: string) {
    return this.http.post<any>(`${this.base}/professionals/${id}/reject`, { motif });
  }
  document(id: number, doc: string) {
    return this.http.get(`${this.base}/professionals/${id}/documents/${doc}`, { responseType: 'blob' });
  }
  users(filters: { query?: string; role?: string; status?: string } = {}) {
    const params = Object.fromEntries(Object.entries(filters).filter(([, value]) => !!value));
    return this.http.get<any[]>(`${this.base}/users`, { params: params as any });
  }
  setUserStatus(id: number, status: string) { return this.http.patch<any>(`${this.base}/users/${id}/status`, { status }); }
  subscriptions(status?: string) { return this.http.get<any[]>(`${this.base}/subscriptions`, { params: status ? { status } : {} }); }
  payments() { return this.http.get<any[]>(`${this.base}/payments`); }
  cancelSubscription(id: number) { return this.http.patch<any>(`${this.base}/subscriptions/${id}/cancel`, {}); }
  coachingRequests() { return this.http.get<any[]>(`${this.base}/coaching-requests`); }
  assignCoachingRequest(id: number, professionalId: number) { return this.http.post<any>(`${this.base}/coaching-requests/${id}/assign`, { professionalId }); }
  assignableProfessionals() { return this.http.get<any[]>(`${this.base}/coaching-requests/professionals`); }
  reports() { return this.http.get<any[]>('http://localhost:8081/api/admin/reports'); }
  closeReport(id: number) { return this.http.patch<any>(`http://localhost:8081/api/admin/reports/${id}/close`, {}); }
  foods(query?: string) { return this.http.get<any[]>(`${this.base}/foods`, { params: query ? { query } : {} }); }
  createFood(food: any) { return this.http.post<any>(`${this.base}/foods`, food); }
  updateFood(id: number, food: any) { return this.http.put<any>(`${this.base}/foods/${id}`, food); }
  deleteFood(id: number) { return this.http.delete<void>(`${this.base}/foods/${id}`); }
  uploadFoodImage(id: number, file: File) { const body=new FormData(); body.append('file',file); return this.http.post<any>(`${this.base}/foods/${id}/image`,body); }
  recipes() { return this.http.get<any[]>(`${this.base}/recipes`); }
  createRecipe(recipe: any) { return this.http.post<any>(`${this.base}/recipes`, recipe); }
  updateRecipe(id: number, recipe: any) { return this.http.put<any>(`${this.base}/recipes/${id}`, recipe); }
  deleteRecipe(id: number) { return this.http.delete<void>(`${this.base}/recipes/${id}`); }
  uploadRecipeImage(id: number, file: File) { const body=new FormData(); body.append('file',file); return this.http.post<any>(`${this.base}/recipes/${id}/image`,body); }
}
