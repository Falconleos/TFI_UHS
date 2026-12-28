import { ComponentFixture, TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { provideRouter } from '@angular/router';
import { StaffDashboard } from './staff-dashboard';
import { AuthService } from '../../core/services/auth-service';
import { ThemeService } from '../../core/services/theme-service';

describe('StaffDashboard', () => {
  let component: StaffDashboard;
  let fixture: ComponentFixture<StaffDashboard>;

  const authServiceMock = {
    currentUser: signal(null),
  };

  const themeServiceMock = {
    isDark: signal(true),
    toggleTheme: vi.fn(),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StaffDashboard],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authServiceMock },
        { provide: ThemeService, useValue: themeServiceMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(StaffDashboard);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should switch report tabs', () => {
    component.setReportTab('accounts');
    expect(component.activeReportTab()).toBe('accounts');
  });

  it('should toggle admin preview role', () => {
    component.setPreviewRole('EMPLOYEE');
    authServiceMock.currentUser.set(null);
    expect(component.isAdminView()).toBe(false);

    component.setPreviewRole('ADMIN');
    expect(component.isAdminView()).toBe(true);
  });
});