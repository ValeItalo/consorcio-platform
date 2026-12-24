import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { SessionService } from './session.service';

export const sessionInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith('/api')) {
    return next(req);
  }
  const sessionService = inject(SessionService);
  const sessaoId = sessionService.obterOuCriarSessao();
  return next(req.clone({ setHeaders: { 'X-Session-Id': sessaoId } }));
};
