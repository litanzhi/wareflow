package com.p2023115216demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 库存流水实体类
 */
@Data
@TableName("inventory_transaction")
public class InventoryTransaction implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("transaction_code")
    private String transactionCode;

    @TableField("transaction_type")
    private Integer transactionType;  // 1-入库，2-出库，3-盘点调整，4-移库，5-报损

    @TableField("product_id")
    private Integer productId;

    @TableField("product_code")
    private String productCode;

    @TableField("product_name")
    private String productName;

    @TableField("warehouse_id")
    private Integer warehouseId;

    @TableField("warehouse_name")
    private String warehouseName;

    @TableField("shipper_id")
    private Integer shipperId;

    @TableField("shipper_name")
    private String shipperName;

    @TableField("before_quantity")
    private Integer beforeQuantity = 0;

    @TableField("change_quantity")
    private Integer changeQuantity = 0;

    @TableField("after_quantity")
    private Integer afterQuantity = 0;

    @TableField("order_type")
    private Integer orderType;  // 1-入库单，2-出库单，3-盘点单

    @TableField("order_id")
    private Integer orderId;

    @TableField("order_code")
    private String orderCode;

    @TableField("remark")
    private String remark;

    @TableField("create_time")
    private Date createTime;

    @TableField("create_user")
    private String createUser;

    // 非数据库字段：用于前端显示
    @TableField(exist = false)
    private String transactionTypeName;

    @TableField(exist = false)
    private String orderTypeName;

    @TableField(exist = false)
    private Date startDate;  // 查询用

    @TableField(exist = false)
    private Date endDate;    // 查询用
}