import Keycloak from 'keycloak-js';

export const keycloak = new Keycloak({
  url: 'http://localhost:8180',
  realm: 'ecoschool',
  clientId: 'ecoschool-frontend',
});

export const hasRole = (...roles: string[]) => roles.some((r) => keycloak.hasRealmRole(r));
