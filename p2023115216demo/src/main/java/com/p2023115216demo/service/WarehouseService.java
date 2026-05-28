package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.Warehouse;

import java.util.List;

public interface WarehouseService extends IService<Warehouse> {

    /**
     * 新增仓库
     */
    boolean addWarehouse(Warehouse warehouse);

    /**
     * 更新仓库
     */
    boolean updateWarehouse(Warehouse warehouse);

    /**
     * 删除仓库
     */
    boolean deleteWarehouse(Integer id);

    /**
     * 根据编码查询仓库
     */
    Warehouse getByCode(String warehouseCode);

    /**
     * 获取启用的仓库列表
     */
    List<Warehouse> getActiveWarehouses();

    /**
     * 启用仓库
     */
    boolean enableWarehouse(Integer id);

    /**
     * 停用仓库
     */
    boolean disableWarehouse(Integer id);

    /**
     * 搜索仓库
     */
    List<Warehouse> searchWarehouses(String keyword);
}