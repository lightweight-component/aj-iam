package com.ajaxjs.iam.server.admin;

import com.ajaxjs.iam.annotation.PermissionCheck;
import com.ajaxjs.spring.annotation.BizAction;
import com.ajaxjs.sqlman.Action;
import com.ajaxjs.sqlman.page.PageResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
public class UserPickerController {
    // 普通分页沿用 FastCRUD，关键词搜索需要在组织过滤条件内对多个字段做 OR 匹配。
    @GetMapping(value = "/common_api/user/page_no", params = "keyword")
    @BizAction("按组织和关键词搜索用户")
    @PermissionCheck(modulePermissionCode = "IAM_ADMIN")
    public PageResult<Map<String, Object>> search(@RequestParam("keyword") String keyword,
                                                  @RequestParam(value = "q_org_id", required = false) Long orgId,
                                                  HttpServletRequest request) {
        StringBuilder sql = new StringBuilder("""
                SELECT u.id, u.login_id AS loginId, u.username, u.real_name AS realName, u.phone, u.email
                FROM user u WHERE 1 = 1
                """);
        List<Object> params = new ArrayList<>();

        if (orgId != null) {
            sql.append("AND u.org_id = ?\n");
            params.add(orgId);
        }

        if (!keyword.isBlank()) {
            sql.append("""
                    AND (LOCATE(?, u.login_id) > 0 OR LOCATE(?, u.username) > 0
                         OR LOCATE(?, u.real_name) > 0
                         OR LOCATE(?, u.phone) > 0 OR LOCATE(?, u.email) > 0)
                    """);
            params.addAll(Collections.nCopies(5, keyword.strip()));
        }

        sql.append("ORDER BY u.create_date DESC, u.id DESC");
        return new Action(sql.toString()).query(params.toArray()).pageByPageNo(request);
    }
}
