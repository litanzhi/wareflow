package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.Warehouse;
import com.p2023115216demo.mapper.WarehouseMapper;
import com.p2023115216demo.service.WarehouseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, Warehouse> implements WarehouseService {

    @Override
    public boolean addWarehouse(Warehouse warehouse) {
        // 检查仓库编码是否已存在
        QueryWrapper<Warehouse> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("warehouse_code", warehouse.getWarehouseCode());
        Warehouse existing = this.getOne(queryWrapper);
        if (existing != null) {
            throw new RuntimeException("仓库编码已存在");
        }

        // 设置创建时间
        warehouse.setCreateTime(new Date());
        warehouse.setUpdateTime(new Date());

        return this.save(warehouse);
    }

    @Override
    public boolean updateWarehouse(Warehouse warehouse) {
        // 检查仓库是否存在
        Warehouse existing = this.getById(warehouse.getId());
        if (existing == null) {
            throw new RuntimeException("仓库不存在");
        }

        // 如果修改了仓库编码，检查新编码是否已存在
        if (!existing.getWarehouseCode().equals(warehouse.getWarehouseCode())) {
            QueryWrapper<Warehouse> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("warehouse_code", warehouse.getWarehouseCode());
            Warehouse sameCode = this.getOne(queryWrapper);
            if (sameCode != null && !sameCode.getId().equals(warehouse.getId())) {
                throw new RuntimeException("仓库编码已存在");
            }
        }

        // 设置更新时间
        warehouse.setUpdateTime(new Date());

        return this.updateById(warehouse);
    }

    @Override
    @Transactional
    public boolean deleteWarehouse(Integer id) {
        // 检查仓库是否存在
        Warehouse warehouse = this.getById(id);
        if (warehouse == null) {
            throw new RuntimeException("仓库不存在");
        }

        // 删除仓库
        return this.removeById(id);
    }

    @Override
    public Warehouse getByCode(String warehouseCode) {
        QueryWrapper<Warehouse> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("warehouse_code", warehouseCode);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<Warehouse> getActiveWarehouses() {
        QueryWrapper<Warehouse> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);  // 状态为启用
        queryWrapper.orderByDesc("create_time");
        return this.list(queryWrapper);
    }

    @Override
    public boolean enableWarehouse(Integer id) {
        Warehouse warehouse = this.getById(id);
        if (warehouse != null) {
            warehouse.setStatus(1);  // 启用
            warehouse.setUpdateTime(new Date());
            return this.updateById(warehouse);
        }
        return false;
    }

    @Override
    public boolean disableWarehouse(Integer id) {
        Warehouse warehouse = this.getById(id);
        if (warehouse != null) {
            warehouse.setStatus(0);  // 停用
            warehouse.setUpdateTime(new Date());
            return this.updateById(warehouse);
        }
        return false;
    }

    @Override
    public List<Warehouse> searchWarehouses(String keyword) {
        QueryWrapper<Warehouse> queryWrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like("warehouse_code", keyword)
                    .or().like("warehouse_name", keyword)
                    .or().like("address", keyword)
                    .or().like("contact_person", keyword)
                    .or().like("contact_phone", keyword);
        }
        queryWrapper.orderByDesc("create_time");
        return this.list(queryWrapper);
    }
}