package com.sky.controller.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CategoryDTO;
import com.sky.entity.Category;
import com.sky.exception.BaseException;
import com.sky.mapper.CategoryMapper;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import com.sky.vo.CategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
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

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/merchant/category")
@Tag(name = "Merchant Category API")
public class MerchantCategoryController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryMapper categoryMapper;

    @GetMapping("/list")
    @Operation(summary = "List merchant categories")
    public Result<List<CategoryVO>> list() {
        Long merchantId = BaseContext.getCurrentId();
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getMerchantId, merchantId)
                .eq(Category::getIsDeleted, 0)
                .orderByAsc(Category::getSort)
                .orderByAsc(Category::getId));

        List<CategoryVO> categoryVOList = categories.stream().map(category -> {
            CategoryVO vo = new CategoryVO();
            BeanUtils.copyProperties(category, vo);
            return vo;
        }).collect(Collectors.toList());

        return Result.success(categoryVOList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get merchant category detail")
    public Result<CategoryVO> getById(@PathVariable Long id) {
        return Result.success(requireOwnedCategory(BaseContext.getCurrentId(), id));
    }

    @PostMapping
    @Operation(summary = "Create merchant category")
    public Result<Void> add(@RequestBody @Validated CategoryDTO categoryDTO) {
        categoryDTO.setMerchantId(BaseContext.getCurrentId());
        return categoryService.addCategory(categoryDTO);
    }

    @PutMapping
    @Operation(summary = "Update merchant category")
    public Result<Void> update(@RequestBody @Validated CategoryDTO categoryDTO) {
        Long merchantId = BaseContext.getCurrentId();
        requireOwnedCategory(merchantId, categoryDTO.getId());
        categoryDTO.setMerchantId(merchantId);
        return categoryService.updateCategory(categoryDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete merchant category")
    public Result<Void> delete(@PathVariable Long id) {
        requireOwnedCategory(BaseContext.getCurrentId(), id);
        return categoryService.deleteCategory(id);
    }

    @PutMapping("/status/{id}")
    @Operation(summary = "Update merchant category status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        requireOwnedCategory(BaseContext.getCurrentId(), id);
        return categoryService.updateStatus(id, status);
    }

    private CategoryVO requireOwnedCategory(Long merchantId, Long categoryId) {
        Result<CategoryVO> result = categoryService.getCategoryById(categoryId);
        CategoryVO category = result == null ? null : result.getData();
        if (result == null
                || !Integer.valueOf(200).equals(result.getCode())
                || category == null
                || category.getMerchantId() == null
                || !category.getMerchantId().equals(merchantId)) {
            throw new BaseException(MessageConstant.CATEGORY_NOT_FOUND);
        }
        return category;
    }
}
