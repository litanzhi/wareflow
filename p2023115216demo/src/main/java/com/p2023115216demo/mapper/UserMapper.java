package com.p2023115216demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.p2023115216demo.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 * 继承MyBatis-Plus的BaseMapper，就自动有了基本的增删改查方法
 */
@Mapper  // 告诉Spring这是一个Mapper
public interface UserMapper extends BaseMapper<User> {
    // 这里不需要写任何方法，BaseMapper已经提供了基本的CRUD方法

    // 如果需要复杂的查询，可以在这里添加自定义的方法
    // 例如：按用户名查询用户
    // User selectByUsername(String username);
}