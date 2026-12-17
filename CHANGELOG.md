# Changelog

## 3.2.0

Datatrans client additions for the mobile-SDK payment flow:

- Add `DatatransInitializeTransactionOption` with `returnMobileToken` and `createAlias`, and a new
  `option` field on `DatatransInitializeTransaction`, including its builder and `toBuilder`.
- `DatatransInitializeTransactionResponse`: add `mobileToken` and make `redirectUrl` nullable,
  since the mobile-token flow does not return a `Location` header. Exactly one of `redirectUrl`
  and `mobileToken` is non-null, enforced by `@ExactlyOneNotNull`.
- `DatatransTransactionClient.initializeTransaction` only sets `redirectUrl` from the `Location`
  header when it is present, and a new overload accepts an `Idempotency-Key`, which
  `DatatransTransactionsFeignClient` forwards as an optional request header. The response is
  validated: a request with `option.returnMobileToken=true` must yield a `mobileToken`, otherwise
  a `redirectUrl`.

## 3.1.0

- `uetlib-parent` updated to
  `2026.11.5`: [Changelog/2026.11.5](https://github.com/UbiqueInnovation/uetlib-parent/blob/main/CHANGELOG.md#2026115) [Diff/2026.11.1-2026.11.5](https://github.com/UbiqueInnovation/uetlib-parent/compare/v2026.11.1...v2026.11.5)
- `uetlib-core` updated to
  `3.1.0`: [Changelog/3.1.0](https://github.com/UbiqueInnovation/uetlib-core/blob/main/CHANGELOG.md#310) [Diff/3.0.1-3.1.0](https://github.com/UbiqueInnovation/uetlib-core/compare/v3.0.1...v3.1.0)
- `uetlib-spring-boot` updated to
  `4.1.0`: [Changelog/4.1.0](https://github.com/UbiqueInnovation/uetlib-spring-boot/blob/main/CHANGELOG.md#410) [Diff/4.0.2-4.1.0](https://github.com/UbiqueInnovation/uetlib-spring-boot/compare/v4.0.2...v4.1.0)
- `uetlib-spring-cloud` updated to
  `3.1.0`: [Changelog/3.1.0](https://github.com/UbiqueInnovation/uetlib-spring-cloud/blob/main/CHANGELOG.md#310) [Diff/3.0.1-3.1.0](https://github.com/UbiqueInnovation/uetlib-spring-cloud/compare/v3.0.1...v3.1.0)
- Updated dependencies and actions.

- Fix empty Javadoc tags reported by Error Prone's default checks.

## 3.0.3

- Build pull requests, including forks, and pushes to `main` instead of every branch push; use shared Maven
  workflows at `v1.1.1`.
- Use shared Maven workflows at `v1.1.0`: wait for the SonarCloud quality gate and analyse with the
  uetlib-only Sonar token.
- Use shared Maven build and publish workflows at `v1.0.0` to enforce formatting checks in CI.

## 3.0.2

- Migrate payment provider and Datatrans client configuration properties to `ch.uetlib.*`, including credential
  placeholders and tests.
- Align the Spring Boot dependency with the configuration migration release.
- Update to Spring Boot 4.1.2 / Spring Cloud 2025.1.4
- Update to PostFinance Java SDK 10.0.0

## 3.0.0

- Rename uetlib configuration keys and property references to `ch.uetlib.*`, including Spring bindings, `@Value`,
  conditions, scheduling expressions and configuration files. Migrate external deployment configuration as well.

- Move Java packages and class references from `ch.ubique.uetlib` to `ch.uetlib`.

### Breaking changes

- Inline the Datatrans API client model and service into `uetlib-payment-datatrans`. Replace the old
  `ch.ubique.datatrans:datatrans-api-client-model` / `datatrans-api-client-service` dependencies with
  `ch.uetlib:uetlib-payment-datatrans:3.0.0`; packages move to `ch.uetlib.payment.datatrans.client`. The migration
  recipe handles these changes. Existing client credentials and provider configuration keys remain unchanged.

- Move Java packages from `ch.ubique.backend` to `ch.uetlib`, including class-name resources. The combined OpenRewrite
  migration also renames known Spring configuration keys to `ch.uetlib.*`.
- Remove the inherited Ubique Artifactory repository and deployment destination; private consumers must configure their
  own registry.
- Add Apache-2.0 licensing for original code, preserve third-party licenses, and add public project metadata and
  contribution/security guidance.

- Move Maven coordinates from `ch.ubique:uetlib-*` to `ch.uetlib:uetlib-*`.
- Align uetlib parent, BOM and library references with the migration releases.

### Migration

After the migration releases and `uetlib-rewrite` are published, run this from the consuming project, then review the
diff and run its tests:

```sh
mvn -U org.openrewrite.maven:rewrite-maven-plugin:6.46.1:run \
  -Drewrite.recipeArtifactCoordinates=ch.uetlib:uetlib-rewrite:RELEASE \
  -Drewrite.activeRecipes=ch.uetlib.MigrateToPublicUetlib
```

The recipe updates Maven coordinates/versions, Java references and known class-name resources. Review application-owned
packages under the old namespace, Kotlin, reflection patterns, native-access module flags and persisted class names
separately. Use `:dryRun` instead of `:run` to preview a patch.

## 2.0.8 - 2026-08-25

### Fixed

- Treat PostFinance webhook header names case-insensitively when validating signatures.

## 2.0.7 - 2026-08-24

- latest uetlib parent
- version updates

## 2.0.5 - 2026-08-24

### Added

- Allow applications to force the PostFinance test or production transaction environment.

## 2.0.4 - 2026-08-07

### Improved

- Validate PostFinance auth key directly on config properties with a new annotation. Gives nicer errors on startup,
  like:
  ```
  Binding to target ch.ubique.backend.payment.postfinance.PostfinancePaymentProviderProperties failed:
  
  Property: ch.ubique.backend.payment.postfinance.authKey
  Value: "OuXBRclhF5Ab0E44gBb+A="
  Origin: class path resource [application.properties] - 102:48
  Reason: Expected a Base64-encoded key with at least 256 bits for HS256 signing.
  ```

## 2.0.3 - 2026-08-04

### Fixed

- Use only the PostFinance Lightbox URL when initializing a transaction.

## 2.0.1

- updated actions to not run tests twice for sonar
- update uetlib version

## 2.0.0 - 2026-07-22

- Upgrade Spring Boot 4 / Jackson 3
- Update to `datatrans-api-client:1.0.0`
- extend `uetlib-parent` and align with uetlib conventions
- null-marked

## 1.0.3 - 2026-07-10

### Added

- Add opt-in, redacted full HTTP request and response logging for PostFinance.

## 1.0.2 - 2026-07-10

### Changed

- Upgrade the PostFinance Java SDK to 9.5.0.

## 1.0.1 - 2026-07-07

### Changed

- Upgrade the PostFinance Java SDK to 9.4.0.

## 1.0.0 - 2026-04-10

### Added

- Initial standalone payment abstractions and provider modules.
