import { routes } from './app.routes';
import { AuthGuard } from './guards/auth.guard';
import { UnauthGuard } from './guards/unauth.guard';
import { DetailComponent } from './pages/sessions/components/detail/detail.component';
import { FormComponent } from './pages/sessions/components/form/form.component';
import { ListComponent } from './pages/sessions/components/list/list.component';

describe('application routes', () => {
  it('redirects the root and unknown paths to their expected pages', () => {
    expect(routes.find(route => route.path === '')?.redirectTo).toBe('login');
    expect(routes.find(route => route.path === '**')?.redirectTo).toBe('404');
  });

  it('protects public and private pages with the matching guards', () => {
    expect(routes.find(route => route.path === 'login')?.canActivate).toContain(UnauthGuard);
    expect(routes.find(route => route.path === 'register')?.canActivate).toContain(UnauthGuard);
    expect(routes.find(route => route.path === 'sessions')?.canActivate).toContain(AuthGuard);
    expect(routes.find(route => route.path === 'me')?.canActivate).toContain(AuthGuard);
  });

  it('defines the session list, detail, create, and update routes', () => {
    const children = routes.find(route => route.path === 'sessions')?.children ?? [];

    expect(children.find(route => route.path === '')?.component).toBe(ListComponent);
    expect(children.find(route => route.path === 'detail/:id')?.component).toBe(DetailComponent);
    expect(children.find(route => route.path === 'create')?.component).toBe(FormComponent);
    expect(children.find(route => route.path === 'update/:id')?.component).toBe(FormComponent);
  });
});
