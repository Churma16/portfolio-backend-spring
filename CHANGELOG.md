# Changelog

All notable changes to this project will be documented in this file. See [commit-and-tag-version](https://github.com/absolute-version/commit-and-tag-version) for commit guidelines.

## [1.4.1](https://github.com/Churma16/portfolio-backend-spring/compare/v1.4.0...v1.4.1) (2026-11-28)

## [1.4.0](https://github.com/Churma16/portfolio-backend-spring/compare/v1.3.0...v1.4.0) (2026-11-24)

### Features

* implement non-blocking HTTP telemetry interceptor and contact event dispatching ([#10](https://github.com/Churma16/portfolio-backend-spring/issues/10)) ([c327ec5](https://github.com/Churma16/portfolio-backend-spring/commit/c327ec5dca70b5b93428757e328d1d270b00d95a))

## [1.3.0](https://github.com/Churma16/portfolio-backend-spring/compare/v1.2.0...v1.3.0) (2026-11-24)

### Features

* dispatch contact form notifications to portfolio-notifier ([#9](https://github.com/Churma16/portfolio-backend-spring/issues/9)) ([bc24cd9](https://github.com/Churma16/portfolio-backend-spring/commit/bc24cd9642e376028478b73a4d8ef16a030130cc))

## [1.2.0](https://github.com/Churma16/portfolio-backend-spring/compare/v1.1.10...v1.2.0) (2026-11-23)

### Features

* **cache:** add admin cache flush controller, tests and configure redis db 4 isolation ([#8](https://github.com/Churma16/portfolio-backend-spring/issues/8)) ([4078ea5](https://github.com/Churma16/portfolio-backend-spring/commit/4078ea5834fe2d2fce1ef5abdba3d17583504076))

## [1.1.10](https://github.com/Churma16/portfolio-backend-spring/compare/v1.1.9...v1.1.10) (2026-11-23)

## [1.1.9](https://github.com/Churma16/portfolio-backend-spring/compare/v1.1.8...v1.1.9) (2026-11-23)

## [1.1.8](https://github.com/Churma16/portfolio-backend-spring/compare/v1.1.7...v1.1.8) (2026-11-15)

### Bug Fixes

* **p0:** prevent relationship wipes on PUT, null login NPE, and validation crashes (Phase 1 Triage) ([#2](https://github.com/Churma16/portfolio-backend-spring/issues/2)) ([b0e411b](https://github.com/Churma16/portfolio-backend-spring/commit/b0e411bcfba372e1e7d83b12f8e79a629ee2f8c7)), references [#1](https://github.com/Churma16/portfolio-backend-spring/issues/1)

## [1.1.7](https://github.com/Churma16/portfolio-backend-spring/compare/v1.1.6...v1.1.7) (2026-10-05)

## [1.1.6](https://github.com/Churma16/portfolio-backend-spring/compare/v1.1.5...v1.1.6) (2026-08-26)


### Bug Fixes

* **health:** implement ping check for redis health and processing time calculation ([7d6ca6a](https://github.com/Churma16/portfolio-backend-spring/commit/7d6ca6a711e35acca88409b9b5eac712ccb56e64))
* **health:** update health check endpoint payload structure to include redis status ([e054ed2](https://github.com/Churma16/portfolio-backend-spring/commit/e054ed2fb7b6125acf79117f1ca60658958fb34f))

## [1.1.5](https://github.com/Churma16/portfolio-backend-spring/compare/v1.1.4...v1.1.5) (2026-08-24)


### Bug Fixes

* **model:** configure snake_case serialization and relation ID getters across models ([42b3d93](https://github.com/Churma16/portfolio-backend-spring/commit/42b3d933904e3a47505b5085c03703ef591348b6))

## [1.1.4](https://github.com/Churma16/portfolio-backend-spring/compare/v1.1.3...v1.1.4) (2026-08-24)

## [1.1.3](https://github.com/Churma16/portfolio-backend-spring/compare/v1.1.2...v1.1.3) (2026-08-24)

## [1.1.2](https://github.com/Churma16/portfolio-backend-spring/compare/v1.1.1...v1.1.2) (2026-08-24)

## [1.1.1](https://github.com/Churma16/portfolio-backend-spring/compare/v1.1.0...v1.1.1) (2026-08-24)

## 1.1.0 (2026-08-24)


### Features

* **controller:** standardize controller response wrappers with ApiResponse DTO ([c66ee2c](https://github.com/Churma16/portfolio-backend-spring/commit/c66ee2cfc12c52fc102db71ad8798a2bfc5f9714))
* initial commit for java portfolio api ([57f722b](https://github.com/Churma16/portfolio-backend-spring/commit/57f722bc785a6a4ba6934ef1b638080a1f14c0df))
