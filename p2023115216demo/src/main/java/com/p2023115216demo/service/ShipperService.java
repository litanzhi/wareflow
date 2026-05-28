package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.Shipper;

import java.util.List;
import java.util.Map;

/**
 * 货主服务接口
 */
public interface ShipperService extends IService<Shipper> {

    /**
     * 新增货主
     */
    boolean addShipper(Shipper shipper);

    /**
     * 更新货主
     */
    boolean updateShipper(Shipper shipper);

    /**
     * 删除货主
     */
    boolean deleteShipper(Integer id);

    /**
     * 根据编码查询货主
     */
    Shipper getByCode(String shipperCode);

    /**
     * 获取启用的货主列表
     */
    List<Shipper> getActiveShippers();

    /**
     * 启用货主
     */
    boolean enableShipper(Integer id);

    /**
     * 停用货主
     */
    boolean disableShipper(Integer id);

    /**
     * 搜索货主
     */
    List<Shipper> searchShippers(String keyword);

    /**
     * 获取货主统计信息
     */
    Map<String, Object> getShipperStats();
}