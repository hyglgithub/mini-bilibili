package com.bilike.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 角色实体，对应 role 表。
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("auth_role")
@Schema(name = "Role", description = "角色表")
public class Role {

      /**
       * 主键 ID
       */
      @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 名称
     */
    private String name;

    /**
     * 角色键
     */
    @Schema(description = "角色权限字符串")
    private String roleKey;

    /**
     * 状态值
     */
    @Schema(description = "角色状态（0正常 1停用）")
    private String status;

    /**
     * 删除标记
     */
    @Schema(description = "del_flag")
    private Integer delFlag;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 时间
     */
    private LocalDateTime createTime;

    /**
     * 更新人
     */
    private Long updateBy;

    /**
     * 时间
     */
    private LocalDateTime updateTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
}
