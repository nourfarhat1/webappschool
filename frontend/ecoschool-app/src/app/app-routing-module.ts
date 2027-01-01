import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

const routes: Routes = [
  ...['overview', 'classes', 'rewards', 'activity', 'predictor'].map((path) => ({ path, children: [] })),
  { path: '**', redirectTo: 'overview' },
];

@NgModule({ imports: [RouterModule.forRoot(routes)], exports: [RouterModule] })
export class AppRoutingModule {}
