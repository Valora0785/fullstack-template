USE funding;

ALTER TABLE app_user
    ADD COLUMN is_global_admin BOOLEAN NOT NULL DEFAULT FALSE;

-- 在 IDEA 找到要转换的账号。按登录账号精确授权。
-- SELECT username, display_name FROM app_user WHERE display_name = '验收管理员';
-- UPDATE app_user SET is_global_admin = TRUE WHERE username = '替换成实际登录账号';