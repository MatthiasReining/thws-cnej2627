// @ts-check
const path = require('node:path');
const { defineConfig, devices } = require('@playwright/test');

/**
 * System tests for kurse/frontend. Both servers are started on demand and
 * reused when they already run:
 * - the backend from its packaged jar (build it first: cd ../../service && ./mvnw package),
 * - the frontend with jwebserver, the static file server of the JDK — no Node server.
 * The tests open views by navigating inside the app, so no index.html fallback is needed.
 * Every test deletes the courses it created.
 * @see https://playwright.dev/docs/test-configuration
 */
const APP = path.resolve(__dirname, '../app/src');

module.exports = defineConfig({
  testDir: './tests',
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 2 : 0,
  workers: process.env.CI ? 1 : undefined,
  reporter: [['list'], ['html', { open: 'never' }]],
  use: {
    baseURL: 'http://127.0.0.1:3000',
    trace: 'on-first-retry',
  },
  projects: [
    { name: 'chromium', use: { ...devices['Desktop Chrome'] } },
    { name: 'firefox', use: { ...devices['Desktop Firefox'] } },
    // Playwright's WebKit build for Windows crashes on same-document view transitions;
    // Safari on macOS/iOS supports them. Reduced motion makes the router skip the transition.
    { name: 'webkit', use: { ...devices['Desktop Safari'], contextOptions: { reducedMotion: 'reduce' } } },
  ],
  webServer: [
    {
      command: 'java -jar ../../service/target/quarkus-app/quarkus-run.jar',
      url: 'http://localhost:8080/q/health/ready',
      reuseExistingServer: true,
      timeout: 60_000,
    },
    {
      command: `jwebserver --port 3000 --bind-address 127.0.0.1 --directory "${APP}"`,
      url: 'http://127.0.0.1:3000',
      reuseExistingServer: true,
      timeout: 60_000,
    },
  ],
});
