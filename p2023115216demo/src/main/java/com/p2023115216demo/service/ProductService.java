package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.Product;

import java.util.Map;

/**
 * 商品服务接口
 */
public interface ProductService extends IService<Product> {

    /**
     * 添加商品
     */
    boolean addProduct(Product product);

    /**
     * 更新商品
     */
    boolean updateProduct(Product product);

    /**
     * 删除商品
     */
    boolean deleteProduct(Integer id);

    /**
     * 启用商品
     */
    boolean enableProduct(Integer id);

    /**
     * 停用商品
     */
    boolean disableProduct(Integer id);

    /**
     * 搜索商品
     */
    Map<String, Object> searchProducts(String keyword, Integer categoryId,
                                       Integer shipperId, Integer status,
                                       Integer page, Integer size);



    /**
     * 检查商品编码是否重复
     */
    boolean isProductCodeExists(String productCode, Integer excludeId);

    /**
     * 检查条形码是否重复
     */
    boolean isBarcodeExists(String barcode, Integer excludeId);

    /**
     * 获取商品统计信息
     */
    Map<String, Object> getProductStats();
}