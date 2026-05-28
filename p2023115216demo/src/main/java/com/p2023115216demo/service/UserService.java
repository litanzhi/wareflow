package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.User;

import java.util.List;

/**
 * 用户服务接口
 * 继承MyBatis-Plus的IService，获得基础服务方法
 */
public interface UserService extends IService<User> {

    // 可以在这里定义业务方法

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回用户信息，失败返回null
     */
    User login(String username, String password);

    /**
     * 注册新用户
     * @param user 用户信息
     * @return 是否成功
     */
    boolean register(User user);

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUsername(String username);

    /**
     * 获取所有启用的用户
     * @return 用户列表
     */
    List<User> getActiveUsers();

    /**
     * 禁用用户
     * @param id 用户ID
     * @return 是否成功
     */
    boolean disableUser(Integer id);

    /**
     * 启用用户
     * @param id 用户ID
     * @return 是否成功
     */
    boolean enableUser(Integer id);
}