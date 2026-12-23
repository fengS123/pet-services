package com.pet.service.impl;

import com.fasterxml.jackson.databind.util.BeanUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.pet.constant.MessageConstant;
import com.pet.constant.PasswordConstant;
import com.pet.constant.StatusConstant;
import com.pet.context.BaseContext;
import com.pet.dto.EmployeeDTO;
import com.pet.dto.EmployeeLoginDTO;
import com.pet.dto.EmployeePageQueryDTO;
import com.pet.entity.Employee;
import com.pet.exception.AccountLockedException;
import com.pet.exception.AccountNotFoundException;
import com.pet.exception.PasswordErrorException;
import com.pet.mapper.EmployeeMapper;
import com.pet.result.PageResult;
import com.pet.service.EmployeeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();
        //输出密码
        System.out.println(password);
        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        //将前端传过来的密码进行加密
        password =DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }

    @Override
    public void save(EmployeeDTO employeeDTO) {
        //1、将DTO对象转换为实体对象
        Employee employee = new Employee();
        //对象数据拷贝
        BeanUtils.copyProperties(employeeDTO, employee);
        //设置账号状态
        employee.setStatus(StatusConstant.ENABLE);
        //设置密码 （默认密码123456）
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));
        //设置创建时间

        employee.setCreateTime(LocalDateTime.now());
        //设置更新时间
        employee.setUpdateTime(LocalDateTime.now());
        //设置创建人
        employee.setCreateUser(BaseContext.getCurrentId());
        //设置更新人
        employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.insert(employee);
    }

    /**
    * 分页查询员工列表
    * @param employeePageQueryDTO
    * @return
    * */
    @Override
    public PageResult page(EmployeePageQueryDTO employeePageQueryDTO) {
        //1、分页查询
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());
        //2、查询结果
        Page<Employee> page =  employeeMapper.pageQuery(employeePageQueryDTO);
        //3、封装结果
        long total = page.getTotal();
        List<Employee> employees = page.getResult();
        return new PageResult(total, employees);
    }
    /**
    * 启用和禁用员工账号
    * @param status
    * @param id
    * */

    @Override    // 重写父类方法的注解，表明此方法是对父类中方法的实现
    public void updateStatus(Integer status, Long id) {    // 定义一个公共方法，用于更新状态，接收一个整数状态和一个长整型ID作为参数

       Employee employee = Employee.builder()
                .id(id)
                .status(status)
                .updateTime(LocalDateTime.now())
                .build();
        employeeMapper.updateStatus(employee);
    }

    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    @Override
    public Employee getById(Long id) {
        Employee employee=employeeMapper.getId(id);
        employee.setPassword("****");
        return employee;
    }

    @Override
    public void update(EmployeeDTO employeeDTO) {
        //1、将DTO对象转换为实体对象
        Employee employee = new Employee();
        //对象数据拷贝 copyProperties 方法，将DTO对象的属性值复制到实体对象中
        BeanUtils.copyProperties(employeeDTO, employee);
        //设置更新时间
        employee.setUpdateTime(LocalDateTime.now());
        //设置更新人
        employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.updateStatus(employee);
    }






}
