# Test Accounts

## User H5
- Username: `demo_user`
- Password: `123456`
- Source: `backend/sql/demo_data.sql`

## Admin
- Username: `admin`
- Password: `admin123456`
- Source:
  - Defaults in `backend/sky-server/src/main/resources/application.yml`
  - Can be overridden by env vars `ADMIN_USERNAME` and `ADMIN_PASSWORD`

## Merchant
- Account: `1` or `Sky Demo Kitchen` or `13800000001`
- Password: `merchant123456`
- Source:
  - Merchant identity from `backend/sql/demo_data.sql`
  - Password default from `application.yml` key `sky.auth.merchant-password`
  - Can be overridden by env var `MERCHANT_PASSWORD`
