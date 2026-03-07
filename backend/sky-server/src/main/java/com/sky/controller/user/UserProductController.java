package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.ProductService;
import com.sky.vo.ProductListVO;
import com.sky.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user/product")
@Tag(name = "商品接口")
public class UserProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询商品详情")
    public Result<ProductVO> getById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @GetMapping("/list")
    @Operation(summary = "根据分类ID查询商品列表")
    public Result<List<ProductListVO>> listByCategoryId(@RequestParam Long categoryId) {
        return productService.listByCategoryId(categoryId);
    }

    @GetMapping("/recommend")
    @Operation(summary = "查询推荐商品")
    public Result<List<ProductListVO>> listRecommend(@RequestParam(defaultValue = "6") Integer limit) {
        return productService.listRecommend(limit);
    }

    @GetMapping("/new")
    @Operation(summary = "查询新品")
    public Result<List<ProductListVO>> listNew(@RequestParam(defaultValue = "6") Integer limit) {
        return productService.listNew(limit);
    }

    @GetMapping("/hot")
    @Operation(summary = "查询热销商品")
    public Result<List<ProductListVO>> listHot(@RequestParam(defaultValue = "6") Integer limit) {
        return productService.listHot(limit);
    }
}
