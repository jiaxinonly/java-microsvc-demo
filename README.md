# java-microsvc-demo

一套用于测试可观测性与故障排查的 Spring Cloud 微服务示例，部署在 EKS 集群（namespace `javams`）。

## 服务与调用关系

```
loadgen ──► gateway ──┬──► user-service
                      │
                      └──► order-service ──┬──► inventory-service ──► redis
                                           │
                                           └──► payment(无)

gateway / order-service / inventory-service / user-service 均注册到 Nacos（服务发现）
```

| 服务 | 端口 | 说明 | 下游依赖 |
|---|---|---|---|
| gateway | 8080 | Spring Cloud Gateway，按路径路由 | user-service, order-service |
| order-service | 8080 | 订单查询，经 Nacos + LoadBalancer 调下游 | inventory-service |
| inventory-service | 8080 | 库存查询，读写 redis | redis |
| user-service | 8080 | 用户查询（叶子服务） | 无 |

路由规则（gateway）：

- `GET /users/{id}` → `lb://user-service`
- `GET /orders/{id}` → `lb://order-service`
- `GET /inventory/{id}` → `lb://inventory-service`

## 技术栈

- Spring Boot 2.7.18 / Spring Cloud 2021.0.9 / Spring Cloud Alibaba 2021.0.5.0
- Nacos 服务注册与发现（`spring-cloud-starter-alibaba-nacos-discovery`）
- Spring Cloud LoadBalancer（`@LoadBalanced` RestTemplate）
- Redis（inventory-service，Spring Data Redis）
- Java 8 编译，运行镜像 `eclipse-temurin:17-jre-alpine`

## 接口示例

```bash
curl http://gateway:8080/orders/1
# {"service":"order-service","orderId":"1","inventory":{"service":"inventory-service","sku":"SKU-1","redis":"ok","visitCount":1}}

curl http://gateway:8080/users/1
# {"service":"user-service","userId":"1","profile":"demo-user-1"}
```

每个服务还有健康检查接口 `GET /healthz` 与 Spring Boot actuator `GET /actuator/health`。

## 故障注入开关

各服务通过环境变量控制故障（见 `Faults.java`），修改 Deployment 的 env 即可注入：

| 环境变量 | 取值 | 效果 |
|---|---|---|
| `FAULT_LATENCY_MS` | 毫秒 | 业务接口增加响应延迟 |
| `FAULT_ERROR_RATE` | 0~1 | 按概率返回 HTTP 500 |
| `FAULT_CRASH` | true/false | `/healthz` 返回 500，触发 liveness 重启（CrashLoopBackOff） |

示例：

```bash
kubectl -n javams set env deploy/inventory-service FAULT_ERROR_RATE=1
# 恢复
kubectl -n javams set env deploy/inventory-service FAULT_ERROR_RATE=0
```

## 构建

```bash
mvn -DskipTests package
# 产出各模块 target/*-1.0.0.jar
```
