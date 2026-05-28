package com.p2023115216demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 入库单实体类（简化版）
 */
@Data
@TableName("inbound_order")
public class InboundOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("order_code")
    private String orderCode;

    @TableField("warehouse_id")
    private Integer warehouseId;

    @TableField("warehouse_name")
    private String warehouseName;

    @TableField("shipper_id")
    private Integer shipperId;

    @TableField("shipper_name")
    private String shipperName;

    @TableField("order_type")
    private Integer orderType = 1; // 1:采购入库 2:退货入库 3:调拨入库

    @TableField("total_quantity")
    private Integer totalQuantity = 0;

    @TableField("total_amount")
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @TableField("status")
    private Integer status = 1; // 1:待入库 2:入库中 3:已完成 4:已取消

    @TableField("remark")
    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @TableField("create_user")
    private String createUser;

    // 明细列表（非数据库字段）
    @TableField(exist = false)
    private List<InboundOrderDetail> details;
}