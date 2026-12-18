import { HttpHandlerFn, HttpRequest, HttpResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';
import { of } from 'rxjs';
import { SessionService } from '../core/service/session.service';
import { customJwtInterceptorFn } from './customJwtInterceptorFn';

describe('customJwtInterceptorFn', () => {
  const sessionService = {
    isLogged: false,
    sessionInformation: undefined as { token: string } | undefined,
  };
  const request = new HttpRequest('GET', '/api/sessions');

  beforeEach(() => {
    sessionService.isLogged = false;
    sessionService.sessionInformation = undefined;
    TestBed.configureTestingModule({
      providers: [{ provide: SessionService, useValue: sessionService }],
    });
  });

  it('passes the original request when there is no logged-in session', () => {
    const forwardedRequests: HttpRequest<unknown>[] = [];
    const next: HttpHandlerFn = forwardedRequest => {
      forwardedRequests.push(forwardedRequest);
      return of(new HttpResponse());
    };

    TestBed.runInInjectionContext(() => customJwtInterceptorFn(request, next));

    expect(forwardedRequests).toEqual([request]);
    expect(request.headers.has('Authorization')).toBe(false);
  });

  it('adds the bearer token for a logged-in session', () => {
    sessionService.isLogged = true;
    sessionService.sessionInformation = { token: 'test-token' };
    const forwardedRequests: HttpRequest<unknown>[] = [];
    const next: HttpHandlerFn = forwardedRequest => {
      forwardedRequests.push(forwardedRequest);
      return of(new HttpResponse());
    };

    TestBed.runInInjectionContext(() => customJwtInterceptorFn(request, next));

    expect(forwardedRequests[0].headers.get('Authorization')).toBe('Bearer test-token');
    expect(request.headers.has('Authorization')).toBe(false);
  });
});
