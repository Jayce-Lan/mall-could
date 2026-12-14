package com.mall.order.mapper;

import com.mall.order.entity.ProductEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProductMapper {
    int insert(ProductEntity product);

    int insertByList(@Param("list") List<ProductEntity> product);

    ProductEntity selectById(@Param("id") Long id);

    List<ProductEntity> selectPage(
            @Param("name") String name,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize
    );

    List<ProductEntity> selectPage2(
            @Param("entity") ProductEntity entity,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize
    );

    long count(@Param("name") String name);

    long count2(ProductEntity entity);

    int updateById(ProductEntity product);

    int deleteById(@Param("id") Long id);

    /**
     * MySQL原子化扣减库存
     * @param id 商品id
     * @param quantity 变更库存数量
     * @return 返回结果
     */
    int deductStock(
            @Param("id") Long id,
            @Param("quantity") Integer quantity
    );

    /**
     * 增加乐观锁
     * @param id 商品id
     * @param stock 变更库存
     * @param version 版本号，乐观锁的实现
     * @return 返回变更数量
     */
    int updateStockWithVersion(
            @Param("id") Long id,
            @Param("stock") Integer stock,
            @Param("version") Integer version
    );

    /**
     * 悲观锁的select for update
     * @param id
     * @return
     */
    ProductEntity selectByIdForUpdate(@Param("id") Long id);
}
