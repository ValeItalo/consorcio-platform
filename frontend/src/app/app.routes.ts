import { Routes } from '@angular/router';
import { GruposPageComponent } from './pages/grupos/grupos-page.component';
import { GrupoDetalhePageComponent } from './pages/grupo-detalhe/grupo-detalhe-page.component';

export const routes: Routes = [
  { path: '', redirectTo: 'grupos', pathMatch: 'full' },
  { path: 'grupos', component: GruposPageComponent },
  { path: 'grupos/:id', component: GrupoDetalhePageComponent },
  { path: '**', redirectTo: 'grupos' },
];
