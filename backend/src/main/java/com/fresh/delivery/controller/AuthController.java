package com.fresh.delivery.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fresh.delivery.dto.LoginDTO;
import com.fresh.delivery.dto.RegisterDTO;
import com.fresh.delivery.entity.*;
import com.fresh.delivery.mapper.*;
import com.fresh.delivery.util.JwtUtil;
import com.fresh.delivery.util.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final RiderMapper riderMapper;
    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Value("${wechat.appid}")
    private String wxAppid;

    @Value("${wechat.secret}")
    private String wxSecret;

    /**
     * 微信小程序登录
     * POST /api/auth/wx-login
     * Body: { code, nickname, avatar }
     * 用 code 换取 openid，已有账号直接登录，新用户自动注册
     */
    @PostMapping("/wx-login")
    public R<?> wxLogin(@RequestBody Map<String, String> body) {
        String code = body.get("code");
        if (code == null || code.isBlank()) return R.fail("缺少微信登录凭证 code");

        // 调用微信接口换取 openid
        String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                wxAppid, wxSecret, code);
        Map<?, ?> wxResp;
        try {
            // 微信接口有时返回 text/plain，需用 String 接收再手动解析
            org.springframework.web.client.RestTemplate rt = new org.springframework.web.client.RestTemplate();
            rt.getMessageConverters().add(0,
                new org.springframework.http.converter.StringHttpMessageConverter(java.nio.charset.StandardCharsets.UTF_8));
            String rawJson = rt.getForObject(url, String.class);
            wxResp = new com.fasterxml.jackson.databind.ObjectMapper().readValue(rawJson, java.util.Map.class);
        } catch (Exception e) {
            return R.fail("请求微信接口失败：" + e.getMessage());
        }
        if (wxResp == null) return R.fail("微信接口无响应");
        if (wxResp.containsKey("errcode") && !Integer.valueOf(0).equals(wxResp.get("errcode"))) {
            return R.fail("微信登录失败：" + wxResp.get("errmsg"));
        }
        String openid = (String) wxResp.get("openid");
        if (openid == null || openid.isBlank()) return R.fail("获取 openid 失败");

        String role     = body.getOrDefault("role", "user");
        String nickname = body.getOrDefault("nickname", "");
        String avatar   = body.getOrDefault("avatar", "");

        // ── 商户微信登录 ──
        if ("merchant".equals(role)) {
            Merchant m = merchantMapper.selectOne(new LambdaQueryWrapper<Merchant>().eq(Merchant::getOpenid, openid));
            if (m == null) {
                m = new Merchant();
                m.setOpenid(openid);
                m.setName(nickname.isBlank() ? "微信商户" : nickname);
                m.setLogo(avatar);
                m.setPhone("wx_" + openid.substring(0, 8));
                m.setPassword(passwordEncoder.encode(openid));
                m.setStatus(1);
                m.setIsOpen(0);
                merchantMapper.insert(m);
            } else {
                boolean changed = false;
                if (!nickname.isBlank()) { m.setName(nickname); changed = true; }
                if (!avatar.isBlank())   { m.setLogo(avatar);   changed = true; }
                if (changed) merchantMapper.updateById(m);
            }
            if (m.getStatus() == 0) return R.fail("账号待审核，请等待管理员审核");
            if (m.getStatus() == 3) return R.fail("账号已被禁用");
            String token = jwtUtil.generateToken(m.getId(), "merchant");
            return R.ok(buildTokenResponse(m.getId(), m.getName(), m.getLogo(), "merchant", token));
        }

        // ── 骑手微信登录 ──
        if ("rider".equals(role)) {
            Rider r = riderMapper.selectOne(new LambdaQueryWrapper<Rider>().eq(Rider::getOpenid, openid));
            if (r == null) {
                r = new Rider();
                r.setOpenid(openid);
                r.setName(nickname.isBlank() ? "微信骑手" : nickname);
                r.setAvatar(avatar);
                r.setPhone("wx_" + openid.substring(0, 8));
                r.setPassword(passwordEncoder.encode(openid));
                r.setStatus(1);
                r.setIsOnline(0);
                riderMapper.insert(r);
            } else {
                boolean changed = false;
                if (!nickname.isBlank()) { r.setName(nickname);   changed = true; }
                if (!avatar.isBlank())   { r.setAvatar(avatar);   changed = true; }
                if (changed) riderMapper.updateById(r);
            }
            if (r.getStatus() == 0) return R.fail("账号已被禁用");
            String token = jwtUtil.generateToken(r.getId(), "rider");
            return R.ok(buildTokenResponse(r.getId(), r.getName(), r.getAvatar(), "rider", token));
        }

        // ── 普通用户微信登录（默认） ──
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getOpenid, openid));
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setPhone("wx_" + openid.substring(0, 8));  // 微信用户无手机号，用占位值
            user.setNickname(nickname.isBlank() ? "微信用户" : nickname);
            user.setAvatar(avatar);
            user.setStatus(1);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(user);
        } else {
            boolean changed = false;
            if (!nickname.isBlank()) { user.setNickname(nickname); changed = true; }
            if (!avatar.isBlank())   { user.setAvatar(avatar);     changed = true; }
            if (changed) userMapper.updateById(user);
        }
        if (user.getStatus() == 0) return R.fail("账号已被禁用");
        String token = jwtUtil.generateToken(user.getId(), "user");
        return R.ok(buildTokenResponse(user.getId(), user.getNickname(), user.getAvatar(), "user", token));
    }

    /** 用户注册 */
    @PostMapping("/register")
    public R<?> register(@Valid @RequestBody RegisterDTO dto) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getPhone, dto.getPhone()));
        if (count > 0) return R.fail("该手机号已注册");
        User user = new User();
        user.setPhone(dto.getPhone());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : "用户" + dto.getPhone().substring(7));
        user.setStatus(1);
        userMapper.insert(user);
        String token = jwtUtil.generateToken(user.getId(), "user");
        return R.ok(buildTokenResponse(user.getId(), user.getNickname(), user.getAvatar(), "user", token));
    }

    /** 商户注册（注册后状态为0=待审核，需管理员审核通过才能登录） */
    @PostMapping("/merchant/register")
    public R<?> merchantRegister(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String password = body.get("password");
        String name = body.get("name");
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) return R.fail("手机号格式不正确");
        if (password == null || password.length() < 6) return R.fail("密码至少6位");
        if (name == null || name.isBlank()) return R.fail("请输入店铺名称");
        Long count = merchantMapper.selectCount(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getPhone, phone));
        if (count > 0) return R.fail("该手机号已注册");
        Merchant merchant = new Merchant();
        merchant.setPhone(phone);
        merchant.setPassword(passwordEncoder.encode(password));
        merchant.setName(name);
        merchant.setStatus(0); // 待审核
        merchant.setIsOpen(0);
        merchantMapper.insert(merchant);
        // 注册成功，不签发 token，提示等待审核
        Map<String, Object> result = new HashMap<>();
        result.put("phone", phone);
        result.put("name", name);
        result.put("message", "注册申请已提交，请等待管理员审核后再登录");
        return R.ok(result);
    }

    /** 骑手注册 */
    @PostMapping("/rider/register")
    public R<?> riderRegister(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String password = body.get("password");
        String name = body.get("name");
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) return R.fail("手机号格式不正确");
        if (password == null || password.length() < 6) return R.fail("密码至少6位");
        if (name == null || name.isBlank()) return R.fail("请输入真实姓名");
        Long count = riderMapper.selectCount(
                new LambdaQueryWrapper<Rider>().eq(Rider::getPhone, phone));
        if (count > 0) return R.fail("该手机号已注册");
        Rider rider = new Rider();
        rider.setPhone(phone);
        rider.setPassword(passwordEncoder.encode(password));
        rider.setName(name);
        rider.setStatus(1);
        rider.setIsOnline(0);
        riderMapper.insert(rider);
        String token = jwtUtil.generateToken(rider.getId(), "rider");
        return R.ok(buildTokenResponse(rider.getId(), rider.getName(), rider.getAvatar(), "rider", token));
    }

    /** 统一登录（用户/商户/骑手/管理员） */
    @PostMapping("/login")
    public R<?> login(@Valid @RequestBody LoginDTO dto) {
        String role = dto.getRole() == null ? "user" : dto.getRole();
        return switch (role) {
            case "merchant" -> merchantLogin(dto.getAccount(), dto.getPassword());
            case "rider"    -> riderLogin(dto.getAccount(), dto.getPassword());
            case "admin"    -> adminLogin(dto.getAccount(), dto.getPassword());
            default         -> userLogin(dto.getAccount(), dto.getPassword());
        };
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/info")
    public R<?> info() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userMapper.selectById(userId);
        if (user == null) return R.fail("用户不存在");
        user.setPassword(null);
        return R.ok(user);
    }

    /** 更新个人资料（昵称、头像） */
    @PutMapping("/profile")
    public R<?> updateProfile(@RequestBody Map<String, String> body) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userMapper.selectById(userId);
        if (user == null) return R.fail("用户不存在");
        if (body.containsKey("nickname") && body.get("nickname") != null) {
            user.setNickname(body.get("nickname"));
        }
        if (body.containsKey("avatar")) {
            user.setAvatar(body.get("avatar"));
        }
        userMapper.updateById(user);
        return R.ok();
    }

    /** 修改密码 */
    @PutMapping("/password")
    public R<?> changePassword(@RequestBody Map<String, String> body) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String oldPwd = body.get("oldPassword");
        String newPwd = body.get("newPassword");
        User user = userMapper.selectById(userId);
        if (!passwordEncoder.matches(oldPwd, user.getPassword())) {
            return R.fail("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPwd));
        userMapper.updateById(user);
        return R.ok();
    }

    private R<?> userLogin(String phone, String password) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return R.fail("手机号或密码错误");
        }
        if (user.getStatus() == 0) return R.fail("账号已被禁用");
        String token = jwtUtil.generateToken(user.getId(), "user");
        return R.ok(buildTokenResponse(user.getId(), user.getNickname(), user.getAvatar(), "user", token));
    }

    private R<?> merchantLogin(String phone, String password) {
        Merchant merchant = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getPhone, phone));
        if (merchant == null || !passwordEncoder.matches(password, merchant.getPassword())) {
            return R.fail("手机号或密码错误");
        }
        if (merchant.getStatus() == 0) return R.fail("账号待审核，请耐心等待管理员审核通过后再登录");
        if (merchant.getStatus() == 2) {
            String reason = merchant.getRejectReason() != null ? "，原因：" + merchant.getRejectReason() : "";
            return R.fail("注册申请已被拒绝" + reason + "，如有疑问请联系管理员");
        }
        if (merchant.getStatus() == 3) return R.fail("账号已被禁用，请联系管理员");
        String token = jwtUtil.generateToken(merchant.getId(), "merchant");
        return R.ok(buildTokenResponse(merchant.getId(), merchant.getName(), merchant.getLogo(), "merchant", token));
    }

    private R<?> riderLogin(String phone, String password) {
        Rider rider = riderMapper.selectOne(
                new LambdaQueryWrapper<Rider>().eq(Rider::getPhone, phone));
        if (rider == null || !passwordEncoder.matches(password, rider.getPassword())) {
            return R.fail("手机号或密码错误");
        }
        if (rider.getStatus() == 0) return R.fail("账号已被禁用");
        String token = jwtUtil.generateToken(rider.getId(), "rider");
        return R.ok(buildTokenResponse(rider.getId(), rider.getName(), rider.getAvatar(), "rider", token));
    }

    private R<?> adminLogin(String username, String password) {
        Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, username));
        if (admin == null || !passwordEncoder.matches(password, admin.getPassword())) {
            return R.fail("用户名或密码错误");
        }
        if (admin.getStatus() == 0) return R.fail("账号已被禁用");
        String token = jwtUtil.generateToken(admin.getId(), "super_admin");
        return R.ok(buildTokenResponse(admin.getId(), admin.getName(), null, "admin", token));
    }

    /**
     * 公共接口：根据 id 和 role 获取对方头像与名称（无需登录）
     * role: 1=用户 2=商户 3=骑手
     */
    @GetMapping("/peer-info")
    public R<?> peerInfo(@RequestParam Long id, @RequestParam int role) {
        Map<String, String> result = new HashMap<>();
        result.put("avatar", "");
        result.put("name", "");
        try {
            if (role == 2) {
                Merchant m = merchantMapper.selectById(id);
                if (m != null) {
                    result.put("avatar", m.getLogo()  != null ? m.getLogo()  : "");
                    result.put("name",   m.getName()  != null ? m.getName()  : "");
                }
            } else if (role == 3) {
                Rider r = riderMapper.selectById(id);
                if (r != null) {
                    result.put("avatar", r.getAvatar() != null ? r.getAvatar() : "");
                    result.put("name",   r.getName()   != null ? r.getName()   : "");
                }
            } else {
                User u = userMapper.selectById(id);
                if (u != null) {
                    result.put("avatar", u.getAvatar()   != null ? u.getAvatar()   : "");
                    result.put("name",   u.getNickname() != null ? u.getNickname() : "");
                }
            }
        } catch (Exception ignored) {}
        return R.ok(result);
    }

    /**
     * 开发环境专用：调试 JWT token 是否有效
     * 访问：GET /api/auth/debug-jwt（不需要登录，permitAll）
     */
    /**
     * 通过手机号重置密码（无需短信验证码，适合毕设场景）
     * POST /api/auth/reset-password
     * Body: { phone, newPassword, role }
     */
    @PostMapping("/reset-password")
    public R<?> resetPassword(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String newPassword = body.get("newPassword");
        String role = body.getOrDefault("role", "user");
        if (phone == null || phone.isBlank()) return R.fail("请输入手机号");
        if (newPassword == null || newPassword.length() < 6) return R.fail("新密码不能少于6位");
        String encoded = passwordEncoder.encode(newPassword);
        boolean found = false;
        switch (role) {
            case "merchant" -> {
                Merchant m = merchantMapper.selectOne(new LambdaQueryWrapper<Merchant>().eq(Merchant::getPhone, phone));
                if (m == null) return R.fail("该手机号未注册商户账号");
                merchantMapper.update(null, new LambdaUpdateWrapper<Merchant>().eq(Merchant::getPhone, phone).set(Merchant::getPassword, encoded));
                found = true;
            }
            case "rider" -> {
                Rider r = riderMapper.selectOne(new LambdaQueryWrapper<Rider>().eq(Rider::getPhone, phone));
                if (r == null) return R.fail("该手机号未注册骑手账号");
                riderMapper.update(null, new LambdaUpdateWrapper<Rider>().eq(Rider::getPhone, phone).set(Rider::getPassword, encoded));
                found = true;
            }
            default -> {
                User u = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
                if (u == null) return R.fail("该手机号未注册");
                userMapper.update(null, new LambdaUpdateWrapper<User>().eq(User::getPhone, phone).set(User::getPassword, encoded));
                found = true;
            }
        }
        return found ? R.ok("密码重置成功") : R.fail("重置失败");
    }

    @GetMapping("/debug-jwt")
    public R<?> debugJwt(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return R.fail("未收到 Authorization 头，收到: " + authHeader);
        }
        String token = authHeader.substring(7);
        try {
            boolean valid = jwtUtil.isTokenValid(token);
            if (!valid) {
                return R.ok(Map.of("valid", false, "message", "token 验证失败（签名错误或已过期）"));
            }
            io.jsonwebtoken.Claims claims = jwtUtil.parseToken(token);
            return R.ok(Map.of(
                "valid", true,
                "userId", claims.getSubject(),
                "role", claims.get("role", String.class),
                "issuedAt", claims.getIssuedAt().toString(),
                "expiration", claims.getExpiration().toString()
            ));
        } catch (Exception e) {
            return R.ok(Map.of("valid", false, "error", e.getClass().getSimpleName(), "message", String.valueOf(e.getMessage())));
        }
    }

    /**
     * 开发环境专用：重置所有测试账号密码为 123456
     * 访问：GET /api/auth/dev/reset-passwords
     */
    @GetMapping("/dev/reset-passwords")
    public R<?> resetTestPasswords() {
        String newPwd = passwordEncoder.encode("123456");

        // 重置测试用户
        List.of("13800000001", "13800000002").forEach(phone ->
            userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getPhone, phone)
                .set(User::getPassword, newPwd))
        );

        // 重置所有商户密码
        merchantMapper.update(null, new LambdaUpdateWrapper<Merchant>()
            .set(Merchant::getPassword, newPwd));

        // 重置所有骑手密码
        riderMapper.update(null, new LambdaUpdateWrapper<Rider>()
            .set(Rider::getPassword, newPwd));

        // 重置管理员密码
        adminMapper.update(null, new LambdaUpdateWrapper<Admin>()
            .eq(Admin::getUsername, "admin")
            .set(Admin::getPassword, newPwd));

        return R.ok("所有测试账号密码已重置为 123456");
    }

    private Map<String, Object> buildTokenResponse(Long id, String name, String avatar, String role, String token) {
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("id", id);
        map.put("name", name);
        map.put("avatar", avatar);
        map.put("role", role);
        return map;
    }
}
