import { TestBed } from '@angular/core/testing';

import { EcoApi } from './eco-api';

describe('EcoApi', () => {
  let service: EcoApi;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(EcoApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
