---
title: 用户注册
subTitle:
description: 用户注册
tags:
  - 注册
  - 用户注册
layout: layouts/docs.njk
---

# 用户注册

用户必须登记注册，系统才能获取用户的相关信息进而后续的业务操作。用户信息是 AJ-IAM 的基础业务信息，多数业务围绕用户展开。

## 用户注册前端页面

和大多数系统一样，用户注册包括前端界面及后端接口，如下图是典型的用户注册 HTML 页面。

![](../register.png)

当然，除了 Web 页面外，还有 App 界面，不一定都是 HTML，此时接入的方式有一定的差异。我们在后端接口时候会详细讲讲。

对于 Web 页面 IAM 开发约定如下：

- 页面最终交付物是纯静态 HTML 页面，或者 PHP/JSP/ASP/NodeJS 均可
- 界面样式不限，根据需求自定义样式
- 当前仅显示最简单之字段，可根据需求扩展其他的注册字段
- 页面部署必须与 IAM 在同一个域（domain），不可跨域部署（即不可部署在业务系统上）。一般是 Nginx 配置一下即可

Nginx 配置例子如下：

```nginx
# IAM 服务
location /iam_api/ { 
    proxy_pass http://127.0.0.1:8082/iam_api/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
    proxy_set_header auth-tenant-id 8;
}

# H5 页面，在同一个域下
location /pages/ {
    alias /home/service/static-pages/;
    index index.html;
}
```

## 注册接口

注册界面所对接的后端接口是`/iam_api/user/register/web`，该接口定义如下：

```java
/**
 * 用户注册
 *
 * @param params 用户参数
 * @return 是否成功
 */
@PostMapping("/web")
@AllowOpenAccess
@ImageCaptchaCheck
@BizAction("用户注册")
boolean registerWeb(@RequestBody Map<String, Object> params);
```

可见前端须有以下的入参：

| 参数           | 类型     | 说明                              |
|--------------|--------|:--------------------------------|
| loginId      | string | 用户账号                            |
| password     | string | 用户密码                            |
| uuid         | string | URL 查询参数，使用获取验证码图片时传入的同一个 `uuid` |
| captcha_code | string | URL 查询参数，填写图片验证码，与 `uuid` 一起提交 |
| redirect     | string | `QueryString` 参数，用于注册成功的 URL 跳转 |
| auth-tenant-id | string | 由 Nginx 反向代理设置的租户 ID 请求头，示例值为 `8` |

图片验证码是必须的，否则将面临机器人注册的”灌水“，后果将不堪设想。当然当前验证码可能比较简单，后续可以加强修补。

redirect 一般也是必填的，用于注册成功的 URL 跳转，不然页面只会停留在那什么事也没干。

### 注册其他字段

虽然此页面看上去非常简单，但已经包含足够的、基本的注册信息。但可以根据需求扩充更多的注册字段。比如当前的`loginId`是注册账号，可替换为`email`或`phone`分别代表邮件、手机注册。

同时在前端校验中，很常见就是避免相同字段的注册，可以参考该接口进行校验。

```java
/**
 * 检查用户某个值是否已经存在一样的值
 * 用于前端校验调用
 *
 * @param field 字段名，当前只能是 login_id/email/phone 中的任意一种
 * @param value 字段值，要校验的值
 * @return true=存在
 */
@GetMapping("/checkRepeat")
@BizAction("查用户某个值是否已经存在一样的值")
@AllowOpenAccess
boolean checkRepeat(@RequestParam String field, @RequestParam String value);
```
### App 的用户注册

App 注册接口为 `POST /iam_api/user/register`，使用 OAuth 客户端认证，无需提交图片验证码。

```java
/**
 * 用户注册（通过客户端认证）
 *
 * @param params 用户参数
 * @return 是否成功
 */
@PostMapping
@ClientAuthentication
@BizAction("用户注册")
boolean register(@RequestBody Map<String, Object> params);
```
