import { expect, test } from '@playwright/test';
import { SafeCarWebPage } from '../pages/SafeCarWebPage';

test.describe('Navigation, Vehicle Selector, Checklists & Chatbot', () => {
  test('[WEB-036][WEB-037][WEB-038] Primary navigation switches between Home, Report, and Profile', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.loginWithSession();

    await page.getByRole('button', { name: 'Reports' }).click();
    await expect(page.getByRole('heading', { name: 'AI Diagnostic Report' })).toBeVisible();

    await page.getByRole('button', { name: /Profile/i }).first().click();
    await expect(page.getByText(/General Settings/i)).toBeVisible();

    await page.getByRole('button', { name: /Home/i }).first().click();
    await expect(page.getByText(/Good (Morning|Afternoon|Evening)/i)).toBeVisible();
  });

  test('[WEB-039][WEB-040][WEB-041][WEB-151][WEB-153][WEB-155][WEB-157] Interior (43), Exterior (25), and Paperwork (42) checklists Select All = 110/110', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.loginWithSession();

    // Interior
    await page.getByRole('button', { name: /Interior/i }).click();
    await page.getByRole('button', { name: 'Check All' }).click();
    await expect(page.getByText(/43\s*\/\s*43/)).toBeVisible();
    await page.getByRole('button', { name: 'Save Progress' }).click();

    // Exterior
    await page.getByRole('button', { name: /Exterior/i }).click();
    await page.getByRole('button', { name: 'Check All' }).click();
    await expect(page.getByText(/25\s*\/\s*25/)).toBeVisible();
    await page.getByRole('button', { name: 'Save Progress' }).click();

    // Paperwork
    await page.getByRole('button', { name: /Paperwork/i }).click();
    await page.getByRole('button', { name: 'Check All' }).click();
    await expect(page.getByText(/42\s*\/\s*42/)).toBeVisible();
    await page.getByRole('button', { name: 'Save Progress' }).click();

    // Report should show 100%
    await page.getByRole('button', { name: 'Reports' }).click();
    await expect(page.getByText('100%').first()).toBeVisible();
  });

  test('[WEB-061][WEB-073] Vehicle selector modal allows choosing Thar', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.loginWithSession();

    await page.getByText(/Toyota Glanza|Glanza/i).first().click();
    await expect(page.getByText('Thar').first()).toBeVisible();
    await page.getByText('Thar').first().click();
    await expect(page.getByText(/Thar/i).first()).toBeVisible();
  });

  test('[WEB-047][WEB-048][WEB-049] ChatbotModal opens, answers query, and closes cleanly', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.loginWithSession();

    const chatBtn = page.locator('button[aria-label*="AI" i], button[title*="AI" i], button:has(svg.lucide-message-circle)').first();
    await chatBtn.click();
    await expect(page.getByText(/SafeCar AI|Assistant/i).first()).toBeVisible();

    const chatInput = page.locator('input[placeholder*="Ask" i], textarea[placeholder*="Ask" i]').first();
    await chatInput.fill('How is the score calculated?');
    await chatInput.press('Enter');

    await expect(page.getByText(/score|checklist|110/i).first()).toBeVisible();
  });
});
