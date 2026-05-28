package com.p2023115216demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户实体类
 * 对应数据库的user表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "用户实体")  // 修改：SpringDoc的注解
@TableName("user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")  // 修改：SpringDoc的注解
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "用户名")  // 修改：SpringDoc的注解
    @TableField("username")
    private String username;

    @Schema(description = "密码")  // 修改：SpringDoc的注解
    @TableField("password")
    private String password;

    @Schema(description = "真实姓名")  // 修改：SpringDoc的注解
    @TableField("real_name")
    private String realName;

    @Schema(description = "手机号")  // 修改：SpringDoc的注解
    @TableField("phone")
    private String phone;

    @Schema(description = "邮箱")  // 修改：SpringDoc的注解
    @TableField("email")
    private String email;

    @Schema(description = "状态：0-禁用，1-启用")  // 修改：SpringDoc的注解
    @TableField("status")
    private Integer status = 1;

    @Schema(description = "角色：admin-管理员，manager-经理，user-普通用户")  // 修改：SpringDoc的注解
    @TableField("role")
    private String role;

    @Schema(description = "创建时间")  // 修改：SpringDoc的注解
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Schema(description = "更新时间")  // 修改：SpringDoc的注解
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @Schema(description = "最后登录时间")  // 修改：SpringDoc的注解
    @TableField("last_login_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lastLoginTime;

    @Schema(description = "备注")  // 修改：SpringDoc的注解
    @TableField("remark")
    private String remark;
}