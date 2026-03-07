package com.sky.controller.admin;

import com.sky.dto.CategoryDTO;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import com.sky.vo.CategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/category")
@Tag(name = "商品分类管理接口")
public class AdminCategoryController {

    @Autowired
    private CategoryService categoryService;

    @PostMapping
    @Operation(summary = "添加分类")
    public Result<Void> add(@RequestBody @Validated CategoryDTO categoryDTO) {
        return categoryService.addCategory(categoryDTO);
    }

    @PutMapping
    @Operation(summary = "更新分类")
    public Result<Void> update(@RequestBody @Validated CategoryDTO categoryDTO) {
        return categoryService.updateCategory(categoryDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类")
    public Result<Void> delete(@PathVariable Long id) {
        return categoryService.deleteCategory(id);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询分类")
    public Result<CategoryVO> getById(@PathVariable Long id) {
        return categoryService.getCategoryById(id);
    }

    @GetMapping("/list")
    @Operation(summary = "根据商家ID查询分类列表")
    public Result<List<CategoryVO>> listByMerchantId(@RequestParam Long merchantId) {
        return categoryService.listByMerchantId(merchantId);
    }

    @PutMapping("/status/{id}")
    @Operation(summary = "启用/禁用分类")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return categoryService.updateStatus(id, status);
    }
}
