package com.p2023115216demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("product")
@Schema(description = "商品实体")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Integer id;

    @Schema(description = "商品编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String productCode;

    @Schema(description = "商品名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String productName;

    @Schema(description = "分类ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer categoryId;

    @Schema(description = "货主ID")
    private Integer shipperId;

    @TableField("warehouse_id")
    @Schema(description = "默认仓库ID")
    private Integer warehouseId;

    @Schema(description = "条形码")
    private String barcode;

    @Schema(description = "品牌")
    private String brand;

    @Schema(description = "规格型号")
    private String specModel;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "重量(kg)")
    private BigDecimal weight;

    @Schema(description = "安全库存")
    private Integer safetyStock;

    @Schema(description = "最大库存")
    private Integer maxStock;

    @Schema(description = "最小库存")
    private Integer minStock;

    @Schema(description = "单价")
    private BigDecimal price;

    @Schema(description = "状态: 0-停用, 1-启用")
    private Integer status;

    @TableField("current_stock")
    @Schema(description = "当前库存")
    private Integer currentStock = 0;

    @TableField("image_url")
    @Schema(description = "商品图片访问路径")
    private String imageUrl;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @TableField(exist = false)
    @Schema(description = "分类名称")
    private String categoryName;

    @TableField(exist = false)
    @Schema(description = "货主名称")
    private String shipperName;
}
