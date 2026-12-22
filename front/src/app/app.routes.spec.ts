import { expect } from '@jest/globals';

import { routes } from './app.routes';
import { AuthGuard } from './guards/auth.guard';
import { UnauthGuard } from './guards/unauth.guard';

import { MeComponent } from './components/me/me.component';
import { NotFoundComponent } from './pages/not-found/not-found.component';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { ListComponent } from './pages/sessions/components/list/list.component';
import { DetailComponent } from './pages/sessions/components/detail/detail.component';
import { FormComponent } from './pages/sessions/components/form/form.component';

describe('Application routes', () => {

  it('should redirect the root path to login', () => {
    const route = routes.find(route => route.path === '');

    expect(route).toMatchObject({
      pathMatch: 'full',
      redirectTo: 'login'
    });
  });

  it('should configure the register route with UnauthGuard', () => {
    const route = routes.find(route => route.path === 'register');

    expect(route).toMatchObject({
      component: RegisterComponent,
      canActivate: [UnauthGuard]
    });
  });

  it('should configure the login route with UnauthGuard', () => {
    const route = routes.find(route => route.path === 'login');

    expect(route).toMatchObject({
      component: LoginComponent,
      canActivate: [UnauthGuard]
    });
  });

  it('should protect the sessions routes with AuthGuard', () => {
    const route = routes.find(route => route.path === 'sessions');

    expect(route?.canActivate).toEqual([AuthGuard]);
  });

  it('should configure the session list route', () => {
    const route = routes
      .find(route => route.path === 'sessions')
      ?.children?.find(route => route.path === '');

    expect(route).toMatchObject({
      component: ListComponent,
      data: { title: 'Sessions' }
    });
  });

  it('should configure the session detail route', () => {
    const route = routes
      .find(route => route.path === 'sessions')
      ?.children?.find(route => route.path === 'detail/:id');

    expect(route).toMatchObject({
      component: DetailComponent,
      data: { title: 'Sessions - detail' }
    });
  });

  it('should configure the session creation route', () => {
    const route = routes
      .find(route => route.path === 'sessions')
      ?.children?.find(route => route.path === 'create');

    expect(route).toMatchObject({
      component: FormComponent,
      data: { title: 'Sessions - create' }
    });
  });

  it('should configure the session update route', () => {
    const route = routes
      .find(route => route.path === 'sessions')
      ?.children?.find(route => route.path === 'update/:id');

    expect(route).toMatchObject({
      component: FormComponent,
      data: { title: 'Sessions - update' }
    });
  });

  it('should protect the user account route with AuthGuard', () => {
    const route = routes.find(route => route.path === 'me');

    expect(route).toMatchObject({
      component: MeComponent,
      canActivate: [AuthGuard]
    });
  });

  it('should configure the not found route', () => {
    const route = routes.find(route => route.path === '404');

    expect(route?.component).toBe(NotFoundComponent);
  });

  it('should redirect unknown routes to the not found page', () => {
    const route = routes.find(route => route.path === '**');

    expect(route?.redirectTo).toBe('404');
  });

  it('should declare the wildcard route last', () => {
    expect(routes[routes.length - 1].path).toBe('**');
  });

});
