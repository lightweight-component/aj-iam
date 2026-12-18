package com.ajaxjs.iam.server.admin.model;

import com.ajaxjs.sqlman.annotation.Table;
import lombok.Data;

import java.util.Date;

/**
 * 组织结构                                                                                                                                                                            7% used
 */
@Data
@Table("user_organization")
public class Organization {
    /**
     * 主键 id，自增
     */
    private Long id;

    /**
     * 父亲 id
     */
    private Integer parentId;

    /**
     * 名称
     */
    private String name;

    /**
     * 数据字典编码
     */
    private String code;

    /**
     * 排序字典 0/null = 不排序
     */
    private Integer sortNum;

    /**
     * 唯一 id，通过雪花算法生成不重复 id
     */
    private Long uid;

    /**
     * 扩展 JSON 字段
     */
    private String extend;

    /**
     * 状态 -1=草稿/0/null=正常/1=删除/2=禁用
     */
    private Integer stat;

    /**
     * 租户 id。0/null = 不设租户
     */
    private Integer tenantId;

    /**
     * 创建人名称（可冗余的）
     */
    private String creator;

    /**
     * 创建人 id
     */
    private Long creatorId;

    /**
     * 创建日期
     */
    private Date createDate;

    /**
     * 修改人名称（可冗余的）
     */
    private String updater;

    /**
     * 修改人 id
     */
    private Long updaterId;

    /**
     * 修改日期
     */
    private Date updateDate;
}
