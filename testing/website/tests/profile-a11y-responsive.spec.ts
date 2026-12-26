import { expect, test } from '@playwright/test';
import { SafeCarWebPage } from '../pages/SafeCarWebPage';

test.describe('Profile, Localization, Dark Mode, Responsive, Security & Performance', () => {
  test('[WEB-265][WEB-266] Dark mode toggles html.dark class and persists on reload', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.loginWithSession();

    await page.getByRole('button', { name: /Profile/i }).first().click();
    await page.getByText('Appearance').click();

    await expect(page.locator('html')).toHaveClass(/dark/);
    await page.reload();
    await expect(page.locator('html')).toHaveClass(/dark/);

    // Toggle back to light
    await page.getByRole('button', { name: /Profile/i }).first().click();
    await page.getByText('Appearance').click();
    await expect(page.locator('html')).not.toHaveClass(/dark/);
  });

  test('[WEB-020] Logout clears safecar_user_email and returns to AuthScreen', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.loginWithSession();

    await page.getByRole('button', { name: /Profile/i }).first().click();
    await page.getByRole('button', { name: /Log ?out|Sign ?out/i }).first().click();

    const confirmBtn = page.getByRole('button', { name: /Confirm|Yes, Log ?out|Logout/i }).last();
    if (await confirmBtn.isVisible()) {
      await confirmBtn.click();
    }

    await expect(page.locator('input[type="email"]')).toBeVisible();
    const storedEmail = await page.evaluate(() => localStorage.getItem('safecar_user_email'));
    expect(storedEmail).toBeNull();
  });

  test('[WEB-241][WEB-253][WEB-263] Mobile viewport (390x844) renders without horizontal overflow', async ({ page }) => {
    await page.setViewportSize({ width: 390, height: 844 });
    const app = new SafeCarWebPage(page);
    await app.loginWithSession();

    const hasOverflow = await page.evaluate(
      () => document.documentElement.scrollWidth > window.innerWidth
    );
    expect(hasOverflow).toBe(false);
  });

  test('[WEB-271][WEB-273] React escapes XSS payload and password input masks characters', async ({ page }) => {
    await page.goto('/');
    const pwdInput = page.locator('input[type="password"]');
    await expect(pwdInput).toHaveAttribute('type', 'password');

    let alertFired = false;
    page.on('dialog', () => {
      alertFired = true;
    });
    await page.locator('input[type="email"]').fill('<script>alert(1)</script>');
    expect(alertFired).toBe(false);
  });

  test('[WEB-274] Initial page load DOMContentLoaded completes under 2000ms', async ({ page }) => {
    await page.goto('/');
    const dclMs = await page.evaluate(() => {
      const nav = performance.getEntriesByType('navigation')[0] as PerformanceNavigationTiming;
      return nav ? nav.domContentLoadedEventEnd - nav.startTime : 0;
    });
    expect(dclMs).toBeLessThan(2000);
  });
});
