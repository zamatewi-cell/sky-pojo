package com.sky.controller.merchant;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.ProductDTO;
import com.sky.exception.BaseException;
import com.sky.result.Result;
import com.sky.service.ProductService;
import com.sky.vo.PageResultVO;
import com.sky.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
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
import java.util.Locale;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/merchant/product")
@Tag(name = "Merchant Product API")
public class MerchantProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    @Operation(summary = "List merchant products")
    public Result<PageResultVO<ProductVO>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long pageSize
    ) {
        Long merchantId = BaseContext.getCurrentId();
        Result<List<ProductVO>> serviceResult = productService.listByMerchantId(merchantId);
        if (!Integer.valueOf(200).equals(serviceResult.getCode())) {
            return Result.error(serviceResult.getMessage());
        }

        List<ProductVO> products = serviceResult.getData() == null ? Collections.emptyList() : serviceResult.getData();
        String normalizedKeyword = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);

        List<ProductVO> filteredProducts = products.stream()
                .filter(product -> categoryId == null || categoryId.equals(product.getCategoryId()))
                .filter(product -> normalizedKeyword.isEmpty()
                        || (product.getName() != null && product.getName().toLowerCase(Locale.ROOT).contains(normalizedKeyword)))
                .collect(Collectors.toList());

        long safePage = page == null || page < 1 ? 1 : page;
        long safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        int fromIndex = (int) Math.min((safePage - 1) * safePageSize, filteredProducts.size());
        int toIndex = (int) Math.min(fromIndex + safePageSize, filteredProducts.size());

        return Result.success(new PageResultVO<>(
                filteredProducts.subList(fromIndex, toIndex),
                (long) filteredProducts.size(),
                safePage,
                safePageSize
        ));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get merchant product detail")
    public Result<ProductVO> getById(@PathVariable Long id) {
        return Result.success(requireOwnedProduct(BaseContext.getCurrentId(), id));
    }

    @PostMapping
    @Operation(summary = "Create merchant product")
    public Result<Void> add(@RequestBody @Validated ProductDTO productDTO) {
        productDTO.setMerchantId(BaseContext.getCurrentId());
        return productService.addProduct(productDTO);
    }

    @PutMapping
    @Operation(summary = "Update merchant product")
    public Result<Void> update(@RequestBody @Validated ProductDTO productDTO) {
        Long merchantId = BaseContext.getCurrentId();
        requireOwnedProduct(merchantId, productDTO.getId());
        productDTO.setMerchantId(merchantId);
        return productService.updateProduct(productDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete merchant product")
    public Result<Void> delete(@PathVariable Long id) {
        requireOwnedProduct(BaseContext.getCurrentId(), id);
        return productService.deleteProduct(id);
    }

    @PutMapping("/status/{id}")
    @Operation(summary = "Update merchant product status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        requireOwnedProduct(BaseContext.getCurrentId(), id);
        return productService.updateStatus(id, status);
    }

    @PutMapping("/recommend/{id}")
    @Operation(summary = "Update merchant product recommend flag")
    public Result<Void> updateRecommend(@PathVariable Long id, @RequestParam Integer isRecommend) {
        requireOwnedProduct(BaseContext.getCurrentId(), id);
        return productService.updateRecommend(id, isRecommend);
    }

    private ProductVO requireOwnedProduct(Long merchantId, Long productId) {
        Result<ProductVO> result = productService.getProductById(productId);
        ProductVO product = result == null ? null : result.getData();
        if (result == null
                || !Integer.valueOf(200).equals(result.getCode())
                || product == null
                || product.getMerchantId() == null
                || !product.getMerchantId().equals(merchantId)) {
            throw new BaseException(MessageConstant.PRODUCT_NOT_FOUND);
        }
        return product;
    }
}
