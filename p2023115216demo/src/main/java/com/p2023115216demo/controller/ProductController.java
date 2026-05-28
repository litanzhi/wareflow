package com.p2023115216demo.controller;

import com.p2023115216demo.entity.Product;
import com.p2023115216demo.exception.FileUploadException;
import com.p2023115216demo.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 商品管理控制器
 */
@RestController
@RequestMapping("/api/product")
@Tag(name = "商品管理接口", description = "商品管理相关接口")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Value("${app.upload.base-dir}")
    private String uploadBaseDir;

    /**
     * 获取商品列表（分页）
     */
    @GetMapping("/list")
    @Operation(summary = "获取商品列表")
    public Map<String, Object> getProductList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer shipperId,
            @RequestParam(required = false) Integer status) {

        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object> searchResult = productService.searchProducts(
                    keyword, categoryId, shipperId, status, page, size);

            result.put("success", true);
            result.put("message", "查询成功");
            result.putAll(searchResult);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据ID获取商品
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取商品")
    public Map<String, Object> getProductById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            Product product = productService.getById(id);
            if (product != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", product);
            } else {
                result.put("success", false);
                result.put("message", "商品不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 新增商品
     */
    @PostMapping("/add")
    @Operation(summary = "新增商品")
    public Map<String, Object> addProduct(@RequestBody Product product) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 检查商品编码是否重复
            if (productService.isProductCodeExists(product.getProductCode(), null)) {
                result.put("success", false);
                result.put("message", "商品编码已存在");
                return result;
            }

            // 检查条形码是否重复（如果有）
            if (product.getBarcode() != null && !product.getBarcode().trim().isEmpty()) {
                if (productService.isBarcodeExists(product.getBarcode(), null)) {
                    result.put("success", false);
                    result.put("message", "条形码已存在");
                    return result;
                }
            }

            boolean success = productService.addProduct(product);
            if (success) {
                result.put("success", true);
                result.put("message", "添加成功");
            } else {
                result.put("success", false);
                result.put("message", "添加失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 修改商品
     */
    @PutMapping("/update")
    @Operation(summary = "修改商品")
    public Map<String, Object> updateProduct(@RequestBody Product product) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 检查商品编码是否重复（排除自己）
            if (productService.isProductCodeExists(product.getProductCode(), product.getId())) {
                result.put("success", false);
                result.put("message", "商品编码已存在");
                return result;
            }

            // 检查条形码是否重复（如果有）
            if (product.getBarcode() != null && !product.getBarcode().trim().isEmpty()) {
                if (productService.isBarcodeExists(product.getBarcode(), product.getId())) {
                    result.put("success", false);
                    result.put("message", "条形码已存在");
                    return result;
                }
            }

            boolean success = productService.updateProduct(product);
            if (success) {
                result.put("success", true);
                result.put("message", "修改成功");
            } else {
                result.put("success", false);
                result.put("message", "修改失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修改失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除商品")
    public Map<String, Object> deleteProduct(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = productService.deleteProduct(id);
            if (success) {
                result.put("success", true);
                result.put("message", "删除成功");
            } else {
                result.put("success", false);
                result.put("message", "删除失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 启用商品
     */
    @PutMapping("/enable/{id}")
    @Operation(summary = "启用商品")
    public Map<String, Object> enableProduct(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = productService.enableProduct(id);
            if (success) {
                result.put("success", true);
                result.put("message", "启用成功");
            } else {
                result.put("success", false);
                result.put("message", "启用失败，商品不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "启用失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 停用商品
     */
    @PutMapping("/disable/{id}")
    @Operation(summary = "停用商品")
    public Map<String, Object> disableProduct(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = productService.disableProduct(id);
            if (success) {
                result.put("success", true);
                result.put("message", "停用成功");
            } else {
                result.put("success", false);
                result.put("message", "停用失败，商品不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "停用失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 搜索商品
     */
    @GetMapping("/search")
    @Operation(summary = "搜索商品")
    public Map<String, Object> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer shipperId,
            @RequestParam(required = false) Integer status) {

        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object> searchResult = productService.searchProducts(
                    keyword, categoryId, shipperId, status, 1, 100);

            result.put("success", true);
            result.put("message", "查询成功");
            result.putAll(searchResult);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取商品统计信息
     */
    @GetMapping("/stats")
    @Operation(summary = "获取商品统计信息")
    public Map<String, Object> getProductStats() {
        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object> stats = productService.getProductStats();

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", stats);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 检查商品编码是否存在
     */
    @GetMapping("/check-code")
    @Operation(summary = "检查商品编码是否存在")
    public Map<String, Object> checkProductCode(
            @RequestParam String productCode,
            @RequestParam(required = false) Integer excludeId) {

        Map<String, Object> result = new HashMap<>();

        try {
            boolean exists = productService.isProductCodeExists(productCode, excludeId);

            result.put("success", true);
            result.put("message", "检查成功");
            result.put("exists", exists);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "检查失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取所有启用的商品（用于下拉选择）
     */
    @GetMapping("/enabled")
    @Operation(summary = "获取所有启用的商品")
    public Map<String, Object> getEnabledProducts() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Product> productList = productService.lambdaQuery()
                    .eq(Product::getStatus, 1)
                    .orderByAsc(Product::getProductName)
                    .list();

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", productList);
            result.put("total", productList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    @PostMapping(value = "/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传商品图片")
    public Map<String, Object> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileUploadException("请选择要上传的图片");
        }
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new FileUploadException("仅支持上传图片文件");
        }

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = originalFilename.substring(dotIndex);
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
        Path productUploadDir = Paths.get(uploadBaseDir, "products");
        Path targetPath = productUploadDir.resolve(fileName).normalize();

        try {
            Files.createDirectories(productUploadDir);
            file.transferTo(targetPath);
        } catch (IOException e) {
            throw new FileUploadException("图片上传失败，请稍后重试");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "图片上传成功");
        result.put("data", "/uploads/products/" + fileName);
        return result;
    }
}
