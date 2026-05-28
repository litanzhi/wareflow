package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.InventoryCheck;
import com.p2023115216demo.entity.InventoryCheckDetail;
import com.p2023115216demo.entity.Product;
import com.p2023115216demo.mapper.InventoryCheckDetailMapper;
import com.p2023115216demo.mapper.InventoryCheckMapper;
import com.p2023115216demo.mapper.ProductMapper;
import com.p2023115216demo.service.InventoryCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 盘点单服务实现类
 */
@Service
public class InventoryCheckServiceImpl extends ServiceImpl<InventoryCheckMapper, InventoryCheck> implements InventoryCheckService {

    @Autowired
    private InventoryCheckMapper inventoryCheckMapper;

    @Autowired
    private InventoryCheckDetailMapper inventoryCheckDetailMapper;

    @Autowired
    private ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createInventoryCheck(InventoryCheck inventoryCheck) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 生成盘点单号
            String checkCode = "INV" + System.currentTimeMillis();
            inventoryCheck.setCheckCode(checkCode);

            // 设置默认值
            inventoryCheck.setStatus(1); // 待盘点
            inventoryCheck.setTotalItems(0);
            inventoryCheck.setCheckedItems(0);
            // 修改：设置盘点日期为当前日期
            if (inventoryCheck.getCheckDate() == null) {
                inventoryCheck.setCheckDate(LocalDate.now());
            }
            inventoryCheck.setCreateTime(LocalDateTime.now());
            inventoryCheck.setUpdateTime(LocalDateTime.now());

            // 设置默认创建人
            inventoryCheck.setCreateUser("admin");

            // 保存盘点单
            boolean saveSuccess = this.save(inventoryCheck);
            if (!saveSuccess) {
                result.put("success", false);
                result.put("message", "创建盘点单失败");
                return result;
            }

            // 查询指定仓库下的启用的商品
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("status", 1); // 只选择启用的商品

            if (inventoryCheck.getWarehouseId() == null) {
                result.put("success", false);
                result.put("message", "请选择仓库");
                return result;
            }

            queryWrapper.eq("warehouse_id", inventoryCheck.getWarehouseId());

            // 查询仓库下所有商品
            List<Product> productList = productMapper.selectList(queryWrapper);

            // 如果没有商品，返回错误信息
            if (productList == null || productList.isEmpty()) {
                result.put("success", false);
                result.put("message", "该仓库下没有启用的商品");
                return result;
            }

            // 生成盘点明细
            List<InventoryCheckDetail> detailList = new ArrayList<>();
            for (Product product : productList) {
                InventoryCheckDetail detail = new InventoryCheckDetail();
                detail.setCheckId(inventoryCheck.getId());
                detail.setProductId(product.getId());
                detail.setProductCode(product.getProductCode());
                detail.setProductName(product.getProductName());
                // 修改二：正确获取系统库存数量
                detail.setSystemQuantity(product.getCurrentStock() != null ? product.getCurrentStock() : 0);
                detail.setActualQuantity(0); // 实际盘点数量默认为0
                // 修改三：修复差异计算逻辑 - 盘点前差异为0
                detail.setDifference(0); // 初始差异为0，等盘点时再计算
                detail.setStatus(1); // 待盘点
                detail.setBatchNo("BATCH" + System.currentTimeMillis() % 10000);

                detailList.add(detail);
            }

            // 批量保存明细
            if (!detailList.isEmpty()) {
                for (InventoryCheckDetail detail : detailList) {
                    inventoryCheckDetailMapper.insert(detail);
                }

                // 更新盘点单的商品总数
                inventoryCheck.setTotalItems(detailList.size());
                this.updateById(inventoryCheck);
            }

