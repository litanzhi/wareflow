package com.p2023115216demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p2023115216demo.entity.InventoryRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.Map;

@Mapper
public interface InventoryRecordMapper extends BaseMapper<InventoryRecord> {

    /** 查询总库存量 */
    @Select("SELECT COALESCE(SUM(current_stock), 0) FROM inventory_record")
    Integer selectTotalStock();

    /** 查询总库存价值（这里简化处理，实际可能需要关联商品价格表） */
    @Select("SELECT COALESCE(SUM(current_stock * 100), 0) FROM inventory_record") // 假设平均单价100元
    BigDecimal selectTotalValue();

    /** 查询库存统计信息 */
    @Select({
            "SELECT ",
            "COUNT(*) as totalRecords, ",
            "COALESCE(SUM(current_stock), 0) as totalStock, ",
            "SUM(CASE WHEN current_stock < min_stock THEN 1 ELSE 0 END) as lowStockCount, ",
            "SUM(CASE WHEN current_stock > max_stock THEN 1 ELSE 0 END) as overStockCount ",
            "FROM inventory_record"
    })
    Map<String, Object> selectInventoryStats();

    /** 分页查询库存记录（带统计） */
    Page<InventoryRecord> selectInventoryRecordPage(Page<InventoryRecord> page, @Param("params") Map<String, Object> params);

}