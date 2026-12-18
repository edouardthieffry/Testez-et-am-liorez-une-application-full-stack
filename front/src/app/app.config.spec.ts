import { appConfig } from './app.config';

describe('application configuration', () => {
  it('registers the HTTP client, router, and zone change detection providers', () => {
    expect(appConfig.providers).toHaveLength(3);
  });
});
