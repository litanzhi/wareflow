package com.p2023115216demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 盘点单实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("inventory_check")
@Schema(description = "盘点单实体")
public class InventoryCheck implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "盘点单号")
    private String checkCode;

    @Schema(description = "仓库ID")
    private Integer warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "盘点类型：1-全盘，2-循环盘点")
    private Integer checkType;

    @Schema(description = "盘点日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkDate;

    @Schema(description = "状态：1-待盘点，2-盘点中，3-已完成")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "总商品数")
    private Integer totalItems;

    @Schema(description = "已盘点商品数")
    private Integer checkedItems;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private String createUser;

    // 修改一：添加关联明细列表
    @TableField(exist = false)
    @Schema(description = "盘点明细列表")
    private List<InventoryCheckDetail> detailList;

    // 修改二：添加统计信息
    @TableField(exist = false)
    @Schema(description = "差异总数")
    private Integer totalDifference;

    @TableField(exist = false)
    @Schema(description = "盘盈数量（差异>0）")
    private Integer profitItems;

    @TableField(exist = false)
    @Schema(description = "盘亏数量（差异<0）")
    private Integer lossItems;
}