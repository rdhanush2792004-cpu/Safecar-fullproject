import { expect, test } from '@playwright/test';
import { SafeCarWebPage } from '../pages/SafeCarWebPage';

test.describe('Website Launch & Authentication', () => {
  test('[WEB-001][WEB-002] Initial load renders AuthScreen with zero console errors', async ({ page }) => {
    const pageErrors: string[] = [];
    page.on('pageerror', (err) => pageErrors.push(err.message));

    await page.goto('/');
    await expect(page.locator('input[type="email"]')).toBeVisible();
    await expect(page.locator('input[type="password"]')).toBeVisible();
    expect(pageErrors).toEqual([]);
  });

  test('[WEB-003] Auto-login when safecar_user_email is in localStorage', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.loginWithSession('qa.tester@safecar.local');
    await expect(page.getByText(/Good (Morning|Afternoon|Evening)/i)).toBeVisible();
  });

  test('[WEB-004][WEB-019] Login with valid credentials persists email and opens HomeView', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.mockBackendApi({ loginSuccess: true });
    await page.goto('/');

    await page.locator('input[type="email"]').fill('qa.tester@safecar.local');
    await page.locator('input[type="password"]').fill('SafeCarTest!2026');
    await page.locator('button[type="submit"]').click();

    await expect(page.getByText(/Good (Morning|Afternoon|Evening)/i)).toBeVisible();
    const storedEmail = await page.evaluate(() => localStorage.getItem('safecar_user_email'));
    expect(storedEmail).toBe('qa.tester@safecar.local');
  });

  test('[WEB-005] Invalid password shows backend error message', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.mockBackendApi({ loginSuccess: false, loginMessage: 'Invalid password.' });
    await page.goto('/');

    await page.locator('input[type="email"]').fill('qa.tester@safecar.local');
    await page.locator('input[type="password"]').fill('WrongPass');
    await page.locator('button[type="submit"]').click();

    await expect(page.getByText('Invalid password.')).toBeVisible();
  });

  test('[WEB-007] Empty email/password shows client validation error', async ({ page }) => {
    await page.goto('/');
    await page.locator('button[type="submit"]').click();
    await expect(page.getByText(/Please fill in both email and password/i)).toBeVisible();
  });

  test('[WEB-009] Register new user succeeds and returns to login mode', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.mockBackendApi({ registerSuccess: true });
    await page.goto('/');

    await page.getByRole('button', { name: /Sign Up|Register|Create Account/i }).first().click();
    await page.locator('input[type="email"]').fill('new.user@safecar.local');
    await page.locator('input[type="password"]').fill('NewPass!2026');
    await page.locator('button[type="submit"]').click();

    await expect(page.getByText(/Registration successful/i)).toBeVisible();
  });

  test('[WEB-012][WEB-013][WEB-014][WEB-015] Forgot password OTP flow validates OTP', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.mockBackendApi();
    await page.goto('/');

    await page.getByRole('button', { name: /Forgot Password/i }).click();
    await page.locator('input[type="email"]').fill('qa.tester@safecar.local');
    await page.locator('button[type="submit"]').click();

    await expect(page.getByPlaceholder(/OTP|6-digit/i)).toBeVisible();
    await page.getByPlaceholder(/OTP|6-digit/i).fill('000000');
    await page.locator('button[type="submit"]').click();
    await expect(page.getByText(/Invalid or expired OTP/i)).toBeVisible();

    await page.getByPlaceholder('6-digit OTP').fill('123456');
    await page.locator('button[type="submit"]').click();
    await expect(page.getByPlaceholder('New Password', { exact: true })).toBeVisible();
  });

  test('[WEB-017] Network failure on login displays graceful error banner', async ({ page }) => {
    await page.route('**/login.php', (route) => route.abort());
    await page.goto('/');

    await page.locator('input[type="email"]').fill('qa.tester@safecar.local');
    await page.locator('input[type="password"]').fill('SafeCarTest!2026');
    await page.locator('button[type="submit"]').click();

    await expect(page.getByText(/Unable to reach SafeCar backend/i)).toBeVisible();
  });
});
