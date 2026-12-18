package com.ajaxjs.iam.server.admin;

import com.ajaxjs.framework.tree.FlatArrayToTree;
import com.ajaxjs.iam.client.SecurityManager;
import com.ajaxjs.iam.model.SimpleUser;
import com.ajaxjs.iam.server.admin.controller.OrgController;
import com.ajaxjs.iam.server.admin.model.Organization;
import com.ajaxjs.sqlman.Action;
import com.ajaxjs.sqlman.model.CreateResult;
import com.ajaxjs.util.ObjectHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class OrgService implements OrgController {
    private final static String SQL = "WITH RECURSIVE child_nodes AS (\n" +
            "    SELECT *  FROM user_organization WHERE parent_id = ?  -- 种子查询 (Seed Query): 获取第一层子节点\n" +
            "    UNION ALL\n" +
            "    -- 递归查询 (Recursive Query): 获取更深一层的子节点\n" +
            "    SELECT c.* FROM user_organization c INNER JOIN child_nodes p ON c.parent_id = p.id -- 将当前表 (c) 与递归结果 (p) 连接\n" +
            ")\n" +
            "SELECT * FROM child_nodes\n" +
            "ORDER BY parent_id, sort_num; ";

    @Override
    public List<Map<String, Object>> list(Long parentId, Long selectedId) {
        List<Map<String, Object>> list = new Action(SQL).query(parentId).list();

        if (ObjectHelper.isEmpty(list))
            return null;

        list.forEach(item -> { // add some fields for iView tree select
            item.put("title", item.get("name"));
            item.put("expand", true);
            item.put("value", item.get("id"));
            item.put("contextmenu", true);

            if (selectedId != null && FlatArrayToTree.getLongValue(selectedId) == FlatArrayToTree.getLongValue(item.get("id")))
                item.put("selected", true);
            else
                item.put("selected", false);
        });

        FlatArrayToTree flatArrayToTree = new FlatArrayToTree();
        flatArrayToTree.setTopNodeValue(parentId);

        return flatArrayToTree.mapAsTree(Long.class, list);
    }

    @Override
    public Organization info(Long id) {
        return new Action("SELECT * FROM user_organization WHERE id = ? ").query(id).one(Organization.class);
    }

    @Override
    public long create(Organization input) {
        SimpleUser user = SecurityManager.getUser();
        input.setCreator(user.getName());
        input.setCreatorId(user.getId());
        input.setUpdater(user.getName());
        input.setUpdaterId(user.getId());

        CreateResult<Long> result = new Action(input).create().execute(true, Long.class);

        if (!result.isOk())
            throw new IllegalStateException("创建组织失败");

        return result.getNewlyId();
    }

    @Override
    public boolean update(Long id, Organization input) {
        SimpleUser user = SecurityManager.getUser();
        input.setId(id);
        input.setUpdater(user.getName());
        input.setUpdaterId(user.getId());

        return new Action(input).update().withId().isOk();
    }

    // @formatter:off
    private final static  String DELETE_SQL = "DELETE FROM user_organization WHERE id IN (WITH RECURSIVE td AS ("
            + "    SELECT id FROM user_organization WHERE id = ?"
            + "    UNION ALL"
            + "    SELECT c.id FROM user_organization c , td WHERE c.parent_id = td.id"
            + ") SELECT id FROM td ORDER BY td.id);";
    // @formatter:on

    @Override
    public boolean delete(Long id) {
        return new Action(DELETE_SQL).update(id).execute().isOk();
    }
}
