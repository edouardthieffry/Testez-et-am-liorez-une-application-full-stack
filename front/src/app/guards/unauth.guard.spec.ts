import { Router } from '@angular/router';
import { expect, jest } from '@jest/globals';
import { SessionService } from '../core/service/session.service';
import { UnauthGuard } from './unauth.guard';

describe('UnauthGuard', () => {
  const router = { navigate: jest.fn() };
  const sessionService = { isLogged: false };
  const guard = new UnauthGuard(router as unknown as Router, sessionService as SessionService);

  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('allows a logged-out user', () => {
    sessionService.isLogged = false;

    expect(guard.canActivate()).toBe(true);
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('redirects a logged-in user away from public pages', () => {
    sessionService.isLogged = true;

    expect(guard.canActivate()).toBe(false);
    expect(router.navigate).toHaveBeenCalledWith(['rentals']);
  });
});
