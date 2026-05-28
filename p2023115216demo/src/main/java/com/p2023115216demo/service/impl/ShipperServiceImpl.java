package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.Shipper;
import com.p2023115216demo.mapper.ShipperMapper;
import com.p2023115216demo.service.ShipperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 货主服务实现类
 */
@Service
public class ShipperServiceImpl extends ServiceImpl<ShipperMapper, Shipper> implements ShipperService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addShipper(Shipper shipper) {
        // 检查编码是否重复
        LambdaQueryWrapper<Shipper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Shipper::getShipperCode, shipper.getShipperCode());
        if (count(wrapper) > 0) {
            throw new RuntimeException("货主编码已存在");
        }

        // 设置默认状态为启用
        if (shipper.getStatus() == null) {
            shipper.setStatus(1);
        }

        return save(shipper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateShipper(Shipper shipper) {
        // 检查编码是否重复（排除自身）
        LambdaQueryWrapper<Shipper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Shipper::getShipperCode, shipper.getShipperCode())
                .ne(Shipper::getId, shipper.getId());
        if (count(wrapper) > 0) {
            throw new RuntimeException("货主编码已存在");
        }

        return updateById(shipper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteShipper(Integer id) {
        // 这里可以添加业务逻辑检查，比如检查货主是否有未完成的业务
        return removeById(id);
    }

    @Override
    public Shipper getByCode(String shipperCode) {
        LambdaQueryWrapper<Shipper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Shipper::getShipperCode, shipperCode);
        return getOne(wrapper);
    }

    @Override
    public List<Shipper> getActiveShippers() {
        LambdaQueryWrapper<Shipper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Shipper::getStatus, 1)
                .orderByAsc(Shipper::getShipperCode);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean enableShipper(Integer id) {
        Shipper shipper = getById(id);
        if (shipper == null) {
            return false;
        }
        shipper.setStatus(1);
        return updateById(shipper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean disableShipper(Integer id) {
        Shipper shipper = getById(id);
        if (shipper == null) {
            return false;
        }
        shipper.setStatus(0);
        return updateById(shipper);
    }

    @Override
    public List<Shipper> searchShippers(String keyword) {
        LambdaQueryWrapper<Shipper> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Shipper::getShipperCode, keyword)
                .or()
                .like(Shipper::getShipperName, keyword)
                .orderByDesc(Shipper::getCreateTime);
        return list(wrapper);
    }

    @Override
    public Map<String, Object> getShipperStats() {
        Map<String, Object> stats = new HashMap<>();

        // 总货主数
        long total = count();
        stats.put("total", total);

        // 启用的货主数
        LambdaQueryWrapper<Shipper> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.eq(Shipper::getStatus, 1);
        long activeCount = count(activeWrapper);
        stats.put("activeCount", activeCount);

        // 停用的货主数
        long inactiveCount = total - activeCount;
        stats.put("inactiveCount", inactiveCount);

        return stats;
    }
}