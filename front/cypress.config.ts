import { defineConfig } from 'cypress';
import registerCodeCoverageTasks from '@cypress/code-coverage/task';

export default defineConfig({
  videosFolder: 'cypress/videos',
  screenshotsFolder: 'cypress/screenshots',
  fixturesFolder: 'cypress/fixtures',
  video: false,

  e2e: {
    baseUrl: 'http://localhost:4200',

    setupNodeEvents(on, config) {
      registerCodeCoverageTasks(on, config);
      return config;
    }
  }
});
