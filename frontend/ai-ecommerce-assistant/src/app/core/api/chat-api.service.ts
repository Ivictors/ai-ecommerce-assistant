import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { ChatResponse } from '../models/chat.model';

@Injectable({ providedIn: 'root' })
export class ChatApiService {
  private readonly http = inject(HttpClient);
  send(
    conversationId: number,
    message: string,
    options?: {
      mode?: 'ENGLISH_COACHING';
      coachingMode?: 'CONVERSATION' | 'CORRECTION' | 'TRANSLATION' | 'VOCABULARY' | 'EXERCISE';
      correctionIntensity?: 'GENTLE' | 'BALANCED' | 'DIRECT';
      explanationLanguage?: 'PORTUGUESE' | 'ENGLISH';
    },
  ): Observable<ChatResponse> {
    if (!Number.isInteger(conversationId) || conversationId <= 0) {
      return throwError(() => new Error('A valid conversationId is required'));
    }
    let params = new HttpParams().set('conversationId', conversationId);
    if (options?.mode) params = params.set('mode', options.mode);
    if (options?.coachingMode) params = params.set('coachingMode', options.coachingMode);
    if (options?.correctionIntensity)
      params = params.set('correctionIntensity', options.correctionIntensity);
    if (options?.explanationLanguage)
      params = params.set('explanationLanguage', options.explanationLanguage);
    return this.http.post<ChatResponse>('/api/chat', message, {
      params,
      headers: { 'Content-Type': 'text/plain' },
    });
  }
}
