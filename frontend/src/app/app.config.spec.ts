import { appConfig } from './app.config';

describe('Angular application configuration', () => {
  it('registers router and HTTP providers', () => {
    expect(appConfig.providers.length).toBeGreaterThanOrEqual(3);
  });
});
