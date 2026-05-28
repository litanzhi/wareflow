package com.p2023115216demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 库存记录实体类
 */
@Data
@TableName("inventory_record")
public class InventoryRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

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

    @TableField("current_stock")
    private Integer currentStock = 0;

    @TableField("inbound_quantity")
    private Integer inboundQuantity = 0;  // 统计用

    @TableField("outbound_quantity")
    private Integer outboundQuantity = 0;  // 统计用

    @TableField("adjust_quantity")
    private Integer adjustQuantity = 0;  // 盘点调整用

    @TableField("min_stock")
    private Integer minStock = 0;

    @TableField("max_stock")
    private Integer maxStock = 99999;

    @TableField("safety_stock")
    private Integer safetyStock = 0;

    @TableField("stock_status")
    private Integer stockStatus = 1;  // 1-正常，2-库存不足，3-库存超量

    @TableField("last_inbound_time")
    private Date lastInboundTime;

    @TableField("last_outbound_time")
    private Date lastOutboundTime;

    @TableField("update_time")
    private Date updateTime;

    @TableField("remark")
    private String remark;

    // 非数据库字段：分类信息（用于前端显示）
    @TableField(exist = false)
    private Integer categoryId;

    @TableField(exist = false)
    private String categoryName;
}