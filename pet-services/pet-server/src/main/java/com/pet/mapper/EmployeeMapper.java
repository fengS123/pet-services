package com.pet.mapper;

import com.github.pagehelper.Page;
import com.pet.annotaion.AoutFill;
import com.pet.dto.EmployeePageQueryDTO;
import com.pet.entity.Employee;
import com.pet.enumeration.OperationType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface EmployeeMapper {

    /**
     * 根据用户名查询员工
     *
     * @param username
     * @return
     */
    @Select("select * from employee where username = #{username}")
    Employee getByUsername(String username);


    /**
     * 新增员工 Employee 实体类里面的字段
     *
     * @param employee
     */
    @Insert("insert into employee (username,password,name,sex,phone,id_number,status,create_time,update_time," +
            "create_user,update_user) values (#{username},#{password},#{name},#{sex},#{phone},#{idNumber},#{status}," +
            "#{createTime},#{updateTime},#{createUser},#{updateUser})")
    @AoutFill(value = OperationType.INSERT)
    void insert(Employee employee);

    /**
     * 分页查询员工
     *
     * @param employeePageQueryDTO
     * @return
     */
    Page<Employee> pageQuery(EmployeePageQueryDTO employeePageQueryDTO);


    /**
     * 更新员工状态的方法
     * 该方法用于修改系统中员工的状态信息
     * @param employee 需要更新状态的员工对象
     */
    @AoutFill(value = OperationType.UPDATE)
    void updateStatus(Employee employee);

    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    @Select("select * from employee where id = #{id}")
    Employee getId(Long id);
}
