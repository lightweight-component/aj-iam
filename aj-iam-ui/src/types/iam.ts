export type PermissionEntry = {
    id: number;
    name: string;
    roleName?: string;
    code?: string;
    stat?: number;
    content?: string;
    createDate?: string;
    updateDate?: string;
};

export type ApiResponseResult = {
    /**
     * 状态 1=成功, 0=失败
     */
    status: number;

    /**
     * 信息
     */
    message: string;

    /**
     * 错误码
     */
    errorCode?: number;

    /**
     * 数据
     */
    data: ApiResponseResultData;

    /**
     * 链路 id
     */
    traceId: string
}

export type ApiResponseResultData = {
    /**
     * 分页的总数
     */
    totalCount?: number;
    list?: any[];
} & Record<string, any>;
