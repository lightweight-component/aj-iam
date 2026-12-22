package com.ajaxjs.iam.server.admin.controller;

import com.ajaxjs.iam.annotation.PermissionCheck;
import com.ajaxjs.iam.server.model.RoleToUserDTO;
import com.ajaxjs.spring.annotation.BizAction;
import com.ajaxjs.sqlman.page.PageResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理端接口
 */
@RestController
@RequestMapping("/admin")
public interface AdminController {
    @GetMapping("/welcome")
    Map<String, Object> welcome();
}
