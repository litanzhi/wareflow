package com.p2023115216demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户-仓库关联实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("user_warehouse")
public class UserWarehouse implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("user_id")
    private Integer userId;

    @TableField("warehouse_id")
    private Integer warehouseId;

    @TableField("access_level")
    private String accessLevel;  // read, write, admin

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    // 关联查询的字段
    @TableField(exist = false)
    private String warehouseName;

    @TableField(exist = false)
    private String warehouseCode;

    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String realName;
}