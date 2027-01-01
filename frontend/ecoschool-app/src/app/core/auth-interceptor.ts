import { HttpInterceptorFn } from '@angular/common/http';
import { from, switchMap } from 'rxjs';
import { keycloak } from './keycloak';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  // only send the token to the gateway
  if (!req.url.startsWith('http://localhost:8070/')) return next(req);

  const refresh = keycloak.updateToken(30).catch((err) => {
    keycloak.login();
    throw err;
  });
  return from(refresh).pipe(
    switchMap(() => next(req.clone({ setHeaders: { Authorization: `Bearer ${keycloak.token}` } }))),
  );
};
