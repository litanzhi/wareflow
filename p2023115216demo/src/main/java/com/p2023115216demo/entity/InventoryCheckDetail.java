package com.p2023115216demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 盘点明细实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("inventory_check_detail")
@Schema(description = "盘点明细实体")
public class InventoryCheckDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "盘点单ID")
    private Integer checkId;

    @Schema(description = "商品ID")
    private Integer productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "系统库存数量")
    private Integer systemQuantity;

    @Schema(description = "实际盘点数量")
    private Integer actualQuantity;

    @Schema(description = "差异数量（实际-系统）")
    private Integer difference;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态：1-待盘点，2-已盘点")
    private Integer status;
}