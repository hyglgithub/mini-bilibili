package com.bilike.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 角色与菜单关联实体，对应 role_menu 表。
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("auth_role_menu")
@Schema(name = "RoleMenu", description = "")
public class RoleMenu {

    /**
     * 角色ID
     */
    @Schema(description = "角色ID")
      @TableId(value = "role_id", type = IdType.AUTO)
    private Long roleId;

    @Schema(description = "菜单id")
      private Long menuId;
}
