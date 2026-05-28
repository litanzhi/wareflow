package com.p2023115216demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 库位实体类（简化版）
 */
@Data
@TableName("storage_location")
public class StorageLocation implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("warehouse_id")
    private Integer warehouseId;

    @TableField("warehouse_code")
    private String warehouseCode; // 冗余字段，方便查询

    @TableField("warehouse_name")
    private String warehouseName; // 冗余字段，方便查询

    @TableField("location_code")
    private String locationCode;

    @TableField("location_name")
    private String locationName;

    @TableField("location_type")
    private Integer locationType = 1; // 1：存储位，2：拣货位，3：其他

    @TableField("max_capacity")
    private Integer maxCapacity = 100; // 默认最大容量100

    @TableField("current_capacity")
    private Integer currentCapacity = 0; // 当前容量默认0

    @TableField("status")
    private Integer status = 1; // 1：空闲，2：占用

    @TableField("remark")
    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}