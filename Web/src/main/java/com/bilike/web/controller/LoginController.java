package com.bilike.web.controller;

import com.bilike.common.utils.Result;
import com.bilike.web.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "用户登录")
public class LoginController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    @Operation(summary = "账号密码登录")
    public Result nameLogin(@RequestParam String username, @RequestParam String password){
        return userService.nameLogin(username, password);
    }


    @PostMapping("/login/email")
    @Operation(summary = "邮箱登录及注册")
    public Result emailLogin(@RequestParam String email, @RequestParam String code){
        return userService.emailLogin(email,code);
    }


    @DeleteMapping("/logout")
    @Operation(summary = "用户登出")
    public Result logout(){
        return userService.logout();
    }


    @GetMapping("/phone-code")
    @Operation(summary = "获取手机验证码")
    public Result sendPhoneCode(@RequestParam String phoneNumber){
        return userService.sendPhoneCode(phoneNumber);
    }

    @GetMapping("/email-code")
    @Operation(summary = "获取邮箱验证码")
    public Result sendEmailCode(@RequestParam String email){
        return userService.sendEmailCode(email);
    }

    @PostMapping("/verify-email-code")
    @Operation(summary = "验证邮箱验证码")
    public Result verifyEmailCode(@RequestParam String email, @RequestParam String code){
        return userService.verifyEmailCode(email,code);
    }

    @PostMapping("/verify-phone-code")
    @Operation(summary = "验证手机验证码")
    public Result verifyPhoneCode(@RequestParam String phone, @RequestParam String code){
        return userService.verifyPhoneCode(phone,code);
    }


    @Operation(summary = "重置密码")
    @PostMapping("/reset-password")
    public Result resetPwdByEmail(@RequestParam String newPwd, @RequestParam String confirmPwd){
        return userService.resetPwdByEmail(newPwd, confirmPwd);
    }

    @Operation(summary = "签到")
    @PostMapping("/sign")
    public Result sign(){
        return userService.sign();
    }
}
