package com.ajaxjs.iam.server.admin;

import com.ajaxjs.framework.database.EnableTransaction;
import com.ajaxjs.iam.server.admin.controller.AdminController;
import com.ajaxjs.iam.server.model.RoleToUserDTO;
import com.ajaxjs.iam.server.service.TenantService;
import com.ajaxjs.spring.annotation.BizAction;
import com.ajaxjs.sqlman.Action;
import com.ajaxjs.sqlman.page.PageResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class AdminService implements AdminController {
    @Override
    @BizAction("欢迎页")
    public Map<String, Object> welcome() {
        Integer tenantId = TenantService.getTenantId();

        return new Action("SELECT\n" +
                "        (SELECT COUNT(id) FROM user_login_log WHERE tenant_id = ?) AS loginTimes,\n" +
                "        (SELECT COUNT(id) FROM user WHERE stat != 1 AND tenant_id = ?) AS userNum,\n" +
                "        (SELECT COUNT(id) FROM app WHERE stat != 1) AS clientNum,\n" +
                "        (SELECT COUNT(id) FROM access_token WHERE tenant_id = ?) AS onlineNum,\n" +
                "        (SELECT COUNT(id) FROM tenant WHERE stat != 1) AS tenantNum").query(tenantId, tenantId, tenantId).one();
    }
}
