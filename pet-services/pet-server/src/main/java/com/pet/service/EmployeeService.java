package com.pet.service;

import com.pet.dto.EmployeeDTO;
import com.pet.dto.EmployeeLoginDTO;
import com.pet.dto.EmployeePageQueryDTO;
import com.pet.entity.Employee;
import com.pet.result.PageResult;

public interface EmployeeService {

    /**
     * 员工登录
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);


    /**
     * 新增员工
     * @param employeeDTO
     */
    void save(EmployeeDTO employeeDTO);

    /**
     * 分页查询
     *
     * @param employeePageQueryDTO
     * @return
     */
    PageResult page(EmployeePageQueryDTO employeePageQueryDTO);

    /**
     * 更新状态的方法
     * @param status 要更新的状态值
     * @param id 需要更新状态的记录ID
     */
    void updateStatus(Integer status, Long id);

    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    Employee getById(Long id);

    /**
     * 更新员工信息
     * @param employee
     */
    void update(EmployeeDTO employee);
}
