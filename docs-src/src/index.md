---
title: 用户手册 首页
subTitle: 2024-12-05 by Frank Cheung
description: 用户手册 首页
date: 2022-01-05
tags:
  - 用户手册
layout: layouts/docs.njk
---

# AJ-IAM 简介

统一身份认证（Identity and Access Management，简称 IAM）是为用户管理及权限管理而提供的基础服务，可以帮助您安全地控制用户和资源的访问权限。

AJ-IAM 全面支持 OIDC（OpenID Connect）、OAuth2.0（Open Authorization 2.0）、JWT（Json Web Token）等协议。如果您使用各种应用程序或者服务，例如管理后台、CMS
发布系统等，您可以使用 IAM 的用户管理功能，给员工或应用程序统一创建
IAM 用户，并授予 IAM 用户刚好能完成工作所需的权限，新创建的 IAM 用户可以使用自己单独的用户名和密码登录服务。IAM
用户的作用是多用户协同操作同一帐号时，避免分享帐号的密码（SSO（Single Sign On/单点登录）。

AJ-IAM 实现了 OAuth 2.0 的四种授权模式，用于应用的单点登录、按领域进行划分的用户+角色+应用、资源访问的权限控制等各个功能。提供相应的客户端、Java
Filter、网关组件，实现应用的分布式权限控制和集中式权限控制。并提供样例，演示在纯前端项目，后端 Web
服务，前后端分离项目，及其纯后端应用服务项目等各种项目类型，如何集成 AJ-IAM 实现相关功能。

## 为什么有这个项目

OAuth 2.0作为一个业界的授权代理模式，已经有广泛的应用。其在业界有很多较好的实现，无论是 Spring Security/Shiro，还是
Keycloak/Gravitee/Mitreid Connect 等等，都是非常不错并值得借鉴的授权应用框架。但是，我们希望在如下方面能够有更好的功能支持，

- 简单的技术框架，更好的扩展点（identity provider/token issue/security control），支持高可用、高并发场景
- 可以应用于纯前端项目、纯后端项目、后端Web项目、前后端分离项目，提供最佳实践
- 提供简单的 Java 客户端、Spring Filter、网关组件，实现应用的分布式权限控制和集中式权限控制
- 颁发 Jwt Token，里面的信息内容可以自定义填充和解析，支持单向解密

这也是这个项目的源起。更多授权应用框架的功能对比见下面。

## 和其它授权应用框架的比较

|            | keycloak                        | gravitee                                | spring security                   | mitreid connect                          | AJ-IAM                            |
|-----------:|---------------------------------|-----------------------------------------|-----------------------------------|:-----------------------------------------|:----------------------------------|
|       授权方式 | oidc + oauth2 + saml + exchange | oidc + oauth2                           | oauth2                            | oidc + oauth2                            | oidc + oauth2                     |
| Token的颁发实现 | 自定义                             | Spring Authorization Server + 自定义oidc实现 | Spring Authorization Server       | Spring Authorization Server + 自定义token颁发 | 自定义token颁发 + 自定义oidc实现            |
|    Token类别 | JWT                             | JWT                                     | UUID                              | JWT                                      | JWT                               |
|  Token单向解密 | 支持                              | 不支持                                     | 不支持                               | 不支持                                      | 支持                                |
|       权限控制 | java web filter                 | java web filter                         | spring filter chain               | spring filter chain                      | spring filter chain               |
|        认证源 | ldap + db + social(oauth2)      | ldap + db + social(oauth2)              | ldap + db + social(oauth2)        | 无                                        | ldap + db + social(oauth2)        |
|     扩展插件机制 | java spi                        | 自定义spi                                  | spring aop + filter configurer    | 无插件扩展?                                   | spring bean                       |
|      客户端支持 | 前端+后端(丰富的adapter)               | 无                                       | spring security - resource server | 自定义                                      | spring security - resource server |
|      是否有域控 | 有（realm）                        | 有（domain）                               | 无                                 | 无                                        | 有（domain）                         |
|     主要应用场景 | 单点登录（adapter），用户访问控制            | api访问控制                                 | 单纯的oauth2                         | 单纯的oidc+oauth2                           | 单点登录和api访问控制                      |