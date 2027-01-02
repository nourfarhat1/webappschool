import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export type QuestionType = 'MULTIPLE_CHOICE' | 'TRUE_FALSE';
export type Bin = 'PLASTIC' | 'PAPER' | 'FOOD' | 'GLASS';

export interface PlayOption { id: number; optionText: string; }
export interface PlayQuestion { id: number; topic: string; questionText: string; type: QuestionType; options: PlayOption[]; }
export interface AnswerResult { correct: boolean; correctAnswer: string; explanation: string | null; }
export interface WasteItem { id: number; name: string; }
export interface Option { optionText: string; isCorrect: boolean; }
export interface Question { id?: number; topic: string; questionText: string; type: QuestionType; explanation: string; options: Option[]; }

// All calls to the Quiz microservice, through the gateway
@Injectable({ providedIn: 'root' })
export class QuizApi {
  private http = inject(HttpClient);
  private base = 'http://localhost:8070/api/quizzes';

  play(count: number, topic?: string) {
    return this.http.get<PlayQuestion[]>(`${this.base}/questions/play`, { params: topic ? { count, topic } : { count } });
  }
  answer(questionId: number, optionId: number) {
    return this.http.post<AnswerResult>(`${this.base}/questions/${questionId}/answer`, { optionId });
  }

  wasteGame(count: number) { return this.http.get<WasteItem[]>(`${this.base}/waste-items/game`, { params: { count } }); }
  sort(itemId: number, bin: Bin) { return this.http.post<AnswerResult>(`${this.base}/waste-items/${itemId}/answer`, { bin }); }

  questions() { return this.http.get<Question[]>(`${this.base}/questions`); }
  save(question: Question) {
    return question.id
      ? this.http.put(`${this.base}/questions/${question.id}`, question)
      : this.http.post(`${this.base}/questions`, question);
  }
  remove(id: number) { return this.http.delete(`${this.base}/questions/${id}`); }
}

export function errorText(e: HttpErrorResponse): string {
  if (e.status === 400 && e.error?.message) return e.error.message;
  if (e.status === 401) return 'You are not signed in. Sign in, then try again.';
  if (e.status === 403) return 'Your role does not allow this.';
  return 'The quiz is not answering. Check that the gateway and the quiz service are running, then try again.';
}
