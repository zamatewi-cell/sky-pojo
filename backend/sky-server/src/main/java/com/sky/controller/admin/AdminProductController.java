package com.sky.controller.admin;

import com.sky.dto.ProductDTO;
import com.sky.result.Result;
import com.sky.service.ProductService;
import com.sky.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/product")
@Tag(name = "商品管理接口")
public class AdminProductController {

    @Autowired
    private ProductService productService;

    @PostMapping
    @Operation(summary = "添加商品")
    public Result<Void> add(@RequestBody @Validated ProductDTO productDTO) {
        return productService.addProduct(productDTO);
    }

    @PutMapping
    @Operation(summary = "更新商品")
    public Result<Void> update(@RequestBody @Validated ProductDTO productDTO) {
        return productService.updateProduct(productDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品")
    public Result<Void> delete(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品")
    public Result<ProductVO> getById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @GetMapping("/list")
    @Operation(summary = "根据商家ID查询商品列表")
    public Result<List<ProductVO>> listByMerchantId(@RequestParam Long merchantId) {
        return productService.listByMerchantId(merchantId);
    }

    @PutMapping("/status/{id}")
    @Operation(summary = "上架/下架商品")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return productService.updateStatus(id, status);
    }

    @PutMapping("/recommend/{id}")
    @Operation(summary = "设置/取消推荐")
    public Result<Void> updateRecommend(@PathVariable Long id, @RequestParam Integer isRecommend) {
        return productService.updateRecommend(id, isRecommend);
    }

    @PutMapping("/new/{id}")
    @Operation(summary = "设置/取消新品")
    public Result<Void> updateNew(@PathVariable Long id, @RequestParam Integer isNew) {
        return productService.updateNew(id, isNew);
    }

    @PutMapping("/hot/{id}")
    @Operation(summary = "设置/取消热销")
    public Result<Void> updateHot(@PathVariable Long id, @RequestParam Integer isHot) {
        return productService.updateHot(id, isHot);
    }
}
