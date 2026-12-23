package com.bilike.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 用户与角色关联实体，对应 user_role 表。
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("auth_user_role")
@Schema(name = "UserRole", description = "")
public class UserRole {

    /**
     * 用户 ID
     */
    @Schema(description = "用户id")
      @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;

    @Schema(description = "角色id")
      private Long roleId;
}
