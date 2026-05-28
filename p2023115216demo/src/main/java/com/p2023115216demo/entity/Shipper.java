package com.p2023115216demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 货主实体类（简化版）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("shipper")
@Schema(description = "货主实体")
public class Shipper implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @Schema(description = "货主编码", required = true)
    private String shipperCode;

    @Schema(description = "货主名称", required = true)
    private String shipperName;

    @Schema(description = "联系人")
    private String contactPerson;

    @Schema(description = "联系电话")
    private String contactPhone;

    // 修改三：只保留地址字段，删除公司、邮箱、银行等字段
    @Schema(description = "地址")
    private String address;

    // 修改四：删除信用等级字段
    @Schema(description = "状态(0-停用,1-启用)")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}