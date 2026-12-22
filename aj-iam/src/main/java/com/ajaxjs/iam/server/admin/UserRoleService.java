package com.ajaxjs.iam.server.admin;

import com.ajaxjs.framework.database.EnableTransaction;
import com.ajaxjs.iam.client.SecurityManager;
import com.ajaxjs.iam.model.SimpleUser;
import com.ajaxjs.iam.server.admin.controller.UserRoleController;
import com.ajaxjs.iam.server.model.RoleToUserDTO;
import com.ajaxjs.iam.server.model.User;
import com.ajaxjs.spring.DiContextUtil;
import com.ajaxjs.sqlman.Action;
import com.ajaxjs.sqlman.BatchUpdate;
import com.ajaxjs.sqlman.page.PageResult;
import com.ajaxjs.util.ObjectHelper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class UserRoleService implements UserRoleController {
    @Override
    public PageResult<Map<String, Object>> userRoleList(HttpServletRequest req) {
        StringBuilder sql = new StringBuilder("""
                SELECT user.*, t_join_table1.name AS tenantName, t_join_table1.default_role_id AS defaultRoleId, default_role.name AS defaultRoleName,
                    CAST(COALESCE((
                        SELECT JSON_ARRAYAGG(JSON_OBJECT('id', r.id, 'name', r.name)) OVER (
                            ORDER BY r.id ROWS BETWEEN UNBOUNDED PRECEDING AND UNBOUNDED FOLLOWING
                        )
                        FROM per_role r
                        WHERE r.id IN (SELECT ur.role_id FROM per_user_role ur WHERE ur.user_id = user.id)
                        LIMIT 1
                    ), JSON_ARRAY()) AS JSON) AS roles
                FROM user
                LEFT JOIN tenant t_join_table1 ON user.tenant_id = t_join_table1.id
                LEFT JOIN per_role default_role ON t_join_table1.default_role_id = default_role.id
                WHERE user.stat != 1
                """);
        List<Object> params = new ArrayList<>();
        String loginId = req.getParameter("loginId");

        if (loginId != null && !loginId.isBlank()) {
            String keyword = loginId.strip();
            sql.append("AND (LOCATE(?, user.login_id) > 0 OR LOCATE(?, user.username) > 0)\n");
            params.add(keyword);
            params.add(keyword);
        }

        appendTextFilter(sql, params, req.getParameter("phone"), "AND LOCATE(?, user.phone) > 0\n");
        appendTextFilter(sql, params, req.getParameter("email"), "AND LOCATE(?, user.email) > 0\n");

        String tenantId = req.getParameter("tenantId");
        if (tenantId != null && !tenantId.isBlank()) {
            sql.append("AND user.tenant_id = ?\n");
            params.add(Integer.valueOf(tenantId.strip()));
        }

        sql.append("ORDER BY user.create_date DESC");
        return new Action(sql.toString()).query(params.toArray()).pageByPageNo(req);
    }

    private static void appendTextFilter(StringBuilder sql, List<Object> params, String value, String predicate) {
        if (value != null && !value.isBlank()) {
            sql.append(predicate);
            params.add(value.strip());
        }
    }

    // 全量保存和单条解除按同一用户加锁，避免并发修改角色关联。
    private Map<String, Object> lockUser(Long userId) {
        return new Action("""
                SELECT t.default_role_id AS defaultRoleId FROM user u LEFT JOIN tenant t ON t.id = u.tenant_id
                WHERE u.id = ? AND u.stat != 1 FOR UPDATE OF u FOR SHARE OF t
                """).query(userId).one();
    }

    @Override
    @EnableTransaction
    public boolean removeUserRole(Long roleId, Long userId) {
        if (roleId == null || roleId <= 0 || userId == null || userId <= 0)
            return false;

        Map<String, Object> user = lockUser(userId);
        if (user == null)
            return false;

        Number defaultRoleId = (Number) user.get("defaultRoleId");
        if (defaultRoleId != null && defaultRoleId.longValue() == roleId)
            throw new IllegalStateException("租户默认角色不能单独解除");

        return new Action("DELETE FROM per_user_role WHERE user_id = ? AND role_id = ?").update(userId, roleId).execute().getEffectedRows() > 0;
    }

    @Override
    @EnableTransaction
    public boolean saveRoleToUser(RoleToUserDTO dto) {
        if (dto == null || dto.getUserId() == null || dto.getUserId() <= 0
                || dto.getRoleIds() == null
                || dto.getRoleIds().stream().anyMatch(id -> id == null || id <= 0))
            return false;

        Long userId = dto.getUserId();
        Map<String, Object> existingUser = lockUser(userId);
        if (existingUser == null)
            return false;

        Number defaultRoleId = (Number) existingUser.get("defaultRoleId");
        List<Long> roleIds = dto.getRoleIds().stream()
                .filter(id -> defaultRoleId == null || id != defaultRoleId.longValue())
                .distinct()
                .toList();
        String placeholders = String.join(", ", Collections.nCopies(roleIds.size(), "?"));
        if (!roleIds.isEmpty()) {
            String findRoles = "SELECT id FROM per_role WHERE stat != 1 AND id IN (" + placeholders + ") FOR SHARE";
            if (new Action(findRoles).query(roleIds.toArray()).list(Long.class).size() != roleIds.size())
                return false;
        }

        // 只同步角色树中可编辑的关系，保留默认角色和已删除角色的历史关系。
        StringBuilder delete = new StringBuilder("""
                DELETE ur FROM per_user_role ur
                JOIN per_role r ON r.id = ur.role_id AND r.stat != 1
                WHERE ur.user_id = ?
                """);
        List<Object> deleteParams = new ArrayList<>();
        deleteParams.add(userId);

        if (defaultRoleId != null) {
            delete.append("AND ur.role_id <> ?\n");
            deleteParams.add(defaultRoleId);
        }

        if (!roleIds.isEmpty()) {
            delete.append("AND ur.role_id NOT IN (").append(placeholders).append(")");
            deleteParams.addAll(roleIds);
        }

        new Action(delete.toString()).update(deleteParams.toArray()).execute();

        if (roleIds.isEmpty())
            return true;

        String insert = """
                INSERT INTO per_user_role (user_id, role_id)
                SELECT ?, r.id FROM per_role r
                LEFT JOIN per_user_role existing ON existing.user_id = ? AND existing.role_id = r.id
                WHERE r.id IN (%s) AND existing.id IS NULL
                """.formatted(placeholders);
        List<Object> params = new ArrayList<>();
        params.add(userId);
        params.add(userId);
        params.addAll(roleIds);

        // 没有新增角色时影响行数为 0，重复提交也算成功。
        return new Action(insert).update(params.toArray()).execute().isOk();
    }

    @Override
    public boolean saveOneRoleToUsers(Long roleId, List<Long> userIds) {
        if (ObjectHelper.isEmpty(userIds))
            throw new IllegalArgumentException("The user id can't be empty");

        List<Map<String, Object>> rows = new ArrayList<>();
        SimpleUser user = SecurityManager.getUser();

        for (Long userId : userIds) {
            if (new Action("SELECT * FROM per_user_role WHERE role_id = ? AND user_id = ?").query(roleId, userId).one() != null) {
                log.warn("用户已分配权限， userId: {}, roleId: {}", userId, roleId);

                throw new UnsupportedOperationException("用户已分配权限");
            }

            Map<String, Object> entity = ObjectHelper.mapOf("roleId", roleId, "userId", userId);
            entity.put("creator", user.getName());
            entity.put("creatorId", user.getId());

            rows.add(entity);
        }

        new BatchUpdate().createBatchMap(rows, "per_user_role");

        return true;
    }

    @Override
    public PageResult<User> listUserByRoleId(Long roleId, String keyword) {
        StringBuilder sql = new StringBuilder("""
                SELECT u.* FROM user u
                WHERE u.id IN (SELECT user_id FROM per_user_role WHERE role_id = ?)
                """);
        List<Object> params = new ArrayList<>();
        params.add(roleId);

        if (keyword != null && !keyword.isBlank()) {
            sql.append("""
                    AND (LOCATE(?, u.login_id) > 0 OR LOCATE(?, u.username) > 0
                         OR LOCATE(?, u.phone) > 0 OR LOCATE(?, u.email) > 0)
                    """);
            params.addAll(Collections.nCopies(4, keyword.strip()));
        }

        sql.append("ORDER BY u.id");

        return new Action(sql.toString()).query(params.toArray()).pageByPageNo(DiContextUtil.getRequest(), User.class);
    }
}
