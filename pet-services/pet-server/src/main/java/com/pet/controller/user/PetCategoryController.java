package com.pet.controller.user;

import com.pet.entity.PetCategory;
import com.pet.result.Result;
import com.pet.service.PetCategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController("userCategoryController")
@RequestMapping("/user/category")
@Api(tags = "C端-分类接口")
public class PetCategoryController {

    @Autowired
    private PetCategoryService categoryService;

    /**
     * 查询分类
     * @param type
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("查询分类")
    public Result<List<PetCategory>> list(Integer type) {
        List<PetCategory> list = categoryService.list(type);
        return Result.success(list);
    }
}
