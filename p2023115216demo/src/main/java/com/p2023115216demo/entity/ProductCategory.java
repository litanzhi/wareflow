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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品分类实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("product_category")
@Schema(description = "商品分类实体")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "父级ID，0表示顶级分类")
    private Integer parentId;

    @Schema(description = "分类编码", required = true)
    private String categoryCode;

    @Schema(description = "分类名称", required = true)
    private String categoryName;

    @Schema(description = "分类级别(1-一级,2-二级,3-三级...)")
    private Integer level;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "状态(0-停用,1-启用)")
    private Integer status;

    @Schema(description = "分类图标")
    private String icon;

    @Schema(description = "分类描述")
    private String description;

    @Schema(description = "属性模板(JSON格式)")
    private String attributeTemplate;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    // 非数据库字段：子分类列表
    @TableField(exist = false)
    @Schema(description = "子分类列表")
    private List<ProductCategory> children = new ArrayList<>();

    // 非数据库字段：父级分类名称
    @TableField(exist = false)
    @Schema(description = "父级分类名称")
    private String parentName;

    // 非数据库字段：商品数量统计
    @TableField(exist = false)
    @Schema(description = "商品数量")
    private Integer productCount;
}