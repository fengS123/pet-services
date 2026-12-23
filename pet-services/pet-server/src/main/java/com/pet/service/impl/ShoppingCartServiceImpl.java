package com.pet.service.impl;

import com.pet.context.BaseContext;
import com.pet.dto.ShoppingCartDTO;
import com.pet.entity.PetServiceItem;
import com.pet.entity.PetCarePackage;
import com.pet.entity.ShoppingCart;
import com.pet.mapper.PetServiceItemMapper;
import com.pet.mapper.PetCarePackageItemMapper;
import com.pet.mapper.PetCarePackageMapper;
import com.pet.mapper.ShoppingCartMapper;
import com.pet.service.ShoppingCartService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private PetServiceItemMapper dishMapper;
    @Autowired
    private PetCarePackageMapper setmealMapper;

    @Override
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        //属性拷贝
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        Long userId = BaseContext.getCurrentId();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        //判断商品是否存在购物车中
        if (list != null && list.size() > 0) {
            ShoppingCart cart = list.get(0);
            cart.setNumber(cart.getNumber() + 1);
            shoppingCartMapper.updateNumberById(cart);
        }else {
            Long dishId = shoppingCartDTO.getDishId();
            Long setmealId = shoppingCartDTO.getSetmealId();
            if (dishId != null) {
                PetServiceItem dish = dishMapper.getById(dishId);
                shoppingCart.setDishId(dishId);
                shoppingCart.setName(dish.getName());
                shoppingCart.setImage(dish.getImage());
                shoppingCart.setAmount(dish.getPrice());
            } else if (setmealId != null) {
                PetCarePackage setmeal = setmealMapper.getById(setmealId);
                shoppingCart.setSetmealId(setmealId);
                shoppingCart.setName(setmeal.getName());
                shoppingCart.setImage(setmeal.getImage());
                shoppingCart.setAmount(setmeal.getPrice());
            }
            shoppingCart.setNumber(1);
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartMapper.insert(shoppingCart);
        }


    }
//查询购物车商品列表
    @Override
    public List<ShoppingCart> showShoppingCartList() {
//        为什么要查询购物车商品列表？因为要根据用户id查询购物车商品列表
        Long currentId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = ShoppingCart.builder()
                        .userId(currentId)
                        .build();
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        return list;
    }
    @Override
    public void clean() {
        Long currentId = BaseContext.getCurrentId();
        //为什么要根据用户id清空购物车 ？因为要根据用户id删除购物车商品
        shoppingCartMapper.deleteByUserId(currentId);
    }
//减少购物车商品数量
    @Override
    public void updateNumberById(ShoppingCartDTO shoppingCartDTO) {
        //属性拷贝 为什么要拷贝？因为要根据服务项目id或套餐id查询购物车商品，而id是DTO中的属性
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        Long userId = BaseContext.getCurrentId();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        //判断商品是否存在购物车中
        if (list != null && list.size() > 0) {
            //判断数量是否小于等于0
            ShoppingCart cart = list.get(0);
            int number = cart.getNumber() - 1;
            if (number <= 0) {
                //为什么要删除购物车商品？因为数量小于等于0，说明用户要删除购物车商品，而不是减少数量
                shoppingCartMapper.deleteById(cart.getId());
            } else {
                //更新购物车商品金额
                cart.setNumber(number);
                shoppingCartMapper.updateNumberById(cart);
            }
        }
    }
}