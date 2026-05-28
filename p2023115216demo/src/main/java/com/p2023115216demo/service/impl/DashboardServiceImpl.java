package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.p2023115216demo.entity.*;
import com.p2023115216demo.mapper.*;
import com.p2023115216demo.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 控制台仪表板服务实现类
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private InboundOrderMapper inboundOrderMapper;

    @Autowired
    private com.p2023115216demo.mapper.OutboundOrderMapper outboundOrderMapper;

    @Autowired
    private InventoryRecordMapper inventoryRecordMapper;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private StorageLocationMapper storageLocationMapper;

    // 修改一：注入用户相关Mapper
    @Autowired
    private UserMapper userMapper;

    // 修改二：注入出入库明细Mapper
    @Autowired
    private InboundOrderDetailMapper inboundOrderDetailMapper;

    @Autowired
    private com.p2023115216demo.mapper.OutboundOrderDetailMapper outboundOrderDetailMapper;

    @Override
    public Map<String, Object> getDashboardOverview() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 商品统计
            LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
            productWrapper.eq(Product::getStatus, 1); // 只统计启用商品
            long productCount = productMapper.selectCount(productWrapper);

            // 2. 库存商品统计
            LambdaQueryWrapper<InventoryRecord> inventoryWrapper = new LambdaQueryWrapper<>();
            long inventoryProductCount = inventoryRecordMapper.selectCount(inventoryWrapper);

            // 3. 总库存量
            Integer totalStock = inventoryRecordMapper.selectTotalStock();
            if (totalStock == null) {
                totalStock = 0;
            }

            // 4. 总库存价值（估算）
            BigDecimal totalValue = inventoryRecordMapper.selectTotalValue();
            if (totalValue == null) {
                totalValue = BigDecimal.ZERO;
            }

            // 5. 仓库数量
            LambdaQueryWrapper<Warehouse> warehouseWrapper = new LambdaQueryWrapper<>();
            warehouseWrapper.eq(Warehouse::getStatus, 1); // 启用状态
            long warehouseCount = warehouseMapper.selectCount(warehouseWrapper);

            // 6. 今日入库统计
            LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

            LambdaQueryWrapper<InboundOrder> todayInboundWrapper = new LambdaQueryWrapper<>();
            todayInboundWrapper.eq(InboundOrder::getStatus, 3); // 已完成
            todayInboundWrapper.ge(InboundOrder::getCreateTime, todayStart);
            todayInboundWrapper.le(InboundOrder::getCreateTime, todayEnd);
            List<InboundOrder> todayInboundOrders = inboundOrderMapper.selectList(todayInboundWrapper);

            int todayInboundCount = todayInboundOrders.size();
            int todayInboundQuantity = todayInboundOrders.stream()
                    .mapToInt(InboundOrder::getTotalQuantity)
                    .sum();
            BigDecimal todayInboundAmount = todayInboundOrders.stream()
                    .map(InboundOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 7. 今日出库统计
            LambdaQueryWrapper<OutboundOrder> todayOutboundWrapper = new LambdaQueryWrapper<>();
            todayOutboundWrapper.eq(OutboundOrder::getStatus, 3); // 已完成
            todayOutboundWrapper.ge(OutboundOrder::getCreateTime, todayStart);
            todayOutboundWrapper.le(OutboundOrder::getCreateTime, todayEnd);
            List<OutboundOrder> todayOutboundOrders = outboundOrderMapper.selectList(todayOutboundWrapper);

            int todayOutboundCount = todayOutboundOrders.size();
            int todayOutboundQuantity = todayOutboundOrders.stream()
                    .mapToInt(OutboundOrder::getTotalQuantity)
                    .sum();

            result.put("success", true);
            result.put("data", Map.of(
                    "productCount", productCount,
                    "inventoryProductCount", inventoryProductCount,
                    "totalStock", totalStock,
                    "totalValue", totalValue.setScale(2, RoundingMode.HALF_UP),
                    "warehouseCount", warehouseCount,
                    "todayInboundCount", todayInboundCount,
                    "todayInboundQuantity", todayInboundQuantity,
                    "todayInboundAmount", todayInboundAmount.setScale(2, RoundingMode.HALF_UP),
                    "todayOutboundCount", todayOutboundCount,
                    "todayOutboundQuantity", todayOutboundQuantity
            ));

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取控制台概览失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getInventoryOverview() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 查询库存记录
            LambdaQueryWrapper<InventoryRecord> wrapper = new LambdaQueryWrapper<>();
            List<InventoryRecord> records = inventoryRecordMapper.selectList(wrapper);

            // 统计各类数据
            int totalStock = 0;
            BigDecimal totalValue = BigDecimal.ZERO;
            int lowStockCount = 0;
            int overStockCount = 0;
            int zeroStockCount = 0;

            for (InventoryRecord record : records) {
                totalStock += record.getCurrentStock();

                // 估算价值（使用商品平均价格，这里简化处理）
                BigDecimal estimatedValue = BigDecimal.valueOf(record.getCurrentStock() * 100); // 假设平均单价100元
                totalValue = totalValue.add(estimatedValue);

                // 检查库存状态
                if (record.getCurrentStock() < record.getMinStock()) {
                    lowStockCount++;
                }
                if (record.getCurrentStock() > record.getMaxStock()) {
                    overStockCount++;
                }
                if (record.getCurrentStock() == 0) {
                    zeroStockCount++;
                }
            }

            // 计算平均库存周转率（简化版）
            double avgTurnoverRate = calculateAvgTurnoverRate();

            result.put("success", true);
            result.put("data", Map.of(
                    "totalStock", totalStock,
                    "totalValue", totalValue.setScale(2, RoundingMode.HALF_UP),
                    "lowStockCount", lowStockCount,
                    "overStockCount", overStockCount,
                    "zeroStockCount", zeroStockCount,
                    "avgTurnoverRate", Math.round(avgTurnoverRate * 100.0) / 100.0,
                    "totalItems", records.size()
            ));

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取库存概览失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getInboundOutboundTrend(Integer days) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (days == null) {
                days = 30; // 默认30天
            }

            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(days - 1);

            List<Map<String, Object>> trendData = new ArrayList<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            // 生成每天的统计数据
            for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
                String dateStr = date.format(formatter);

                // 入库统计
                LambdaQueryWrapper<InboundOrder> inboundWrapper = new LambdaQueryWrapper<>();
                inboundWrapper.eq(InboundOrder::getStatus, 3); // 已完成
                inboundWrapper.ge(InboundOrder::getCreateTime, date.atStartOfDay());
                inboundWrapper.le(InboundOrder::getCreateTime, date.atTime(23, 59, 59));
                List<InboundOrder> inboundOrders = inboundOrderMapper.selectList(inboundWrapper);

                int inboundCount = inboundOrders.size();
                int inboundQuantity = inboundOrders.stream()
                        .mapToInt(InboundOrder::getTotalQuantity)
                        .sum();
                BigDecimal inboundAmount = inboundOrders.stream()
                        .map(InboundOrder::getTotalAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // 出库统计
                LambdaQueryWrapper<OutboundOrder> outboundWrapper = new LambdaQueryWrapper<>();
                outboundWrapper.eq(OutboundOrder::getStatus, 3); // 已完成
                outboundWrapper.ge(OutboundOrder::getCreateTime, date.atStartOfDay());
                outboundWrapper.le(OutboundOrder::getCreateTime, date.atTime(23, 59, 59));
                List<OutboundOrder> outboundOrders = outboundOrderMapper.selectList(outboundWrapper);

                int outboundCount = outboundOrders.size();
                int outboundQuantity = outboundOrders.stream()
                        .mapToInt(OutboundOrder::getTotalQuantity)
                        .sum();

                Map<String, Object> dayData = new HashMap<>();
                dayData.put("date", dateStr);
                dayData.put("inboundCount", inboundCount);
                dayData.put("inboundQuantity", inboundQuantity);
                dayData.put("inboundAmount", inboundAmount.setScale(2, RoundingMode.HALF_UP));
                dayData.put("outboundCount", outboundCount);
                dayData.put("outboundQuantity", outboundQuantity);

                trendData.add(dayData);
            }

            // 计算总计
            int totalInboundCount = trendData.stream()
                    .mapToInt(day -> (Integer) day.get("inboundCount"))
                    .sum();
            int totalInboundQuantity = trendData.stream()
                    .mapToInt(day -> (Integer) day.get("inboundQuantity"))
                    .sum();
            int totalOutboundCount = trendData.stream()
                    .mapToInt(day -> (Integer) day.get("outboundCount"))
                    .sum();
            int totalOutboundQuantity = trendData.stream()
                    .mapToInt(day -> (Integer) day.get("outboundQuantity"))
                    .sum();

            result.put("success", true);
            result.put("data", Map.of(
                    "trendData", trendData,
                    "totalInboundCount", totalInboundCount,
                    "totalInboundQuantity", totalInboundQuantity,
                    "totalOutboundCount", totalOutboundCount,
                    "totalOutboundQuantity", totalOutboundQuantity,
                    "startDate", startDate.format(formatter),
                    "endDate", endDate.format(formatter)
            ));

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取出入库趋势失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getWarehouseUsage() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 查询所有启用的仓库
            LambdaQueryWrapper<Warehouse> warehouseWrapper = new LambdaQueryWrapper<>();
            warehouseWrapper.eq(Warehouse::getStatus, 1);
            List<Warehouse> warehouses = warehouseMapper.selectList(warehouseWrapper);

            List<Map<String, Object>> usageData = new ArrayList<>();

            for (Warehouse warehouse : warehouses) {
                // 查询仓库的库位总数
                LambdaQueryWrapper<StorageLocation> locationWrapper = new LambdaQueryWrapper<>();
                locationWrapper.eq(StorageLocation::getWarehouseId, warehouse.getId());
                locationWrapper.eq(StorageLocation::getStatus, 1); // 启用状态
                long totalLocations = storageLocationMapper.selectCount(locationWrapper);

                // 查询已占用的库位（简化：有库存记录的商品所在库位）
                // 这里需要根据实际业务逻辑调整
                long usedLocations = 0; // 简化处理

                // 计算使用率
                double usageRate = 0;
                if (totalLocations > 0) {
                    usageRate = (double) usedLocations / totalLocations * 100;
                }

                Map<String, Object> warehouseData = new HashMap<>();
                warehouseData.put("warehouseId", warehouse.getId());
                warehouseData.put("warehouseName", warehouse.getWarehouseName());
                warehouseData.put("totalLocations", totalLocations);
                warehouseData.put("usedLocations", usedLocations);
                warehouseData.put("availableLocations", totalLocations - usedLocations);
                warehouseData.put("usageRate", Math.round(usageRate * 100.0) / 100.0);
                warehouseData.put("status", warehouse.getStatus());

                usageData.add(warehouseData);
            }

            // 按使用率排序
            usageData.sort((a, b) -> {
                Double rateA = (Double) a.get("usageRate");
                Double rateB = (Double) b.get("usageRate");
                return rateB.compareTo(rateA);
            });

            // 计算总体使用率
            double totalUsageRate = usageData.stream()
                    .mapToDouble(data -> (Double) data.get("usageRate"))
                    .average()
                    .orElse(0.0);

            result.put("success", true);
            result.put("data", Map.of(
                    "usageData", usageData,
                    "totalUsageRate", Math.round(totalUsageRate * 100.0) / 100.0,
                    "warehouseCount", warehouses.size()
            ));

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取仓库使用率失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getInventoryAlerts() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 查询库存记录
            LambdaQueryWrapper<InventoryRecord> wrapper = new LambdaQueryWrapper<>();
            List<InventoryRecord> records = inventoryRecordMapper.selectList(wrapper);

            List<Map<String, Object>> lowStockAlerts = new ArrayList<>();
            List<Map<String, Object>> overStockAlerts = new ArrayList<>();
            List<Map<String, Object>> zeroStockAlerts = new ArrayList<>();

            for (InventoryRecord record : records) {
                Map<String, Object> alertData = new HashMap<>();
                alertData.put("productId", record.getProductId());
                alertData.put("productCode", record.getProductCode());
                alertData.put("productName", record.getProductName());
                alertData.put("warehouseId", record.getWarehouseId());
                alertData.put("warehouseName", record.getWarehouseName());
                alertData.put("currentStock", record.getCurrentStock());
                alertData.put("minStock", record.getMinStock());
                alertData.put("maxStock", record.getMaxStock());
                alertData.put("safetyStock", record.getSafetyStock());
                alertData.put("stockStatus", record.getStockStatus());

                // 判断预警类型
                if (record.getCurrentStock() <= 0) {
                    // 零库存预警
                    alertData.put("alertType", "zero_stock");
                    alertData.put("alertLevel", "high");
                    alertData.put("message", "商品库存为0，需要立即补货");
                    zeroStockAlerts.add(alertData);
                } else if (record.getCurrentStock() < record.getMinStock()) {
                    // 低于最低库存预警
                    alertData.put("alertType", "low_stock");
                    alertData.put("alertLevel", "medium");
                    alertData.put("message", String.format("库存低于最低库存（当前：%d，最低：%d）",
                            record.getCurrentStock(), record.getMinStock()));
                    lowStockAlerts.add(alertData);
                } else if (record.getCurrentStock() > record.getMaxStock()) {
                    // 高于最高库存预警
                    alertData.put("alertType", "over_stock");
                    alertData.put("alertLevel", "low");
                    alertData.put("message", String.format("库存超过最高库存（当前：%d，最高：%d）",
                            record.getCurrentStock(), record.getMaxStock()));
                    overStockAlerts.add(alertData);
                }
            }

            // 按预警级别排序
            lowStockAlerts.sort((a, b) -> {
                Integer stockA = (Integer) a.get("currentStock");
                Integer stockB = (Integer) b.get("currentStock");
                return stockA.compareTo(stockB);
            });

            result.put("success", true);
            result.put("data", Map.of(
                    "lowStockAlerts", lowStockAlerts,
                    "overStockAlerts", overStockAlerts,
                    "zeroStockAlerts", zeroStockAlerts,
                    "totalAlerts", lowStockAlerts.size() + overStockAlerts.size() + zeroStockAlerts.size(),
                    "lowStockCount", lowStockAlerts.size(),
                    "overStockCount", overStockAlerts.size(),
                    "zeroStockCount", zeroStockAlerts.size()
            ));

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取库存预警失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getQuickStats() {
        Map<String, Object> result = new HashMap<>();

        try {
            LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

            // 1. 今日待入库单数
            LambdaQueryWrapper<InboundOrder> pendingInboundWrapper = new LambdaQueryWrapper<>();
            pendingInboundWrapper.in(InboundOrder::getStatus, 1, 2); // 待入库、入库中
            long todayPendingInbound = inboundOrderMapper.selectCount(pendingInboundWrapper);

            // 2. 今日待出库单数
            LambdaQueryWrapper<OutboundOrder> pendingOutboundWrapper = new LambdaQueryWrapper<>();
            pendingOutboundWrapper.in(OutboundOrder::getStatus, 1, 2); // 待出库、出库中
            long todayPendingOutbound = outboundOrderMapper.selectCount(pendingOutboundWrapper);

            // 3. 今日新增商品数
            LambdaQueryWrapper<Product> newProductWrapper = new LambdaQueryWrapper<>();
            newProductWrapper.ge(Product::getCreateTime, todayStart);
            newProductWrapper.le(Product::getCreateTime, todayEnd);
            long todayNewProducts = productMapper.selectCount(newProductWrapper);

            // 4. 今日活跃用户数（简化：今日登录用户）
            LambdaQueryWrapper<User> activeUserWrapper = new LambdaQueryWrapper<>();
            // 修改三：根据实际用户表字段调整
            // activeUserWrapper.ge(User::getLastLoginTime, todayStart);
            long todayActiveUsers = 0; // 简化处理

            // 5. 库存预警总数
            Map<String, Object> alertsData = getInventoryAlerts();
            int totalAlerts = 0;
            if (Boolean.TRUE.equals(alertsData.get("success"))) {
                Map<String, Object> data = (Map<String, Object>) alertsData.get("data");
                totalAlerts = (Integer) data.get("totalAlerts");
            }

            result.put("success", true);
            result.put("data", Map.of(
                    "todayPendingInbound", todayPendingInbound,
                    "todayPendingOutbound", todayPendingOutbound,
                    "todayNewProducts", todayNewProducts,
                    "todayActiveUsers", todayActiveUsers,
                    "totalAlerts", totalAlerts,
                    "currentTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            ));

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取快速统计失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getProductStockRank(Integer limit) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (limit == null) {
                limit = 10; // 默认前10
            }

            // 查询库存记录，按库存量排序
            LambdaQueryWrapper<InventoryRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(InventoryRecord::getCurrentStock);
            wrapper.last("LIMIT " + limit);
            List<InventoryRecord> records = inventoryRecordMapper.selectList(wrapper);

            List<Map<String, Object>> rankList = new ArrayList<>();
            int rank = 1;

            for (InventoryRecord record : records) {
                Map<String, Object> rankData = new HashMap<>();
                rankData.put("rank", rank++);
                rankData.put("productId", record.getProductId());
                rankData.put("productCode", record.getProductCode());
                rankData.put("productName", record.getProductName());
                rankData.put("warehouseName", record.getWarehouseName());
                rankData.put("currentStock", record.getCurrentStock());
                rankData.put("minStock", record.getMinStock());
                rankData.put("maxStock", record.getMaxStock());

                // 计算库存状态
                String stockStatus;
                if (record.getCurrentStock() <= 0) {
                    stockStatus = "缺货";
                } else if (record.getCurrentStock() < record.getMinStock()) {
                    stockStatus = "不足";
                } else if (record.getCurrentStock() > record.getMaxStock()) {
                    stockStatus = "超量";
                } else {
                    stockStatus = "正常";
                }
                rankData.put("stockStatus", stockStatus);

                rankList.add(rankData);
            }

            result.put("success", true);
            result.put("data", rankList);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取商品库存排行失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getTodayTasks() {
        Map<String, Object> result = new HashMap<>();

        try {
            LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

            List<Map<String, Object>> tasks = new ArrayList<>();

            // 1. 待入库任务
            LambdaQueryWrapper<InboundOrder> inboundTasksWrapper = new LambdaQueryWrapper<>();
            inboundTasksWrapper.in(InboundOrder::getStatus, 1, 2); // 待入库、入库中
            inboundTasksWrapper.ge(InboundOrder::getCreateTime, todayStart);
            inboundTasksWrapper.le(InboundOrder::getCreateTime, todayEnd);
            List<InboundOrder> inboundTasks = inboundOrderMapper.selectList(inboundTasksWrapper);

            for (InboundOrder order : inboundTasks) {
                Map<String, Object> task = new HashMap<>();
                task.put("taskId", order.getId());
                task.put("taskType", "inbound");
                task.put("taskCode", order.getOrderCode());
                task.put("taskName", "入库单处理");
                task.put("description", String.format("入库单号：%s，仓库：%s",
                        order.getOrderCode(), order.getWarehouseName()));
                task.put("status", order.getStatus());
                task.put("statusText", getOrderStatusText(order.getStatus()));
                task.put("priority", "medium");
                task.put("createTime", order.getCreateTime());
                tasks.add(task);
            }

            // 2. 待出库任务
            LambdaQueryWrapper<OutboundOrder> outboundTasksWrapper = new LambdaQueryWrapper<>();
            outboundTasksWrapper.in(OutboundOrder::getStatus, 1, 2); // 待出库、出库中
            outboundTasksWrapper.ge(OutboundOrder::getCreateTime, todayStart);
            outboundTasksWrapper.le(OutboundOrder::getCreateTime, todayEnd);
            List<OutboundOrder> outboundTasks = outboundOrderMapper.selectList(outboundTasksWrapper);

            for (OutboundOrder order : outboundTasks) {
                Map<String, Object> task = new HashMap<>();
                task.put("taskId", order.getId());
                task.put("taskType", "outbound");
                task.put("taskCode", order.getOrderCode());
                task.put("taskName", "出库单处理");
                task.put("description", String.format("出库单号：%s，仓库：%s",
                        order.getOrderCode(), order.getWarehouseName()));
                task.put("status", order.getStatus());
                task.put("statusText", getOutboundOrderStatusText(order.getStatus()));
                task.put("priority", "high");
                task.put("createTime", order.getCreateTime());
                tasks.add(task);
            }

            // 按优先级和创建时间排序
            tasks.sort((a, b) -> {
                String priorityA = (String) a.get("priority");
                String priorityB = (String) b.get("priority");

                // 优先级比较：high > medium > low
                int priorityCompare = getPriorityValue(priorityB) - getPriorityValue(priorityA);
                if (priorityCompare != 0) {
                    return priorityCompare;
                }

                // 按创建时间倒序
                Date timeA = (Date) a.get("createTime");
                Date timeB = (Date) b.get("createTime");
                return timeB.compareTo(timeA);
            });

            result.put("success", true);
            result.put("data", Map.of(
                    "tasks", tasks,
                    "totalTasks", tasks.size(),
                    "inboundTasks", inboundTasks.size(),
                    "outboundTasks", outboundTasks.size(),
                    "completedTasks", 0 // 简化处理
            ));

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取今日任务失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getSystemMetrics() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 系统性能指标（简化版本，实际项目中可能需要更复杂的监控）
            Runtime runtime = Runtime.getRuntime();

            // 内存使用情况
            long totalMemory = runtime.totalMemory() / (1024 * 1024); // MB
            long freeMemory = runtime.freeMemory() / (1024 * 1024); // MB
            long usedMemory = totalMemory - freeMemory;
            double memoryUsageRate = (double) usedMemory / totalMemory * 100;

            // 数据库连接信息（简化）
            int activeConnections = 5; // 模拟值
            int maxConnections = 100; // 模拟值
            double connectionUsageRate = (double) activeConnections / maxConnections * 100;

            // 系统运行时间
            long startTime = System.currentTimeMillis();
            long uptime = System.currentTimeMillis() - startTime;
            String formattedUptime = formatUptime(uptime);

            // 请求统计（简化）
            int todayRequests = 156; // 模拟值
            int successRate = 98; // 模拟成功率

            Map<String, Object> metricsData = new HashMap<>();
            metricsData.put("memoryTotal", totalMemory);
            metricsData.put("memoryUsed", usedMemory);
            metricsData.put("memoryFree", freeMemory);
            metricsData.put("memoryUsageRate", Math.round(memoryUsageRate * 100.0) / 100.0);
            metricsData.put("activeConnections", activeConnections);
            metricsData.put("maxConnections", maxConnections);
            metricsData.put("connectionUsageRate", Math.round(connectionUsageRate * 100.0) / 100.0);
            metricsData.put("systemUptime", formattedUptime);
            metricsData.put("todayRequests", todayRequests);
            metricsData.put("successRate", successRate);
            metricsData.put("serverTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            result.put("success", true);
            result.put("data", metricsData);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取系统指标失败: " + e.getMessage());
        }

        return result;
    }

    // ========== 私有辅助方法 ==========

    /**
     * 计算平均库存周转率（简化版）
     */
    private double calculateAvgTurnoverRate() {
        try {
            // 查询近30天的出库总量
            LocalDateTime startDate = LocalDateTime.now().minusDays(30);

            LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OutboundOrder::getStatus, 3); // 已完成
            wrapper.ge(OutboundOrder::getCreateTime, startDate);
            List<OutboundOrder> orders = outboundOrderMapper.selectList(wrapper);

            int outboundQuantity = orders.stream()
                    .mapToInt(OutboundOrder::getTotalQuantity)
                    .sum();

            // 查询当前平均库存
            LambdaQueryWrapper<InventoryRecord> inventoryWrapper = new LambdaQueryWrapper<>();
            List<InventoryRecord> records = inventoryRecordMapper.selectList(inventoryWrapper);

            int avgStock = (int) records.stream()
                    .mapToInt(InventoryRecord::getCurrentStock)
                    .average()
                    .orElse(0);

            if (avgStock > 0) {
                return (double) outboundQuantity / avgStock;
            }

            return 0.0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    /**
     * 获取订单状态文本
     */
    private String getOrderStatusText(Integer status) {
        Map<Integer, String> statusMap = Map.of(
                1, "待入库",
                2, "入库中",
                3, "已完成",
                4, "已取消"
        );
        return statusMap.getOrDefault(status, "未知");
    }

    /**
     * 获取出库订单状态文本
     */
    private String getOutboundOrderStatusText(Integer status) {
        Map<Integer, String> statusMap = Map.of(
                1, "待出库",
                2, "出库中",
                3, "已完成",
                4, "已取消"
        );
        return statusMap.getOrDefault(status, "未知");
    }

    /**
     * 获取优先级数值
     */
    private int getPriorityValue(String priority) {
        Map<String, Integer> priorityMap = Map.of(
                "high", 3,
                "medium", 2,
                "low", 1
        );
        return priorityMap.getOrDefault(priority, 0);
    }

    /**
     * 格式化运行时间
     */
    private String formatUptime(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return String.format("%d天%d小时", days, hours % 24);
        } else if (hours > 0) {
            return String.format("%d小时%d分钟", hours, minutes % 60);
        } else if (minutes > 0) {
            return String.format("%d分钟", minutes);
        } else {
            return String.format("%d秒", seconds);
        }
    }
}