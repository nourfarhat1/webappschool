import { platformBrowser } from '@angular/platform-browser';
import { AppModule } from './app/app-module';
import { keycloak } from './app/core/keycloak';

keycloak
  .init({ onLoad: 'login-required', checkLoginIframe: false })
  .then(() => platformBrowser().bootstrapModule(AppModule))
  .catch((err) => console.error(err));
