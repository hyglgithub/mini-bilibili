package com.bilike.web.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilike.model.constant.RedisConstants;
import com.bilike.model.constant.SystemConstants;
import com.bilike.common.utils.*;
import com.bilike.model.dto.EditUserInfoDTO;
import com.bilike.model.dto.PhoneLoginDTO;
import com.bilike.model.dto.ResetPwdByPhoneDTO;
import com.bilike.model.security.LoginUser;
import com.bilike.model.entity.User;
import com.bilike.web.mapper.MenuMapper;
import com.bilike.web.mapper.UserMapper;
import com.bilike.web.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 用户账户与资料服务实现。
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    /**
     * 认证
     */
    @Autowired
    private AuthenticationManager authenticationManager;

    /**
     * 注入的 Redis 缓存工具
     */
    @Autowired
    private RedisCache redisCache;

    /**
     * 注入的密码Encoder
     */
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 注入的菜单数据访问
     */
    @Autowired
    private MenuMapper menuMapper;

    /**
     * 注入的邮件验证码工具
     */
    @Autowired
    private MailCodeUtil mailCodeUtil;

    /**
     * 注入的stringRedis模板
     */
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    /**
     * 注入的 JWT 工具类
     */
    @Resource
    JwtUtil jwtUtil;

    /**
     * 处理用户名与密码登录。
     *
     * @param username 用户名
     * @param password 密码
     * @return 统一响应结果
     */
    @Override
    public Result nameLogin(String username, String password) {

        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username,password);
        Authentication authenticate = authenticationManager.authenticate(authenticationToken);
        if(Objects.isNull(authenticate)){
            throw new RuntimeException("用户名或密码错误");
        }
        // 使用userid生成token
        LoginUser loginUser = (LoginUser) authenticate.getPrincipal();
        String userId = loginUser.getUser().getId().toString();
        String jwt = jwtUtil.createJWT(userId);
        // authenticate存入redis
        redisCache.setCacheObject("login:" + userId, loginUser, RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES );
        // 把token响应给前端
        HashMap<String, String> map = new HashMap<>();
        map.put("token",jwt);
        return Result.ok(map, "登录成功");
    }

    /**
     * 退出登录并清理会话缓存。
     *
     * @return 统一响应结果
     */
    @Override
    public Result logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        Long userId = loginUser.getUser().getId();
        redisCache.deleteObject("login:"+ userId);
        return Result.ok(null, "退出成功");
    }

    /**
     * 手机登录。
     *
     * @param loginDTO 登录
     * @return 统一响应结果
     */
    @Override
    public Result phoneLogin(PhoneLoginDTO loginDTO) {
        // 1.校验手机号
        String phoneNumber = loginDTO.getPhoneNumber();
        if (RegexUtils.isPhoneInvalid(phoneNumber)) {
            // 2.如果不符合，返回错误信息
            return Result.failed("手机号格式错误！");
        }
        // 3.从redis获取验证码并校验
        String cacheCode = redisCache.getCacheObject(RedisConstants.LOGIN_CODE_KEY + phoneNumber);
        String code = loginDTO.getCode();
        if (cacheCode == null || !cacheCode.equals(code)) {
            // 不一致，报错
            return Result.failed("验证码错误");
        }

        // 4.一致，根据手机号查询用户 select * from tb_user where phone = ?
        User user = query().eq("phone_number", phoneNumber).one();

        // 5.判断用户是否存在
        if (user == null) {
            // 6.不存在，创建新用户并保存
            user = createUserWithPhone(phoneNumber);

        }

        // 根据用户查询权限信息，添加到LoginUser中
        List<String> list = menuMapper.selectPermsByUserId(user.getId());

        // 根据用户查询权限信息，添加到LoginUser中
        LoginUser loginUser = new LoginUser(user, list);
        // 生成jwt令牌
        String jwt = jwtUtil.createJWT(user.getId().toString());
        // authenticate存入redis
        redisCache.setCacheObject("login:" + user.getId(), loginUser, RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES );
        // 把token响应给前端
        HashMap<String, String> map = new HashMap<>();
        map.put("token",jwt);
        return Result.ok(map,"登录成功");
    }

    /**
     * 处理邮箱验证码登录。
     *
     * @param email 邮箱地址
     * @param code 验证码
     * @return 统一响应结果
     */
    @Override
    public Result emailLogin(String email, String code) {
        // 1.校验邮箱
        if (RegexUtils.isEmailInvalid(email)) {
            // 2.如果不符合，返回错误信息
            return Result.failed("邮箱格式错误！");
        }
        // 3.从redis获取验证码并校验
        String cacheCode = redisCache.getCacheObject(RedisConstants.LOGIN_CODE_KEY + email);
        if (cacheCode == null || !cacheCode.equals(code)) {
            // 不一致，报错
            return Result.failed("验证码错误");
        }

        // 4.一致，根据手机号查询用户 select * from tb_user where phone = ?
        User user = query().eq("email", email).one();

        // 5.判断用户是否存在
        if (user == null) {
            // 6.不存在，创建新用户并保存
            user = createUserWithEmail(email);

        }

        // 根据用户查询权限信息，添加到LoginUser中
        List<String> list = menuMapper.selectPermsByUserId(user.getId());

        // 根据用户查询权限信息，添加到LoginUser中
        LoginUser loginUser = new LoginUser(user, list);
        // 生成jwt令牌
        String jwt = jwtUtil.createJWT(user.getId().toString());
        // authenticate存入redis
        redisCache.setCacheObject("login:" + user.getId(), loginUser, RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES );
        // 把token响应给前端
        HashMap<String, String> map = new HashMap<>();
        map.put("token",jwt);
        return Result.ok(map,"登录成功");
    }



    /**
     * 密码手机。
     *
     * @param resetPwdDTO 请求参数
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result resetPwdByPhone(ResetPwdByPhoneDTO resetPwdDTO) {
        // 1.校验手机号
        String phone = resetPwdDTO.getPhone();
        if (RegexUtils.isPhoneInvalid(phone)) {
            // 2.如果不符合，返回错误信息
            return Result.failed("手机号格式错误！");
        }
        // 3.从redis获取验证码并校验
        String cacheCode = redisCache.getCacheObject(RedisConstants.LOGIN_CODE_KEY + phone);
        String code = resetPwdDTO.getCode();
        if (cacheCode == null || !cacheCode.equals(code)) {
            // 不一致，报错
            return Result.failed("验证码错误");
        }

        // 4.一致，根据手机号查询用户 select * from tb_user where phone = ?
        User user = query().eq("phone_number", phone).one();

        // 5.判断用户是否存在
        if (user == null) {
            // 6.不存在，返回用户不存在
            return Result.failed("用户不存在");
        }

        // 验证两次密码是否一致
        if(!resetPwdDTO.getNewPwd().equals(resetPwdDTO.getConfirmPwd())){
            // 不一致，返回错误
            return Result.failed("两次密码不一致，请修改");
        }
        // 密码加密储存
        String resetPwd = passwordEncoder.encode(resetPwdDTO.getNewPwd());
        // 开始修改密码
        update().set("password", resetPwd).eq("id", user.getId()).update();
        return Result.ok(null, "修改密码成功");
    }

    /**
     * 发送邮箱验证码。
     *
     * @param email 邮箱地址
     * @return 统一响应结果
     */
    @Override
    public Result sendEmailCode(String email) {
        // 1.校验邮箱
        if (RegexUtils.isEmailInvalid(email)) {
            // 2.如果不符合，返回错误信息
            return Result.failed("邮箱格式错误！");
        }
        // 3.符合，生成验证码并发送（MailCodeUtil 内部统一存 Redis，避免双码覆盖）
        Result result;
        try {
            result = mailCodeUtil.sendCode(email);
        } catch (Exception e) {
            log.error("验证码发送错误", e);
            return Result.failed("验证码发送错误！");
        }
        // 返回结果
        return result;
    }


    /**
     * 通过邮箱验证码重置密码。
     *
     * @param newPwd newPwd 参数
     * @param confirmPwd confirmPwd 参数
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result resetPwdByEmail(String newPwd, String confirmPwd) {
        // 1.获取当前用户
        Long userId = UserDTOHolder.getUserDTO().getId();
        User user = query().eq("id", userId).one();
        // 2. 检查Redis中是否有已验证的标志
        String verifiedStatus = redisCache.getCacheObject(RedisConstants.VERIFIED_CODE_KEY + user.getEmail());
        if (!"verified".equals(verifiedStatus)) {
            return Result.failed("请先验证验证码");
        }

        // 3. 验证两次密码是否一致
        if(!newPwd.equals(confirmPwd)){
            // 不一致，返回错误
            return Result.failed("两次密码不一致，请修改");
        }
        // 4. 密码加密储存
        String resetPwd = passwordEncoder.encode(newPwd);
        // 5. 开始修改密码
        update().set("password", resetPwd).eq("id", user.getId()).update();
        // 6.移除redis中的验证标志
        redisCache.deleteObject(RedisConstants.VERIFIED_CODE_KEY + user.getEmail());
        return Result.ok(null, "修改密码成功");
    }


    /**
     * 发送短信验证码。
     *
     * @param phoneNumber 手机
     * @return 统一响应结果
     */
    @Override
    public Result sendPhoneCode(String phoneNumber) {
        // 1.校验手机号
        if (RegexUtils.isPhoneInvalid(phoneNumber)) {
            // 2.如果不符合，返回错误信息
            return Result.failed("手机号格式错误！");
        }
        // 3.符合，生成验证码
        String code = RandomUtil.randomNumbers(6);

        // 4.保存验证码到redis  set key value ex 120
        redisCache.setCacheObject(RedisConstants.LOGIN_CODE_KEY + phoneNumber, code, RedisConstants.LOGIN_CODE_TTL, TimeUnit.MINUTES);
        // 5.TODO 发送验证码
        log.debug("发送短信验证码成功，验证码：{}", code);
        // 返回ok
        return Result.ok(null, "发送短信验证码成功");
    }


    /**
     * 使用手机号注册用户。
     *
     * @param phoneNumber 手机
     * @return 用户对象
     */
    private User createUserWithPhone(String phoneNumber) {
        // 加密密码
        String BCryptPassword = passwordEncoder.encode(RandomUtil.randomString(4));
        // 生成账号
        String name = SystemConstants.USER_NICK_NAME_PREFIX + RandomUtil.randomString(6);
        // 1.创建用户
        User user = User.builder()
                .userName(name)
                .nickName(name)
                .password(BCryptPassword)
                .phoneNumber(phoneNumber)
                .status("0") // 状态正常
                .userType("1") // 普通用户
                .build();
        // 2.保存用户到数据库
        save(user);
        return getById(user.getId());
    }

    /**
     * 使用邮箱注册用户。
     *
     * @param email 邮箱地址
     * @return 用户对象
     */
    private User createUserWithEmail(String email) {
        // 加密密码
        String BCryptPassword = passwordEncoder.encode(RandomUtil.randomString(4));
        // 生成账号
        String name = SystemConstants.USER_NICK_NAME_PREFIX + RandomUtil.randomString(6);
        // 1.创建用户
        User user = User.builder()
                .userName(name)
                .nickName(name)
                .password(BCryptPassword)
                .email(email)
                .status("0") // 状态正常
                .userType("1") // 普通用户
                .build();
        // 2.保存用户到数据库
        save(user);
        return getById(user.getId());
    }

    /**
     * 生成 JWT 签名令牌。
     *
     * @return 令牌字符串
     */
    @Override
    public Result sign() {
        // 1.获取当前登录用户
        Long userId = UserDTOHolder.getUserDTO().getId();
        // 2.获取日期
        LocalDateTime now = LocalDateTime.now();
        // 3.拼接key
        String keySuffix = now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        String key = RedisConstants.USER_SIGN_KEY + userId + keySuffix;
        // 4.获取今天是本月的第几天
        int dayOfMonth = now.getDayOfMonth();
        // 新增检查是否已经签到
        boolean isSigned = stringRedisTemplate.opsForValue().getBit(key, dayOfMonth - 1);
        if (isSigned) {
            return Result.failed("您今天已经签到过了！");
        }
        // 5.写入Redis SETBIT key offset 1
        stringRedisTemplate.opsForValue().setBit(key, dayOfMonth - 1, true);
        return Result.ok();
    }

    /**
     * 用户信息。
     *
     * @param dto 请求参数
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result updateUserInfo(EditUserInfoDTO dto) {
        // 1.获取当前登录用户
        Long userId = UserDTOHolder.getUserDTO().getId();
        // 2. 更新User表
        User user = new User();
        user.setId(userId);
        user.setUpdateTime(LocalDateTime.now());
        if (dto.getNickName() != null && dto.getNickName() != "") {
            // 修改昵称消耗6个硬币，并且不能重复
            long count = count(new QueryWrapper<User>().eq("nick_name", dto.getNickName()));
            if(count > 0){
                return Result.failed("昵称已存在");
            }
            user.setNickName(dto.getNickName());
        }
        if (dto.getAvatar() != null && dto.getAvatar() != "") {
            user.setAvatar(dto.getAvatar());
        }
        updateById(user);
        return Result.ok();
    }

    /**
     * 用户邮箱。
     *
     * @param newEmail 邮箱
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result updateUserEmail(String newEmail) {
        // 1.检查该邮箱是否被占用
        long count = count(new QueryWrapper<User>().eq("email", newEmail));
        if(count > 0){
            return Result.failed("该邮箱已经被占用");
        }
        // 2.获取当前用户
        Long userId = UserDTOHolder.getUserDTO().getId();
        User user = query().eq("id", userId).one();
        // 3.检查Redis中是否有已验证的标志
        String verifiedOne = redisCache.getCacheObject(RedisConstants.VERIFIED_CODE_KEY + user.getEmail());
        String verifiedTwo = redisCache.getCacheObject(RedisConstants.VERIFIED_CODE_KEY + newEmail);
        if (!"verified".equals(verifiedOne) || !"verified".equals(verifiedTwo)) {
            return Result.failed("请先验证验证码");
        }
        // 3. 更新用户邮箱
        update().eq("id", userId).set("email", newEmail).update();
        // 4. 移除redis中的验证标志
        redisCache.deleteObject(RedisConstants.VERIFIED_CODE_KEY + user.getEmail());
        return Result.ok();
    }

    /**
     * 用户手机。
     *
     * @param newPhone 手机
     * @return 统一响应结果
     */
    @Override
    @Transactional
    public Result updateUserPhone(String newPhone) {
        // 1.检查该手机号是否被占用
        long count = count(new QueryWrapper<User>().eq("phone_number", newPhone));
        if(count > 0){
            return Result.failed("该手机号已经被占用");
        }
        // 2.获取当前用户
        Long userId = UserDTOHolder.getUserDTO().getId();
        User user = query().eq("id", userId).one();
        // 3.检查Redis中是否有已验证的标志
        String verifiedOne = redisCache.getCacheObject(RedisConstants.VERIFIED_CODE_KEY + user.getPhoneNumber());
        String verifiedTwo = redisCache.getCacheObject(RedisConstants.VERIFIED_CODE_KEY + newPhone);
        if (!"verified".equals(verifiedOne) || !"verified".equals(verifiedTwo)) {
            return Result.failed("请先验证验证码");
        }
        // 3. 更新用户手机号
        update().eq("id", userId).set("phone_number", newPhone).update();
        // 4. 移除redis中的验证标志
        redisCache.deleteObject(RedisConstants.VERIFIED_CODE_KEY + newPhone);
        return Result.ok();
    }

    /**
     * 校验邮箱验证码。
     *
     * @param email 邮箱地址
     * @param code 验证码
     * @return 统一响应结果
     */
    @Override
    public Result verifyEmailCode(String email, String code) {
        // 1. 校验邮箱格式
        if (RegexUtils.isEmailInvalid(email)) {
            return Result.failed("邮箱格式错误！");
        }

        // 2. 从Redis获取验证码并校验
        String cacheCode = redisCache.getCacheObject(RedisConstants.LOGIN_CODE_KEY + email);
        if (cacheCode == null || !cacheCode.equals(code)) {
            // 验证码不一致，报错
            return Result.failed("验证码错误");
        }

        // 3. 设置一个标志，表明该用户的验证码已被验证
        redisCache.setCacheObject(RedisConstants.VERIFIED_CODE_KEY + email, "verified", RedisConstants.VERIFIED_CODE_TTL, TimeUnit.MINUTES);
        // 4. 移除验证码
        redisCache.deleteObject(RedisConstants.LOGIN_CODE_KEY + email);

        return Result.ok(null, "验证码验证成功");
    }


    /**
     * 校验短信验证码。
     *
     * @param phone 手机号
     * @param code 验证码
     * @return 统一响应结果
     */
    @Override
    public Result verifyPhoneCode(String phone, String code) {
        // 1. 校验手机号格式
        if (RegexUtils.isPhoneInvalid(phone)) {
            return Result.failed("手机号格式错误！");
        }

        // 2. 从Redis获取验证码并校验
        String cacheCode = redisCache.getCacheObject(RedisConstants.LOGIN_CODE_KEY + phone);
        if (cacheCode == null || !cacheCode.equals(code)) {
            // 验证码不一致，报错
            return Result.failed("验证码错误");
        }

        // 3. 设置一个标志，表明该用户的验证码已被验证
        redisCache.setCacheObject(RedisConstants.VERIFIED_CODE_KEY + phone, "verified", RedisConstants.VERIFIED_CODE_TTL, TimeUnit.MINUTES);
        // 4. 移除验证码
        redisCache.deleteObject(RedisConstants.LOGIN_CODE_KEY + phone);

        return Result.ok(null, "验证码验证成功");
    }
}
