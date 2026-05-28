package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.InventoryCheck;
import com.p2023115216demo.entity.InventoryCheckDetail;

import java.util.List;
import java.util.Map;

/**
 * 盘点单服务接口
 */
public interface InventoryCheckService extends IService<InventoryCheck> {

    /** 创建盘点单 */
    Map<String, Object> createInventoryCheck(InventoryCheck inventoryCheck);

    /** 获取盘点单详情（包含明细） */
    InventoryCheck getInventoryCheckDetail(Integer id);

    /** 搜索盘点单 */
    Map<String, Object> searchInventoryChecks(Map<String, Object> params, Integer page, Integer size);

    /** 录入盘点结果 */
    Map<String, Object> recordCheckResult(List<InventoryCheckDetail> details);

    /** 完成盘点（自动调整库存） */
    Map<String, Object> completeInventoryCheck(Integer id);

    /** 删除盘点单 */
    Map<String, Object> deleteInventoryCheck(Integer id);

    /** 获取盘点统计信息 */
    Map<String, Object> getInventoryStats();
}