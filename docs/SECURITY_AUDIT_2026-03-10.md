# Security Audit 2026-03-10

## Scope

- Backend authentication and authorization
- File upload and download paths
- Password storage and credential defaults
- Production startup safeguards
- Regression tests and coverage gates

## Confirmed Findings

### High

- JWT tokens were accepted based only on signature validity. Request path role isolation was not enforced, so a normal user token could reach `/admin/**`.
- File handling accepted broad input without a strict normalization strategy and lacked targeted tests for invalid file names, unsupported extensions, and oversized payloads.
- Default JWT secret, default admin password, default merchant password, and wildcard CORS could be carried into production without a hard failure.

### Medium

- User passwords used legacy MD5 values in existing data and needed a safe upgrade path.
- Security-sensitive paths had incomplete regression coverage, which made future refactors risky.

## Implemented Fixes

### Authorization

- Added JWT role claims and role-aware request path enforcement in `JwtTokenInterceptor`.
- Preserved backward compatibility for legacy admin and merchant tokens by inferring role from the legacy token shape.

### Password Security

- Added `PasswordUtil` with PBKDF2 hashing.
- Upgraded `UserServiceImpl` registration and password change flows to use PBKDF2 hashes.
- Added transparent login-time upgrade for legacy MD5 user passwords.
- Allowed backoffice configured passwords to be provided either as plaintext or PBKDF2 hashes for safer deployment migration.

### File Handling

- Hardened `CommonController` with filename normalization, extension allowlists, image size limits, deterministic upload directory handling, and safer download response generation.
- Tightened avatar file persistence in `UserServiceImpl` to normalize upload paths before writing.

### Production Safeguards

- Added `ProductionSecurityValidator` to fail fast in the `prod` profile when insecure defaults are still configured.

## Test Coverage Added or Updated

- `JwtTokenInterceptorTest`
- `CommonControllerTest`
- `ProductionSecurityValidatorTest`
- `BackofficeAuthServiceImplTest`
- `UserServiceImplTest`
- `WebMvcConfigurationTest`

## Validation

- `.\maven\bin\mvn.cmd -f backend/pom.xml test`
- `.\maven\bin\mvn.cmd -f backend/pom.xml verify`

Result:

- 384 tests passed
- JaCoCo check passed
- Maven `verify` passed end-to-end

## Residual Risk

- `/upload/**` static resources remain publicly readable by design. If private attachments are introduced later, they should be moved to a separate storage path and served through an authenticated controller instead of the public resource handler.
- Service-layer coverage hotspots are still concentrated in `UserAddressServiceImpl`, `CouponServiceImpl`, and `OrderServiceImpl`.

## Suggested Next Step

- Continue with `UserAddressServiceImpl` branch coverage first, then `CouponServiceImpl`, then `OrderServiceImpl`.
