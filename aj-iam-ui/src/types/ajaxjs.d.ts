/**
 * 配置
 */
interface ConfigInterface {
    /**
     * DS
     */
    dsApiRoot: string;
    IAM_ApiRoot: string;
    loginUrl: string;
    thisPageUrl: string;
    iamApi: string;
}

// 声明 window.config 并为其指定类型
// does not work here
declare const window: Window & {
    config: ConfigInterface;
};

/**
 * API 响应结果
 *
 */
declare type ApiResponseResult = import('./iam').ApiResponseResult;
declare type ApiResponseResultData = import('./iam').ApiResponseResultData;

/**
 * iView Table 列表所使用的 Data 项
 */
declare type iViewListData = {
    total: number;

    limit: number;

    /**
     * 当前页码
     */
    current: number;

    data: any[]
}