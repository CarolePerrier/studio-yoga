module.exports = {
  preset: 'jest-preset-angular',

  setupFilesAfterEnv: ['<rootDir>/setup-jest.ts'],

  moduleNameMapper: {
    '^@core/(.*)$': '<rootDir>/src/app/core/$1'
  },

  roots: ['<rootDir>/src'],

  modulePaths: ['<rootDir>'],

  moduleDirectories: ['node_modules'],

  testMatch: ['**/*.spec.ts'],

  bail: false,
  verbose: true,

  clearMocks: true,
  restoreMocks: true,

  collectCoverage: false,

  collectCoverageFrom: [
    'src/app/**/*.ts',
    '!src/app/**/*.spec.ts',
    '!src/app/**/*.d.ts'
  ],

  coverageDirectory: '<rootDir>/coverage/jest',

  coverageReporters: [
    'text',
    'text-summary',
    'html',
    'lcov'
  ],

  coverageThreshold: {
    global: {
      statements: 80,
      branches: 80,
      functions: 80,
      lines: 80
    }
  }
};
