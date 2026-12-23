package com.pet.controller.admin;

import com.pet.constant.StatusConstant;
import com.pet.dto.PetServiceItemDTO;
import com.pet.dto.PetServiceItemPageQueryDTO;
import com.pet.entity.PetServiceItem;
import com.pet.result.PageResult;
import com.pet.result.Result;
import com.pet.service.PetServiceItemService;
import com.pet.vo.PetServiceItemVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/admin/dish")
@Api(tags = "服务项目相关接口")
@Slf4j
public class PetServiceItemController {

    @Autowired
    private PetServiceItemService dishService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
    * 新增服务项目和服务项目口味
    * */
       @PostMapping
    @ApiOperation("新增服务项目和服务项目口味")
    public Result<String> save(@RequestBody PetServiceItemDTO dishDTO) {
        log.info("新增服务项目和服务项目口味：{}", dishDTO);
        dishService.saveWithFlavoring(dishDTO);

        String key = "dish_" + dishDTO.getCategoryId();
        redisTemplate.delete(key);
        return Result.success();
    }

    /**
    * 服务项目分页查询
    * */
    @GetMapping("/page")
    @ApiOperation("服务项目分页查询")
    public Result<PageResult> page(PetServiceItemPageQueryDTO queryDTO) {
        log.info("分页查询服务项目：{}", queryDTO);
        PageResult pageResult = dishService.page(queryDTO);
        return Result.success(pageResult);
    }

    /**
    * 服务项目批量删除
    * */
    @DeleteMapping
    @ApiOperation("服务项目批量删除")
    public Result<String> delete(@RequestParam List<Long> ids) {
        log.info("删除服务项目：{}", ids);
        dishService.delete(ids);

        //清除缓存中的服务项目列表
        Set key=redisTemplate.keys("dish_*");
        redisTemplate.delete(key);
        return Result.success();
    }



    /**
     *
     * 查询服务项目和服务项目口味
    * */
    @GetMapping("/{id}")
    @ApiOperation("根据服务项目id查询服务项目和服务项目口味")
    public Result<PetServiceItemVO> getById(@PathVariable Long id) {
        log.info("根据服务项目id查询服务项目和服务项目口味：{}", id);
        PetServiceItemVO dishVO = dishService.getByIdWithFlavor(id);
        return Result.success(dishVO);
    }


    /**
     * 修改服务项目和服务项目口味
     * @param dishDTO
    * */
    @PutMapping
    @ApiOperation("修改服务项目和服务项目口味")
    public Result<String> update(@RequestBody PetServiceItemDTO dishDTO) {
        log.info("修改服务项目和服务项目口味：{}", dishDTO);
        dishService.updateWithFlavoring(dishDTO);
        //清除缓存中的服务项目列表
        Set key=redisTemplate.keys("dish_*");
        redisTemplate.delete(key);
        return Result.success();
    }

    /**
     * 服务项目起售停售
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation("服务项目起售停售")
    public Result<String> startOrStop(@PathVariable Integer status, Long id) {
        dishService.startOrStop(status, id);
        //清除缓存中的服务项目列表
        Set key=redisTemplate.keys("dish_*");
        redisTemplate.delete(key);
        return Result.success();
    }

    /**
     * 根据分类id查询服务项目
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询服务项目")
    public Result<List<PetServiceItemVO>> list(Long categoryId) {
        PetServiceItem dish = PetServiceItem.builder()
                .categoryId(categoryId)
                .build();
        List<PetServiceItemVO> list = dishService.listWithFlavor(dish);
        return Result.success(list);
    }
}