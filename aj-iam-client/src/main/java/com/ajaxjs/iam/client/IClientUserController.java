package com.ajaxjs.iam.client;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

public interface IClientUserController {
    @GetMapping("/to_login")
    RedirectView loginPageUrl(@RequestParam(required = false) String web_url);

    @GetMapping("/callback")
    ModelAndView callbackToken(@RequestParam String code, @RequestParam String state, @RequestParam(required = false) String web_url, HttpServletResponse resp);

    /**
     * 奇怪 POST 不行，GET 又可以
     *
     * @param resp 响应对象
     * @return 是否成功
     */
    @RequestMapping("/logout")
    boolean logout(HttpServletResponse resp);

    /**
     * 模块权限的检查，用于前端请求的检查
     *
     * @return 是否合法
     */
    @GetMapping("/mod_per_check")
//    @PermissionCheck(modulePermissionCode = "IAM_ADMIN")
    default boolean modulePermissionCheck() {
//        Object obj = req.getAttribute(UserConstants.JWT_IN_REQUEST);
//
//        if (obj == null)
//            throw new SecurityException("不存在 JWT 数据，非法鉴权");
//
//        Payload payload = (Payload) obj;
//        Map<String, Long> mrp = payload.getMrp();
//
//        if (ObjectHelper.isEmpty(mrp))
//            return true; // if not exist, let it go
        return false;
    }
}