            result.put("success", true);
            result.put("message", "创建成功");
            result.put("data", inventoryCheck);
            result.put("totalItems", detailList.size());

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "创建失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public InventoryCheck getInventoryCheckDetail(Integer id) {
        InventoryCheck inventoryCheck = this.getById(id);
        if (inventoryCheck != null) {
            // 查询明细
            QueryWrapper<InventoryCheckDetail> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("check_id", id);
            List<InventoryCheckDetail> detailList = inventoryCheckDetailMapper.selectList(queryWrapper);
            inventoryCheck.setDetailList(detailList);

            // 计算统计信息
            int totalDiff = 0;
            int profitCount = 0;
            int lossCount = 0;

            for (InventoryCheckDetail detail : detailList) {
                // 修改四：确保差异被正确计算
                if (detail.getDifference() == 0 && detail.getActualQuantity() > 0) {
                    detail.setDifference(detail.getActualQuantity() - detail.getSystemQuantity());
                }
                totalDiff += detail.getDifference();
                if (detail.getDifference() > 0) {
                    profitCount++;
                } else if (detail.getDifference() < 0) {
                    lossCount++;
                }
            }

            inventoryCheck.setTotalDifference(totalDiff);
            inventoryCheck.setProfitItems(profitCount);
            inventoryCheck.setLossItems(lossCount);
        }
        return inventoryCheck;
    }

    @Override
    public Map<String, Object> searchInventoryChecks(Map<String, Object> params, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 创建分页对象
            Page<InventoryCheck> pageObj = new Page<>(page, size);
            Page<InventoryCheck> checkPage = inventoryCheckMapper.selectInventoryCheckPage(pageObj, params);

            result.put("success", true);
            result.put("data", checkPage.getRecords());
            result.put("total", checkPage.getTotal());
            result.put("pages", checkPage.getPages());
            result.put("current", checkPage.getCurrent());
            result.put("size", checkPage.getSize());

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> recordCheckResult(List<InventoryCheckDetail> details) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (details == null || details.isEmpty()) {
                result.put("success", false);
                result.put("message", "盘点结果不能为空");
                return result;
            }

            int checkId = details.get(0).getCheckId();
            int checkedCount = 0;

            // 更新每个明细
            for (InventoryCheckDetail detail : details) {
                // 计算差异
                int difference = detail.getActualQuantity() - detail.getSystemQuantity();
                detail.setDifference(difference);
                detail.setStatus(2); // 已盘点

                inventoryCheckDetailMapper.updateById(detail);

                if (detail.getActualQuantity() > 0) {
                    checkedCount++;
                }
            }

            // 更新盘点单状态
            InventoryCheck inventoryCheck = this.getById(checkId);
            if (inventoryCheck != null) {
                inventoryCheck.setCheckedItems(checkedCount);

                // 如果有商品已盘点，状态改为盘点中
                if (checkedCount > 0 && inventoryCheck.getStatus() == 1) {
                    inventoryCheck.setStatus(2); // 盘点中
                }

                this.updateById(inventoryCheck);
            }

            result.put("success", true);
            result.put("message", "录入成功");
            result.put("checkedCount", checkedCount);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "录入失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> completeInventoryCheck(Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            InventoryCheck inventoryCheck = this.getById(id);
            if (inventoryCheck == null) {
                result.put("success", false);
                result.put("message", "盘点单不存在");
                return result;
            }

            if (inventoryCheck.getStatus() == 3) {
                result.put("success", false);
                result.put("message", "盘点单已完成");
                return result;
            }

            // 查询明细
            QueryWrapper<InventoryCheckDetail> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("check_id", id);
            List<InventoryCheckDetail> detailList = inventoryCheckDetailMapper.selectList(queryWrapper);

            // 统计信息
            int totalProfit = 0; // 盘盈总数
            int totalLoss = 0;   // 盘亏总数
            int adjustedItems = 0; // 调整的商品数

            // 确保库存调整正确执行
            for (InventoryCheckDetail detail : detailList) {
                // 只有实际盘点数量大于0的才调整库存
                if (detail.getActualQuantity() > 0 && detail.getDifference() != 0) {
                    // 更新商品库存
                    Product product = productMapper.selectById(detail.getProductId());
                    if (product != null) {
                        // 修改六：直接设置盘点后的数量，而不是增减
                        product.setCurrentStock(detail.getActualQuantity());
                        product.setUpdateTime(LocalDateTime.now());
                        productMapper.updateById(product);

                        adjustedItems++;

                        if (detail.getDifference() > 0) {
                            totalProfit += detail.getDifference();
                        } else {
                            totalLoss += Math.abs(detail.getDifference());
                        }

                        System.out.println("盘点完成：商品ID=" + product.getId() +
                                ", 商品名称=" + product.getProductName() +
                                ", 原库存=" + detail.getSystemQuantity() +
                                ", 新库存=" + detail.getActualQuantity() +
                                ", 差异=" + detail.getDifference());
                    }
                }
            }

            // 更新盘点单状态
            inventoryCheck.setStatus(3); // 已完成
            inventoryCheck.setUpdateTime(LocalDateTime.now());
            this.updateById(inventoryCheck);

            result.put("success", true);
            result.put("message", "盘点完成，库存已自动调整");
            result.put("totalProfit", totalProfit);
            result.put("totalLoss", totalLoss);
            result.put("adjustedItems", adjustedItems);
            result.put("totalItems", inventoryCheck.getTotalItems());

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "完成盘点失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deleteInventoryCheck(Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 检查状态，只有待盘点或盘点中的可以删除
            InventoryCheck inventoryCheck = this.getById(id);
            if (inventoryCheck == null) {
                result.put("success", false);
                result.put("message", "盘点单不存在");
                return result;
            }

            if (inventoryCheck.getStatus() == 3) {
                result.put("success", false);
                result.put("message", "已完成的盘点单不能删除");
                return result;
            }

            // 删除明细
            QueryWrapper<InventoryCheckDetail> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("check_id", id);
            inventoryCheckDetailMapper.delete(queryWrapper);

            // 删除主表
            boolean deleteSuccess = this.removeById(id);

            result.put("success", deleteSuccess);
            result.put("message", deleteSuccess ? "删除成功" : "删除失败");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public Map<String, Object> getInventoryStats() {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> data = new HashMap<>();

        try {
            // 总盘点单数
            long totalChecks = this.count();
            data.put("totalChecks", totalChecks);

            // 待盘点数量
            QueryWrapper<InventoryCheck> pendingQuery = new QueryWrapper<>();
            pendingQuery.eq("status", 1);
            long pendingChecks = this.count(pendingQuery);
            data.put("pendingChecks", pendingChecks);

            // 盘点中数量
            QueryWrapper<InventoryCheck> checkingQuery = new QueryWrapper<>();
            checkingQuery.eq("status", 2);
            long checkingChecks = this.count(checkingQuery);
            data.put("checkingChecks", checkingChecks);

            // 已完成数量
            QueryWrapper<InventoryCheck> completedQuery = new QueryWrapper<>();
            completedQuery.eq("status", 3);
            long completedChecks = this.count(completedQuery);
            data.put("completedChecks", completedChecks);

            // 今日盘点单
            QueryWrapper<InventoryCheck> todayQuery = new QueryWrapper<>();
            todayQuery.eq("check_date", LocalDate.now());
            long todayChecks = this.count(todayQuery);
            data.put("todayChecks", todayChecks);

            result.put("success", true);
            result.put("data", data); // 修改：将统计数据包装在data字段中

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取统计失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }
}