package com.ajaxjs.iam.server.admin.controller;

import com.ajaxjs.iam.annotation.PermissionCheck;
import com.ajaxjs.iam.server.model.RoleToUserDTO;
import com.ajaxjs.iam.server.model.User;
import com.ajaxjs.spring.annotation.BizAction;
import com.ajaxjs.sqlman.page.PageResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户角色管理端接口
 */
@RestController
@RequestMapping("/admin")
public interface UserRoleController {
    /**
     * 分页获取用户角色。loginId 参数匹配账号或用户名，phone 和 email 支持模糊搜索，tenantId 用于精确筛选。
     *
     * @return 用户角色列表
     */
    @GetMapping("/user_role")
    @BizAction("获取用户角色")
    @PermissionCheck(modulePermissionCode = "IAM_ADMIN")
    PageResult<Map<String, Object>> userRoleList(HttpServletRequest req);

    /**
     * 为用户保存角色
     *
     * @param dto 提交的数据
     * @return 是否成功
     */
    @PostMapping("/role_to_user")
    @BizAction("为用户保存角色")
    boolean saveRoleToUser(@RequestBody RoleToUserDTO dto);

    /**
     * 分配角色到多个用户
     *
     * @param roleId  角色 id
     * @param userIds 用户列表
     * @return 是否成功
     */
    @PostMapping("/one_role_to_users/{roleId}")
    @BizAction("分配角色到多个用户")
    boolean saveOneRoleToUsers(@PathVariable Long roleId, @RequestBody List<Long> userIds);

    @DeleteMapping("/role_to_user/{roleId}/{userId}")
    @BizAction("解除用户与角色的关联")
    @PermissionCheck(modulePermissionCode = "IAM_ADMIN")
    boolean removeUserRole(@PathVariable Long roleId, @PathVariable Long userId);

    /**
     * 根据角色 id 分页列出用户
     *
     * @param roleId  角色 id
     * @param keyword 可选，匹配账号、用户名、手机或邮箱
     * @return 用户列表
     */
    @GetMapping("/list_user_by_role_id/{roleId}")
    @BizAction("根据角色 id 分页列出用户")
    PageResult<User> listUserByRoleId(@PathVariable Long roleId, @RequestParam(required = false) String keyword);
}
