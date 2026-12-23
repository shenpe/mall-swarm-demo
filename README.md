# mall-swarm-demo

- **所属系统**：mall-swarm 微服务商城
- **仓库角色**：SERVICE
- **服务端口**：8082

## 仓库内容

微服务远程调用示例服务（Feign / 负载均衡等技术验证用途）。

Maven 模块：

- `mall-demo`

## 技术栈

Java 17 / Spring Boot 3.5.14 / Spring Cloud Alibaba / Nacos

## 构建与测试

- 构建命令：`mvn -q -DskipTests package`
- 测试命令：`mvn -q test`

## 仓库依赖关系

- 依赖上游（提供方）：`mall-swarm-mbg`
- 被以下仓库依赖（调用方）：无

## 同系统仓库

- [mall-swarm-common](https://github.com/shenpe/mall-swarm-common) — LIBRARY
- [mall-swarm-mbg](https://github.com/shenpe/mall-swarm-mbg) — LIBRARY
- [mall-swarm-gateway](https://github.com/shenpe/mall-swarm-gateway) — ENTRY
- [mall-swarm-auth](https://github.com/shenpe/mall-swarm-auth) — SERVICE
- [mall-swarm-admin](https://github.com/shenpe/mall-swarm-admin) — SERVICE
- [mall-swarm-portal](https://github.com/shenpe/mall-swarm-portal) — SERVICE
- [mall-swarm-search](https://github.com/shenpe/mall-swarm-search) — SERVICE
- [mall-swarm-monitor](https://github.com/shenpe/mall-swarm-monitor) — SERVICE
- [mall-swarm-doc](https://github.com/shenpe/mall-swarm-doc) — DOC

## 来源

本仓库由单仓 [https://github.com/shenpe/mall-swarm](https://github.com/shenpe/mall-swarm)（commit `04c442fe318356bae4445a109dde7af297ce1e84`）拆分而来，仅保留本仓库职责范围内的模块/目录；原始项目 README 见 [README.original.md](README.original.md)。拆分时移除了各模块 pom 中的 docker-maven-plugin（原配置绑定 package 阶段向固定 Docker 主机构建镜像，无 Docker 环境会导致打包失败；需要镜像构建时可自行恢复该插件声明）。
