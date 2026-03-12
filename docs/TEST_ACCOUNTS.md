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

## Coupon Guide
- Login first:
  - Existing demo user: `demo_user / 123456`
  - Or register a new user from `user-h5`
- Entry points:
  - Home page coupon banner
  - User center -> `优惠券`
- Seeded coupon center examples:
  - `新客尝鲜券`
  - `晚高峰满减券`
  - `夜宵折扣券`
  - `甜品加购券`
  - `周末大额券`
- After receiving a coupon:
  - Open checkout page
  - If order amount reaches the threshold, the coupon appears in the selector automatically
- Demo user has seeded history too:
  - Unused coupons in `我的券`
  - One used coupon in `已使用`
