import type { Page } from '@playwright/test';

/**
 * Page Object Model and API mock helpers for SafeCarWeb.
 */
export class SafeCarWebPage {
  constructor(public readonly page: Page) {}

  async mockBackendApi(options?: {
    loginSuccess?: boolean;
    loginMessage?: string;
    registerSuccess?: boolean;
    registerMessage?: string;
    damagePercent?: number;
    damages?: string[];
    historyRows?: Array<{
      id: number;
      user_email: string;
      car_name: string;
      scan_date: string;
      interior_score: number;
      exterior_score: number;
      paperwork_score: number;
      status: string;
      description: string;
    }>;
  }) {
    const opts = {
      loginSuccess: true,
      loginMessage: 'Login successful!',
      registerSuccess: true,
      registerMessage: 'Registration successful!',
      damagePercent: 28.5,
      damages: ['dent', 'scratch'],
      historyRows: [],
      ...options,
    };

    await this.page.route('**/login.php', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: opts.loginSuccess ? 'success' : 'error',
          message: opts.loginMessage,
        }),
      });
    });

    await this.page.route('**/register.php', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: opts.registerSuccess ? 'success' : 'error',
          message: opts.registerMessage,
        }),
      });
    });

    await this.page.route('**/forgot_password.php', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({ status: 'success', message: 'OTP has been sent to your email.' }),
      });
    });

    await this.page.route('**/verify_otp.php', async (route) => {
      const postData = route.request().postData() || '';
      const valid = postData.includes('otp=123456');
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: valid ? 'success' : 'error',
          message: valid ? 'OTP verified.' : 'Invalid or expired OTP.',
        }),
      });
    });

    await this.page.route('**/reset_password.php', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({ status: 'success', message: 'Password reset successful!' }),
      });
    });

    await this.page.route('**/detect.php', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          damage_percent: opts.damagePercent,
          damages: opts.damages,
          result_image: 'result_qa_test.jpg',
          input_image: 'input_qa_test.jpg',
        }),
      });
    });

    await this.page.route('**/save_report.php', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({ status: 'success', message: 'Report saved successfully' }),
      });
    });

    await this.page.route('**/get_history.php*', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({ status: 'success', data: opts.historyRows }),
      });
    });
  }

  async loginWithSession(email = 'qa.tester@safecar.local') {
    await this.mockBackendApi();
    await this.page.addInitScript((e) => {
      window.localStorage.setItem('safecar_user_email', e);
    }, email);
    await this.page.goto('/');
  }
}
