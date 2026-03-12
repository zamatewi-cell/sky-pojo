package com.sky.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sky.dto.ProductDTO;
import com.sky.entity.Merchant;
import com.sky.entity.Product;
import com.sky.mapper.MerchantMapper;
import com.sky.mapper.ProductMapper;
import com.sky.result.Result;
import com.sky.service.ProductService;
import com.sky.vo.PageResultVO;
import com.sky.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/product")
@Tag(name = "Admin Product API")
public class AdminProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @PostMapping
    @Operation(summary = "Create product")
    public Result<Void> add(@RequestBody @Validated ProductDTO productDTO) {
        return productService.addProduct(productDTO);
    }

    @PutMapping
    @Operation(summary = "Update product")
    public Result<Void> update(@RequestBody @Validated ProductDTO productDTO) {
        return productService.updateProduct(productDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product")
    public Result<Void> delete(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product detail")
    public Result<ProductVO> getById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @GetMapping("/list")
    @Operation(summary = "List products")
    public Result<PageResultVO<ProductVO>> list(
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long pageSize
    ) {
        long safePage = page == null || page < 1 ? 1 : page;
        long safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getIsDeleted, 0)
                .eq(merchantId != null, Product::getMerchantId, merchantId)
                .orderByDesc(Product::getId);

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Product::getName, keyword.trim());
        }

        Page<Product> productPage = productMapper.selectPage(new Page<>(safePage, safePageSize), wrapper);
        Map<Long, String> merchantNameMap = resolveMerchantNames(productPage.getRecords());
        List<ProductVO> list = productPage.getRecords().stream()
                .map(product -> toProductVO(product, merchantNameMap))
                .toList();

        return Result.success(new PageResultVO<>(list, productPage.getTotal(), safePage, safePageSize));
    }

    @PutMapping("/status/{id}")
    @Operation(summary = "Update product status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return productService.updateStatus(id, status);
    }

    @PutMapping("/recommend/{id}")
    @Operation(summary = "Update product recommend flag")
    public Result<Void> updateRecommend(@PathVariable Long id, @RequestParam Integer isRecommend) {
        return productService.updateRecommend(id, isRecommend);
    }

    @PutMapping("/new/{id}")
    @Operation(summary = "Update product new flag")
    public Result<Void> updateNew(@PathVariable Long id, @RequestParam Integer isNew) {
        return productService.updateNew(id, isNew);
    }

    @PutMapping("/hot/{id}")
    @Operation(summary = "Update product hot flag")
    public Result<Void> updateHot(@PathVariable Long id, @RequestParam Integer isHot) {
        return productService.updateHot(id, isHot);
    }

    private Map<Long, String> resolveMerchantNames(List<Product> products) {
        List<Long> merchantIds = products.stream()
                .map(Product::getMerchantId)
                .filter(id -> id != null)
                .distinct()
                .toList();

        if (merchantIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return merchantMapper.selectBatchIds(merchantIds).stream()
                .collect(Collectors.toMap(Merchant::getId, Merchant::getName, (left, right) -> left));
    }

    private ProductVO toProductVO(Product product, Map<Long, String> merchantNameMap) {
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(product, vo);
        vo.setMerchantName(merchantNameMap.get(product.getMerchantId()));
        return vo;
    }
}
