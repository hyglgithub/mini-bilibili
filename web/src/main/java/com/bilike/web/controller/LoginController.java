package com.bilike.web.controller;

import com.bilike.common.utils.Result;
import com.bilike.web.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户登录、注册、登出与验证码接口控制器。
 */
@RestController
@Validated
@RequestMapping("/api/v1/auth")
@Tag(name = "用户登录")
public class LoginController {

    /**
     * 用户服务
     */
    @Autowired
    private UserService userService;

    /**
     * 账号密码登录。
     *
     * @param username 用户名
     * @param password 密码
     * @return 统一响应结果
     */
    @PostMapping("/login")
    @Operation(summary = "账号密码登录")
    public Result nameLogin(@RequestParam @NotBlank String username, @RequestParam @NotBlank String password){
        return userService.nameLogin(username, password);
    }


    /**
     * 邮箱登录及注册。
     *
     * @param email 邮箱地址
     * @param code 验证码
     * @return 统一响应结果
     */
    @PostMapping("/login/email")
    @Operation(summary = "邮箱登录及注册")
    public Result emailLogin(@RequestParam @NotBlank String email, @RequestParam @NotBlank String code){
        return userService.emailLogin(email,code);
    }


    /**
     * 用户登出。
     *
     * @return 统一响应结果
     */
    @DeleteMapping("/logout")
    @Operation(summary = "用户登出")
    public Result logout(){
        return userService.logout();
    }


    /**
     * 获取手机验证码。
     *
     * @param phoneNumber 手机
     * @return 统一响应结果
     */
    @GetMapping("/phone-code")
    @Operation(summary = "获取手机验证码")
    public Result sendPhoneCode(@RequestParam @NotBlank String phoneNumber){
        return userService.sendPhoneCode(phoneNumber);
    }

    /**
     * 获取邮箱验证码。
     *
     * @param email 邮箱地址
     * @return 统一响应结果
     */
    @GetMapping("/email-code")
    @Operation(summary = "获取邮箱验证码")
    public Result sendEmailCode(@RequestParam @NotBlank String email){
        return userService.sendEmailCode(email);
    }

    /**
     * 验证邮箱验证码。
     *
     * @param email 邮箱地址
     * @param code 验证码
     * @return 统一响应结果
     */
    @PostMapping("/verify-email-code")
    @Operation(summary = "验证邮箱验证码")
    public Result verifyEmailCode(@RequestParam @NotBlank String email, @RequestParam @NotBlank String code){
        return userService.verifyEmailCode(email,code);
    }

    /**
     * 验证手机验证码。
     *
     * @param phone 手机号
     * @param code 验证码
     * @return 统一响应结果
     */
    @PostMapping("/verify-phone-code")
    @Operation(summary = "验证手机验证码")
    public Result verifyPhoneCode(@RequestParam @NotBlank String phone, @RequestParam @NotBlank String code){
        return userService.verifyPhoneCode(phone,code);
    }


    /**
     * 重置密码。
     *
     * @param newPwd newPwd 参数
     * @param confirmPwd confirmPwd 参数
     * @return 统一响应结果
     */
    @Operation(summary = "重置密码")
    @PostMapping("/reset-password")
    public Result resetPwdByEmail(@RequestParam @NotBlank String newPwd, @RequestParam @NotBlank String confirmPwd){
        return userService.resetPwdByEmail(newPwd, confirmPwd);
    }

    /**
     * 签到。
     *
     * @return 令牌字符串
     */
    @Operation(summary = "签到")
    @PostMapping("/sign")
    public Result sign(){
        return userService.sign();
    }
}
