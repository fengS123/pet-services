package com.pet.controller.user;

import com.pet.constant.StatusConstant;
import com.pet.entity.PetCarePackage;
import com.pet.result.Result;
import com.pet.service.PetCarePackageService;
import com.pet.vo.PetServiceItemBriefVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("userSetmealController")
@RequestMapping("/user/setmeal")
@Api(tags = "C端-套餐浏览接口")
public class PetCarePackageController {
    @Autowired
    private PetCarePackageService setmealService;

    /**
     * 条件查询
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询套餐")
    @Cacheable(cacheNames = "setmealCache", key = "#categoryId")
    public Result<List<PetCarePackage>> list(Long categoryId) {
        PetCarePackage setmeal = new PetCarePackage();
        setmeal.setCategoryId(categoryId);
        setmeal.setStatus(StatusConstant.ENABLE);

        List<PetCarePackage> list = setmealService.list(setmeal);
        return Result.success(list);
    }

    /**
     * 根据套餐id查询包含的服务项目列表
     *
     * @param id
     * @return
     */
    @GetMapping("/dish/{id}")
    @ApiOperation("根据套餐id查询包含的服务项目列表")
    public Result<List<PetServiceItemBriefVO>> dishList(@PathVariable("id") Long id) {
        List<PetServiceItemBriefVO> list = setmealService.getDishItemById(id);
        return Result.success(list);
    }
}
