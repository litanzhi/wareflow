package com.p2023115216demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.p2023115216demo.entity.User;
import com.p2023115216demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理接口", description = "用户管理相关接口")
public class UserController {

    @Autowired
    private UserService userService;

    // ==================== 修改一：登录接口 - 添加更多用户信息返回 ====================
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        Map<String, Object> result = new HashMap<>();

        if (username == null || password == null) {
            result.put("success", false);
            result.put("message", "用户名和密码不能为空");
            return result;
        }

        User user = userService.login(username, password);
        if (user != null) {
            result.put("success", true);
            result.put("message", "登录成功");

            // 返回完整的用户信息（不返回密码）
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("realName", user.getRealName());
            userInfo.put("role", user.getRole());
            userInfo.put("phone", user.getPhone());
            userInfo.put("email", user.getEmail());
            userInfo.put("status", user.getStatus());
            userInfo.put("lastLoginTime", user.getLastLoginTime());
            userInfo.put("createTime", user.getCreateTime());

            result.put("data", userInfo);
        } else {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
        }

        return result;
    }

    // ==================== 修改二：添加退出登录接口 ====================
    @PostMapping("/logout")
    @Operation(summary = "用户退出登录")
    public Map<String, Object> logout(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "退出成功");
        return result;
    }

    // ==================== 修改三：获取当前登录用户信息 ====================
    @GetMapping("/current")
    @Operation(summary = "获取当前用户信息")
    public Map<String, Object> getCurrentUser(@RequestParam(required = false) String username) {
        Map<String, Object> result = new HashMap<>();

        if (username != null) {
            User user = userService.getUserByUsername(username);
            if (user != null) {
                result.put("success", true);
                result.put("data", user);
                result.put("message", "获取成功");
            } else {
                result.put("success", false);
                result.put("message", "用户不存在");
            }
        } else {
            result.put("success", false);
            result.put("message", "用户名不能为空");
        }

        return result;
    }

    // 保持原有的其他方法不变...
    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();

        boolean success = userService.register(user);
        if (success) {
            result.put("success", true);
            result.put("message", "注册成功");
        } else {
            result.put("success", false);
            result.put("message", "注册失败，用户名可能已存在");
        }

        return result;
    }

    @GetMapping("/list")
    @Operation(summary = "获取用户列表")
    public Map<String, Object> getAllUsers() {
        Map<String, Object> result = new HashMap<>();
        List<User> userList = userService.list();
        result.put("success", true);
        result.put("message", "查询成功");
        result.put("data", userList);
        result.put("total", userList.size());
        return result;
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取用户")
    public Map<String, Object> getUserById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        User user = userService.getById(id);
        if (user != null) {
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", user);
        } else {
            result.put("success", false);
            result.put("message", "用户不存在");
        }
        return result;
    }

    @PostMapping("/add")
    @Operation(summary = "添加用户")
    public Map<String, Object> addUser(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        boolean success = userService.save(user);
        if (success) {
            result.put("success", true);
            result.put("message", "添加成功");
        } else {
            result.put("success", false);
            result.put("message", "添加失败");
        }
        return result;
    }

    @PutMapping("/update")
    @Operation(summary = "修改用户")
    public Map<String, Object> updateUser(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        boolean success = userService.updateById(user);
        if (success) {
            result.put("success", true);
            result.put("message", "修改成功");
        } else {
            result.put("success", false);
            result.put("message", "修改失败");
        }
        return result;
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除用户")
    public Map<String, Object> deleteUser(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = userService.removeById(id);
        if (success) {
            result.put("success", true);
            result.put("message", "删除成功");
        } else {
            result.put("success", false);
            result.put("message", "删除失败");
        }
        return result;
    }

    @PutMapping("/disable/{id}")
    @Operation(summary = "禁用用户")
    public Map<String, Object> disableUser(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = userService.disableUser(id);
        if (success) {
            result.put("success", true);
            result.put("message", "禁用成功");
        } else {
            result.put("success", false);
            result.put("message", "禁用失败，用户不存在");
        }
        return result;
    }

    @PutMapping("/enable/{id}")
    @Operation(summary = "启用用户")
    public Map<String, Object> enableUser(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = userService.enableUser(id);
        if (success) {
            result.put("success", true);
            result.put("message", "启用成功");
        } else {
            result.put("success", false);
            result.put("message", "启用失败，用户不存在");
        }
        return result;
    }

    @GetMapping("/search")
    @Operation(summary = "搜索用户")
    public Map<String, Object> searchUsers(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("username", keyword)
                .or().like("real_name", keyword)
                .or().like("phone", keyword)
                .or().like("email", keyword);

        List<User> userList = userService.list(queryWrapper);

        result.put("success", true);
        result.put("message", "查询成功");
        result.put("data", userList);
        result.put("total", userList.size());

        return result;
    }

    @GetMapping("/active")
    @Operation(summary = "获取活跃用户")
    public Map<String, Object> getActiveUsers() {
        Map<String, Object> result = new HashMap<>();
        List<User> activeUsers = userService.getActiveUsers();
        result.put("success", true);
        result.put("message", "查询成功");
        result.put("data", activeUsers);
        result.put("total", activeUsers.size());
        return result;
    }
}