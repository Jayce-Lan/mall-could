## Spring Cloud Alibaba以及各类中间件的复习

### 目录及对应知识点

#### mall-order-service

> `ProductController` 后的全套链路
1. MySQL持久化与 `mybatis` 的使用。
2. `@Transactional(rollbackFor = Exception.class)` 事务管理

> `GlobalExceptionHandler` 全局异常处理

`@RestControllerAdvice` 的作用：全局的 REST Controller 异常处理器。
例如：

```java
@ExceptionHandler(BusinessException.class)
```

表示当 Controller 请求处理过程中出现 BusinessException 时，交给这个方法处理。
不需要在每个 Controller 中重复写 try-catch。