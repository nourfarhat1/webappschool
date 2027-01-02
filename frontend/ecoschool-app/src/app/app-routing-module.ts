import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

const routes: Routes = [
  ...['overview', 'classes', 'rewards', 'activity', 'predictor'].map((path) => ({ path, children: [] })),
  { path: 'quiz', loadComponent: () => import('./quiz/quiz-page').then((m) => m.QuizPage) },
  { path: '**', redirectTo: 'overview' },
];

@NgModule({ imports: [RouterModule.forRoot(routes)], exports: [RouterModule] })
export class AppRoutingModule {}
