package com.p2023115216demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 出库单明细实体类
 */
@Data
@TableName("outbound_order_detail")
public class OutboundOrderDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("order_id")
    private Integer orderId;

    @TableField("product_id")
    private Integer productId;

    @TableField("product_code")
    private String productCode;

    @TableField("product_name")
    private String productName;

    @TableField("quantity")
    private Integer quantity = 0;

    @TableField("price")
    private BigDecimal price = BigDecimal.ZERO;

    @TableField("amount")
    private BigDecimal amount = BigDecimal.ZERO;

    @TableField("location_id")
    private Integer locationId;

    @TableField("location_code")
    private String locationCode;

    @TableField("batch_no")
    private String batchNo;

    @TableField("remark")
    private String remark;
}