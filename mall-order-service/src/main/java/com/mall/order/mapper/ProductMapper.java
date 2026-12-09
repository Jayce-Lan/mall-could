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
}
