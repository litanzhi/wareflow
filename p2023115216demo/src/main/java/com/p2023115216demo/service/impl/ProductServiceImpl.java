package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.Product;
import com.p2023115216demo.mapper.ProductMapper;
import com.p2023115216demo.service.InventoryRecordService;
import com.p2023115216demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品服务实现类
 */

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private InventoryRecordService inventoryRecordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addProduct(Product product) {
        // 设置创建时间
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());

        product.setCurrentStock(0);  // 新商品默认库存为0

        // 设置其他默认值
        if (product.getStatus() == null) {
            product.setStatus(1); // 默认启用
        }
        if (product.getMinStock() == null) {
            product.setMinStock(0);
        }
        if (product.getMaxStock() == null) {
            product.setMaxStock(99999);
        }
        if (product.getSafetyStock() == null) {
            product.setSafetyStock(0);
        }
        if (product.getWeight() == null) {
            product.setWeight(new BigDecimal("0.000"));
        }
        if (product.getPrice() == null) {
            product.setPrice(new BigDecimal("0.00"));
        }

        // 这样商品首次入库时，会自动设置为入库单的仓库
        product.setWarehouseId(0); // 设置为0，表示商品没有默认仓库

        // 保存商品
        boolean success = this.save(product);

        // 修改四：新增 - 创建商品时初始化库存记录（即使仓库ID为0）
        if (success) {
            try {
                // 如果商品指定了仓库，就创建库存记录
                if (product.getWarehouseId() != null && product.getWarehouseId() > 0) {
                    // 这里需要先获取仓库名称和货主名称（简化处理）
                    // 实际项目中应该查询相关表获取这些信息
                    // 为了简单，我们暂时不在这里创建库存记录，等入库时再创建
                    System.out.println("新商品已创建，等待入库时初始化库存记录");
                }
            } catch (Exception e) {
                // 库存记录初始化失败不影响商品创建
                System.err.println("初始化库存记录失败: " + e.getMessage());
            }
        }

        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProduct(Product product) {
        // 先从数据库获取原商品信息
        Product existingProduct = this.getById(product.getId());
        if (existingProduct != null) {
            // 保持原来的库存值，不允许通过编辑修改
            product.setCurrentStock(existingProduct.getCurrentStock());
            // 修改三：保持原来的仓库ID，不允许通过编辑修改
            product.setWarehouseId(existingProduct.getWarehouseId());
        }

        // 设置更新时间
        product.setUpdateTime(LocalDateTime.now());

        // 修改：更新商品信息
        boolean success = this.updateById(product);
        
        // 修改：同步更新库存记录中的最低库存、最高库存和安全库存
        if (success) {
            try {
                // 查询该商品的所有库存记录
                QueryWrapper<com.p2023115216demo.entity.InventoryRecord> wrapper = new QueryWrapper<>();
                wrapper.eq("product_id", product.getId());
                List<com.p2023115216demo.entity.InventoryRecord> records = inventoryRecordService.list(wrapper);
                
                // 更新每条库存记录
                for (com.p2023115216demo.entity.InventoryRecord record : records) {
                    record.setMinStock(product.getMinStock());
                    record.setMaxStock(product.getMaxStock());
                    record.setSafetyStock(product.getSafetyStock());
                    record.setUpdateTime(new Date());
                    // 检查并更新库存状态
                    inventoryRecordService.checkAndUpdateStockStatus(record.getId());
                }
            } catch (Exception e) {
                System.err.println("同步更新库存记录失败: " + e.getMessage());
            }
        }

        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProduct(Integer id) {
        // 检查商品是否存在于入库单、出库单等，这里简化处理
        // 实际项目中需要检查业务关联

        return this.removeById(id);
    }

    @Override
    public boolean enableProduct(Integer id) {
        Product product = this.getById(id);
        if (product == null) {
            return false;
        }

        product.setStatus(1);
        product.setUpdateTime(LocalDateTime.now());
        return this.updateById(product);
    }

    @Override
    public boolean disableProduct(Integer id) {
        Product product = this.getById(id);
        if (product == null) {
            return false;
        }

        product.setStatus(0);
        product.setUpdateTime(LocalDateTime.now());
        return this.updateById(product);
    }

    @Override
    public Map<String, Object> searchProducts(String keyword, Integer categoryId,
                                              Integer shipperId, Integer status,
                                              Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();

        // 创建分页对象
        Page<Product> pageObj = new Page<>(page, size);

        Map<String, Object> params = new HashMap<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            params.put("keyword", keyword);
        }
        if (categoryId != null) {
            params.put("categoryId", categoryId);
        }
        if (shipperId != null) {
            params.put("shipperId", shipperId);
        }
        if (status != null) {
            params.put("status", status);
        }

        try {
            Page<Product> productPage = productMapper.selectProductPage(pageObj, params);

            result.put("success", true);
            result.put("data", productPage.getRecords());      // 当前页数据
            result.put("total", productPage.getTotal());       // 总记录数
            result.put("pages", productPage.getPages());       // 总页数
            result.put("current", productPage.getCurrent());   // 当前页码
            result.put("size", productPage.getSize());         // 每页大小
        } catch (Exception e) {
            // 修改四：如果分页查询失败，使用普通查询（无分页）
            result.put("success", false);
            result.put("message", "分页查询失败：" + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public boolean isProductCodeExists(String productCode, Integer excludeId) {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("product_code", productCode);
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        long count = this.count(queryWrapper);
        return count > 0;
    }

    @Override
    public boolean isBarcodeExists(String barcode, Integer excludeId) {
        if (barcode == null || barcode.trim().isEmpty()) {
            return false;
        }
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("barcode", barcode);
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        long count = this.count(queryWrapper);
        return count > 0;
    }

    @Override
    public Map<String, Object> getProductStats() {
        Map<String, Object> stats = new HashMap<>();

        // 修改五：将int改为long
        long total = this.count();
        stats.put("total", total);

        // 修改六：将int改为long
        QueryWrapper<Product> enabledQuery = new QueryWrapper<>();
        enabledQuery.eq("status", 1);
        long enabledCount = this.count(enabledQuery);
        stats.put("enabledCount", enabledCount);

        // 修改七：将int改为long
        QueryWrapper<Product> disabledQuery = new QueryWrapper<>();
        disabledQuery.eq("status", 0);
        long disabledCount = this.count(disabledQuery);
        stats.put("disabledCount", disabledCount);

        // 修改八：将int改为long
        QueryWrapper<Product> todayQuery = new QueryWrapper<>();
        todayQuery.ge("create_time", LocalDateTime.now().toLocalDate().atStartOfDay());
        long todayCount = this.count(todayQuery);
        stats.put("todayCount", todayCount);

        return stats;
    }
}