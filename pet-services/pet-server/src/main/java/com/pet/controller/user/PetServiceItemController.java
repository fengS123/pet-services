package com.pet.controller.user;

import com.pet.constant.StatusConstant;
import com.pet.entity.PetServiceItem;
import com.pet.result.Result;
import com.pet.service.PetServiceItemService;
import com.pet.vo.PetServiceItemVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController("userDishController")
@RequestMapping("/user/dish")
@Slf4j
@Api(tags = "C端-服务项目浏览接口")
public class PetServiceItemController {
    @Autowired
    private PetServiceItemService dishService;
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 根据分类id查询服务项目
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询服务项目")
    public Result<List<PetServiceItemVO>> list(Long categoryId) {
        //查询redis中是否有缓存
        String key = "dish_" + categoryId;
        List<PetServiceItemVO> list = (List<PetServiceItemVO>) redisTemplate.opsForValue().get(key);

        if (list != null && list.size() > 0) {
            return Result.success(list);
        }

        //缓存中没有，查询数据库 并缓存到redis中
        PetServiceItem dish = new PetServiceItem();
        dish.setCategoryId(categoryId);
        dish.setStatus(StatusConstant.ENABLE);//查询起售中的服务项目

       list = dishService.listWithFlavor(dish);

       //缓存到redis中
       redisTemplate.opsForValue().set(key, list);

        return Result.success(list);
    }

}
