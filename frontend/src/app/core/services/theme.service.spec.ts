import { TestBed } from '@angular/core/testing';
import { ThemeService } from './theme.service';

describe('ThemeService', () => {
  beforeEach(() => localStorage.clear());

  it('starts in light mode and toggles the document theme', () => {
    const service = TestBed.inject(ThemeService);
    expect(service.theme()).toBe('light');
    service.toggleTheme();
    TestBed.flushEffects();
    expect(service.theme()).toBe('dark');
    expect(document.documentElement.getAttribute('data-bs-theme')).toBe('dark');
    expect(localStorage.getItem('gmud-theme')).toBe('dark');
    service.toggleTheme();
    TestBed.flushEffects();
    expect(service.isDark()).toBe(false);
  });

  it('restores a valid saved theme', () => {
    localStorage.setItem('gmud-theme', 'dark');
    expect(TestBed.inject(ThemeService).isDark()).toBe(true);
    TestBed.flushEffects();
  });
});
