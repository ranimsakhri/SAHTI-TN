import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export type ProfessionalType = 'NUTRITIONNISTE' | 'COACH';

export interface CoachingRequest {
  id: number;
  clientId: number;
  clientFirstName: string;
  clientLastName: string;
  clientEmail: string;
  type: ProfessionalType;
  message: string | null;
  status: string;
  professionalId?: number | null;
  professionalName?: string | null;
  consentGiven?: boolean;
  createdAt: string;
}

@Injectable({ providedIn: 'root' })
export class CoachingRequestsService {
  private readonly http = inject(HttpClient);
  private readonly base = 'http://localhost:8081/api/coaching-requests';

  create(request: { type: ProfessionalType; message: string; consentGiven: boolean; professionalId?: number }) {
    return this.http.post<CoachingRequest>(this.base, request);
  }

  createMany(requests: Array<{ type: ProfessionalType; message: string; consentGiven: boolean }>) {
    return this.http.post<CoachingRequest[]>(`${this.base}/batch`, { requests });
  }

  inbox() {
    return this.http.get<CoachingRequest[]>(`${this.base}/inbox`);
  }

  mine() {
    return this.http.get<CoachingRequest[]>(`${this.base}/mine`);
  }

  review(id: number, status: 'ACCEPTEE' | 'REFUSEE') {
    return this.http.patch<CoachingRequest>(`${this.base}/${id}`, { status });
  }
}
