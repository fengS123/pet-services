package com.pet.mapper;

import com.pet.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface UserMapper {
    /*
    * 根据openid查询用户
    * */
    @Select("select * from user where openid = #{openid}")
    User getUserByOpenid(String openid);

    /*
    * 根据id查询用户
    * */
    @Select("select * from user where id = #{id}")
    User getById(Long id);

    /*
    * 新增用户
    * */
    void insert(User user);

    /*
    * 更新用户头像昵称（user.name / user.avatar）
    * */
    void updateProfile(User user);

    /**
     * 根据动态条件统计用户数量（用于数据统计/工作台）
     */
    Integer countByMap(Map map);
}
