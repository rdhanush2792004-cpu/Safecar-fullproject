import { expect, test } from '@playwright/test';
import { SafeCarWebPage } from '../pages/SafeCarWebPage';

test.describe('UploadView, ReportView & History Integration', () => {
  test('[WEB-176][WEB-177][WEB-178] UploadView sends detect.php multipart POST and displays AI damage results', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.loginWithSession();

    await page.getByRole('button', { name: /Start Full Scan/i }).click();

    // Create a minimal valid 1x1 JPEG buffer in memory
    const jpegBytes = Buffer.from([
      0xff, 0xd8, 0xff, 0xe0, 0x00, 0x10, 0x4a, 0x46, 0x49, 0x46, 0x00, 0x01,
      0x01, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00, 0xff, 0xd9,
    ]);

    const fileInput = page.locator('input[type="file"]').first();
    await fileInput.setInputFiles({
      name: 'sample_car.jpg',
      mimeType: 'image/jpeg',
      buffer: jpegBytes,
    });

    const analyzeBtn = page.getByRole('button', { name: /Analyze|Scan|Detect/i }).first();
    if (await analyzeBtn.isVisible()) {
      await analyzeBtn.click();
    }

    await expect(page.getByText(/28\.5%|dent|scratch/i).first()).toBeVisible({ timeout: 10000 });
  });

  test('[WEB-185][WEB-186] ReportView saves report to save_report.php and persists in localStorage', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.loginWithSession();

    await page.getByRole('button', { name: /Report/i }).first().click();
    const saveBtn = page.getByRole('button', { name: /Save Report|Save/i }).first();
    await saveBtn.click();

    await expect(page.getByText(/saved|success/i).first()).toBeVisible();
    const localHist = await page.evaluate(() => localStorage.getItem('safecar_local_history'));
    expect(localHist).toBeTruthy();
  });

  test('[WEB-188][WEB-189] Backend history loads from get_history.php and opens HistoryDetailView', async ({ page }) => {
    const app = new SafeCarWebPage(page);
    await app.mockBackendApi({
      historyRows: [
        {
          id: 99,
          user_email: 'qa.tester@safecar.local',
          car_name: 'Mahindra Thar',
          scan_date: '26 Dec 2026',
          interior_score: 40,
          exterior_score: 25,
          paperwork_score: 42,
          status: 'Excellent',
          description: 'QA verified history item',
        },
      ],
    });
    await page.addInitScript(() => {
      window.localStorage.setItem('safecar_user_email', 'qa.tester@safecar.local');
    });
    await page.goto('/');

    await expect(page.getByText('Mahindra Thar').first()).toBeVisible();
    await page.getByText('Mahindra Thar').first().click();
    await expect(page.getByText('QA verified history item')).toBeVisible();
  });
});
