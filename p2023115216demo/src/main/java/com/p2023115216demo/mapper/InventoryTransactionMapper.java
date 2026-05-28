package com.p2023115216demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p2023115216demo.entity.InventoryTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface InventoryTransactionMapper extends BaseMapper<InventoryTransaction> {

    /**
     * 分页查询库存流水记录
     */
    Page<InventoryTransaction> selectTransactionPage(Page<InventoryTransaction> page,
                                                     @Param("params") Map<String, Object> params);

    /**
     * 获取商品最近一次流水记录
     */
    @Select("SELECT * FROM inventory_transaction " +
            "WHERE product_id = #{productId} " +
            "ORDER BY create_time DESC " +
            "LIMIT 1")
    InventoryTransaction selectLastTransaction(@Param("productId") Integer productId);
}