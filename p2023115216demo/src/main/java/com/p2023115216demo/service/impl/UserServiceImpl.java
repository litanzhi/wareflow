package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.User;
import com.p2023115216demo.mapper.UserMapper;
import com.p2023115216demo.service.UserService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    // ==================== 修改一：添加密码加密验证（暂时使用明文，实际项目应该用BCryptPasswordEncoder） ====================
    /**
     * 用户登录 - 修改为从数据库验证
     */
    @Override
    public User login(String username, String password) {
        // 创建查询条件
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        // 注意：这里应该使用加密密码验证，暂时用明文
        queryWrapper.eq("password", password);

        // 查询用户
        User user = this.getOne(queryWrapper);

        if (user != null && user.getStatus() == 1) {
            // 更新最后登录时间
            user.setLastLoginTime(new Date());
            this.updateById(user);
            return user;
        }

        return null;
    }

    // ==================== 修改二：注册时检查用户名是否已存在 ====================
    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());
        User existingUser = this.getOne(queryWrapper);

        if (existingUser != null) {
            // 用户名已存在
            return false;
        }

        // 设置默认值
        user.setStatus(1);  // 默认启用
        if (user.getRole() == null) {
            user.setRole("user");  // 默认角色
        }

        // 保存用户
        return this.save(user);
    }

    @Override
    public User getUserByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<User> getActiveUsers() {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.orderByDesc("create_time");
        return this.list(queryWrapper);
    }

    @Override
    public boolean disableUser(Integer id) {
        User user = this.getById(id);
        if (user != null) {
            user.setStatus(0);
            return this.updateById(user);
        }
        return false;
    }

    @Override
    public boolean enableUser(Integer id) {
        User user = this.getById(id);
        if (user != null) {
            user.setStatus(1);
            return this.updateById(user);
        }
        return false;
    }
}