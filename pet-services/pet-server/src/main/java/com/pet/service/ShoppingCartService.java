package com.pet.service;

import com.pet.dto.ShoppingCartDTO;
import com.pet.entity.ShoppingCart;

import java.util.List;

public interface ShoppingCartService {

    void addShoppingCart(ShoppingCartDTO shoppingCartDTO);

    List<ShoppingCart> showShoppingCartList();

    void clean();

    void updateNumberById(ShoppingCartDTO shoppingCartDTO);
}
