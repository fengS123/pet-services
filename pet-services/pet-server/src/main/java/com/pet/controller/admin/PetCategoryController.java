package com.pet.controller.admin;

import com.pet.dto.PetCategoryDTO;
import com.pet.dto.PetCategoryPageQueryDTO;
import com.pet.entity.PetCategory;
import com.pet.result.PageResult;
import com.pet.result.Result;
import com.pet.service.PetCategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Set;

/**
 * 分类管理
 */
@RestController
@RequestMapping("/admin/category")
@Api(tags = "分类相关接口")
@Slf4j
public class PetCategoryController {

    @Autowired
    private PetCategoryService categoryService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 新增分类
     * @param categoryDTO
     * @return
     */
    @PostMapping
    @ApiOperation("新增分类")
    public Result<String> save(@RequestBody PetCategoryDTO categoryDTO){
        log.info("新增分类：{}", categoryDTO);
        categoryService.save(categoryDTO);
        cleanSidebarCaches();
        return Result.success();
    }

    /**
     * 分类分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation("分类分页查询")
    public Result<PageResult> page(PetCategoryPageQueryDTO categoryPageQueryDTO){
        log.info("分页查询：{}", categoryPageQueryDTO);
        PageResult pageResult = categoryService.pageQuery(categoryPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 删除分类
     * @param id
     * @return
     */
    @DeleteMapping
    @ApiOperation("删除分类")
    public Result<String> deleteById(Long id){
        log.info("删除分类：{}", id);
        categoryService.deleteById(id);
        cleanSidebarCaches();
        return Result.success();
    }

    /**
     * 修改分类
     * @param categoryDTO
     * @return
     */
    @PutMapping
    @ApiOperation("修改分类")
    public Result<String> update(@RequestBody PetCategoryDTO categoryDTO){
        categoryService.update(categoryDTO);
        cleanSidebarCaches();
        return Result.success();
    }

    /**
     * 启用、禁用分类
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation("启用禁用分类")
    public Result<String> startOrStop(@PathVariable("status") Integer status, Long id){
        categoryService.startOrStop(status,id);
        cleanSidebarCaches();
        return Result.success();
    }

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据类型查询分类")
    public Result<List<PetCategory>> list(Integer type){
        List<PetCategory> list = categoryService.list(type);
        return Result.success(list);
    }

    /**
     * 分类名称、排序、状态或归属变化后，清掉首页侧边栏服务项目/套餐的旧缓存。
     * 参考项目的 dish_* 缓存里带有 categoryName，分类改了而只刷新页面时仍可能读到旧名称。
     */
    private void cleanSidebarCaches() {
        cleanCachePattern("dish_*");
        cleanCachePattern("setmealCache*");
    }

    private void cleanCachePattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
