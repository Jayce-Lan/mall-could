# Spring Cloud Alibaba以及各类中间件的复习

## 目录及对应知识点

### mall-order-service

#### `ProductController` 后的全套链路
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

#### 关于并发与线程

> 所在位置

```
com.mall.order.demo
```

1. `UnsafeStockDemo` - 使用 `synchronized` 锁，让线程等待锁释放后执行。

2. `VolatileDemo` - 使用 `volatile` 可以保证某个线程对 变量（running） 的修改能够及时被其他线程观察到；但是，使用volatile声明的变量并不能保证原子性。

3. `AtomicStockDemo` - Java 提供了 `java.util.concurrent.atomic` 包，其中 `AtomicInteger` 可以实现线程安全的整数操作。下表是一些常见用法。

    | 方法                            | 作用       |
    | ----------------------------- | -------- |
    | get()                         | 获取当前值    |
    | set()                         | 设置新值     |
    | incrementAndGet()             | 先加 1，再返回 |
    | getAndIncrement()             | 先返回，再加 1 |
    | decrementAndGet()             | 先减 1，再返回 |
    | addAndGet(n)                  | 加上 n 后返回 |
    | compareAndSet(expect, update) | 期望值匹配时更新 |

4. `LockStockDemo` - Java 中提供的显式锁 `ReentrantLock` 。

    > ReentrantLock 和 synchronized 对比

    | 对比     | synchronized | ReentrantLock        |
    | ------ | ------------ | -------------------- |
    | 使用方式   | JVM 关键字      | Java API             |
    | 自动释放   | 是            | 否，必须手动释放             |
    | 可中断获取锁 | 不直接提供        | 支持 lockInterruptibly |
    | 尝试获取锁  | 不直接提供        | tryLock              |
    | 公平锁    | 不提供公平性配置     | 可以选择公平锁              |
    | 条件变量   | wait/notify  | Condition            |

    例如：

    ```
    ReentrantLock lock = new ReentrantLock(true);
    ```

    表示创建公平锁。
    公平锁倾向于按照等待顺序获取锁，但不意味着它在所有情况下都比非公平锁性能更好。
    一般业务：
    优先使用 synchronized，代码更简单。
    确实需要：
    - 可中断获取锁。
    - 尝试获取锁。
    - 多个 Condition 条件队列。
    - 公平锁。
    再考虑 ReentrantLock。

5. `ThreadPoolDemo` - 线程池。

    大量创建和销毁线程会带来性能问题。
    因此，Java 提供线程池。
    线程池可以复用线程，并限制并发任务数量。

6. `ThreadPoolConfig` 将线程池交给 Spring 管理。

7. `ProductServiceImpl` 中的 `deductStockWithVersion` 乐观锁。
    - 乐观锁适用场景
    - 核心思想：认为数据冲突不会经常发生，因此不提前锁住数据，而是在更新时检查数据是否已经被其他事务修改。
    - 不需要长时间持有数据库锁
    - 适合冲突不频繁的场景
    - 逻辑清楚
    - 一般用于：信息编辑、资料修改、变更冲突不频繁的业务、后台管理系统中的数据更新
    - 对于高并发库存扣减，条件 UPDATE 通常是更直接的方案

8. `ProductServiceImpl` 中的 `deductStockWithPessimisticLock` 悲观锁。
    - 悲观锁的适用场景
    - 核心思想：认为数据很容易发生冲突，所以在操作数据之前，先获取数据库锁。MySQL InnoDB 中常见方式 `select ... for update`
    - 可以在业务处理前锁定记录
    - 适合多个数据库操作需要保持一致性的场景
    - 逻辑直观
    - 缺点：其他事务需要等待、并发冲突严重时会降低吞吐量、需要注意死锁、事务持锁时间过长会影响其他请求

    > 场景对比

    | 方案        | 核心机制              | 优点     | 缺点            |
    | --------- | ----------------- | ------ | ------------- |
    | 条件 UPDATE | 单条 SQL 判断并扣减      | 简单、高效  | 复杂多步骤业务需要额外设计 |
    | 乐观锁       | version 版本校验      | 不提前持锁  | 冲突时需要重试       |
    | 悲观锁       | SELECT FOR UPDATE | 适合复杂事务 | 锁等待、死锁风险      |

9. 补充：`CountDownLatchDemo` - `CountDownLatch`
    - 同步辅助工具，它可以让一个或多个线程等待其他线程完成指定数量的操作。

    | 名称    | 作用         |
    | ----- | ---------- |
    | ready | 等待所有线程准备完成 |
    | start | 控制所有线程统一开始 |
    | done  | 等待所有线程执行完成 |

---

#### Redis

> Redis的常用数据结构

| 数据结构   | 特点     | 典型应用      |
| ------ | ------ | --------- |
| String | 简单键值存储 | 商品缓存、计数器  |
| Hash   | 字段和值   | 用户信息、商品属性 |
| List   | 有序列表   | 消息列表      |
| Set    | 无序、不重复 | 收藏、去重     |
| ZSet   | 按分数排序  | 排行榜       |

项目实际开发主要使用 StringRedisTemplate 操作 String 类型，其他结构需要掌握基本命令和使用场景。

1. `ProductCacheService` 查询缓存的实现。
    使用 Redis 实现商品查询缓存，不至于每次查询都直接查询mysql

2. 在修改、删除商品时，删除对应id的缓存。
    因为缓存通常是数据库的副本。
    如果每次修改业务数据，都同时更新数据库和缓存，就需要处理两边更新失败、并发覆盖、事务顺序等问题。
    对于普通商品详情缓存，采用更新数据库、删除缓存的方式通常更简单。

3. `ProductCacheServiceImpl` - `getProductById` 方法： 防止缓存穿透
    利用给未查询到的数据做一个短期的赋值，让不存在的id不至于每次都被调用数据库查询。

4. `ProductCacheServiceImpl` - `getProductWithMutex` 方法： 使用互斥锁防止缓存击穿
    