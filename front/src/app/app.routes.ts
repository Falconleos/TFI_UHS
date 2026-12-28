import { Routes } from '@angular/router';
import { LandingPage } from './pages/landing-page/landing-page';
import { Register } from './pages/register/register';
import { Login } from './pages/login/login';
import { UserData } from './components/user-data/user-data';
import { StaffDashboard } from './pages/staff-dashboard/staff-dashboard';
import { InicioComponent } from './components/inicio-component/inicio-component';
import { EmployeeComponent } from './components/employee-component/employee-component';
import { EmployeeCreate } from './components/employee-create/employee-create';
import { UserComponent } from './components/user-component/user-component';
import { UserCreateComponent } from './components/user-create-component/user-create-component';
import { authGuard, staffGuard } from './core/guards/auth-guard';

export const routes: Routes = [
  { path: '', component: LandingPage, pathMatch: 'full' },
  { path: 'register', component: Register },
  { path: 'login', component: Login },
  { path: 'user-data', component: UserData, canActivate: [authGuard] },
  {
    path: 'staff-dashboard',
    component: StaffDashboard,
    canActivate: [authGuard, staffGuard],
    children: [
      { path: '', component: InicioComponent, pathMatch: 'full' },
      { path: 'employees', component: EmployeeComponent },
      { path: 'employees/new', component: EmployeeCreate },
      { path: 'users', component: UserComponent },
      { path: 'users/new', component: UserCreateComponent },
    ],
  },
  { path: '**', redirectTo: '' },
];