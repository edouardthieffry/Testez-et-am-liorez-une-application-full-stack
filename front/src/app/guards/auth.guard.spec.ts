import { Router } from '@angular/router';
import { expect, jest } from '@jest/globals';
import { AuthGuard } from './auth.guard';
import { SessionService } from '../core/service/session.service';

describe('AuthGuard', () => {
  const router = { navigate: jest.fn() };
  const sessionService = { isLogged: false };
  const guard = new AuthGuard(router as unknown as Router, sessionService as SessionService);

  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('allows a logged-in user', () => {
    sessionService.isLogged = true;

    expect(guard.canActivate()).toBe(true);
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('redirects a logged-out user to login', () => {
    sessionService.isLogged = false;

    expect(guard.canActivate()).toBe(false);
    expect(router.navigate).toHaveBeenCalledWith(['login']);
  });
});
