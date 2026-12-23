package com.bilike.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilike.common.utils.Result;
import com.bilike.model.dto.EditUserInfoDTO;
import com.bilike.model.dto.PhoneLoginDTO;
import com.bilike.model.dto.ResetPwdByPhoneDTO;
import com.bilike.model.entity.User;

/**
 * 用户账户与资料服务接口。
 */
public interface UserService extends IService<User> {

    /**
     * 校验邮箱验证码。
     *
     * @param email 邮箱地址
     * @param code 验证码
     * @return 统一响应结果
     */
    Result verifyEmailCode(String email, String code);

    /**
     * 处理用户名与密码登录。
     *
     * @param username 用户名
     * @param password 密码
     * @return 统一响应结果
     */
    Result nameLogin(String username, String password);

    /**
     * 手机登录。
     *
     * @param loginDTO 登录
     * @return 统一响应结果
     */
    Result phoneLogin(PhoneLoginDTO loginDTO);

    /**
     * 处理邮箱验证码登录。
     *
     * @param email 邮箱地址
     * @param code 验证码
     * @return 统一响应结果
     */
    Result emailLogin(String email, String code);

    /**
     * 退出登录并清理会话缓存。
     *
     * @return 统一响应结果
     */
    Result logout();

    /**
     * 发送短信验证码。
     *
     * @param phone 手机号
     * @return 统一响应结果
     */
    Result sendPhoneCode(String phone);


    /**
     * 密码手机。
     *
     * @param resetPwdDTO 请求参数
     * @return 统一响应结果
     */
    Result resetPwdByPhone(ResetPwdByPhoneDTO resetPwdDTO);


    /**
     * 发送邮箱验证码。
     *
     * @param email 邮箱地址
     * @return 统一响应结果
     */
    Result sendEmailCode(String email);


    /**
     * 通过邮箱验证码重置密码。
     *
     * @param newPwd newPwd 参数
     * @param confirmPwd confirmPwd 参数
     * @return 统一响应结果
     */
    Result resetPwdByEmail(String newPwd, String confirmPwd);

    /**
     * 生成 JWT 签名令牌。
     *
     * @return JWT 令牌字符串
     */
    Result sign();

    /**
     * 用户信息。
     *
     * @param userInfoDTO 用户
     * @return 统一响应结果
     */
    Result updateUserInfo(EditUserInfoDTO userInfoDTO);

    /**
     * 用户邮箱。
     *
     * @param newEmail 邮箱
     * @return 统一响应结果
     */
    Result updateUserEmail(String newEmail);

    /**
     * 用户手机。
     *
     * @param newPhone 手机
     * @return 统一响应结果
     */
    Result updateUserPhone(String newPhone);

    /**
     * 校验短信验证码。
     *
     * @param phone 手机号
     * @param code 验证码
     * @return 统一响应结果
     */
    Result verifyPhoneCode(String phone, String code);
}
