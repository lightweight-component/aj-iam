package com.ajaxjs.iam.server.admin.controller;

import com.ajaxjs.iam.server.admin.model.Organization;
import com.ajaxjs.spring.annotation.BizAction;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理端组织接口 organization
 */
@RestController
@RequestMapping("/admin/org")
public interface OrgController {
    /**
     * Get organization by the parent id.
     *
     * @param parentId   The parent id.
     * @param selectedId 可选选中节点 ID
     * @return organization data
     */
    @GetMapping("/list/{parentId}")
    @BizAction("Get organization by the parent id")
    List<Map<String, Object>> list(@PathVariable Long parentId, @RequestParam(required = false) Long selectedId);

    /**
     * 查询组织详情
     *
     * @param id 组织 id
     * @return 组织详情
     */
    @GetMapping("/{id}")
    @BizAction("查询组织详情")
    Organization info(@PathVariable Long id);

    /**
     * 新增组织
     *
     * @param input 组织
     * @return 新增组织之 id
     */
    @PostMapping
    @BizAction("新增组织")
    long create(@RequestBody Organization input);

    /**
     * 修改组织
     *
     * @param id    组织 id
     * @param input 组织
     * @return 是否成功
     */
    @PutMapping("/{id}")
    @BizAction("修改组织")
    boolean update(@PathVariable Long id, @RequestParam Organization input);

    /**
     * 删除组织
     *
     * @param id 组织 id
     * @return 是否成功
     */
    @DeleteMapping("/{id}")
    @BizAction("删除组织")
    boolean delete(@PathVariable Long id);
}
