package com.mall.order.service.impl;

import com.alibaba.fastjson2.JSON;
import com.mall.order.common.CommonDict;
import com.mall.order.common.PageResult;
import com.mall.order.dto.ProductCreateRequest;
import com.mall.order.entity.ProductEntity;
import com.mall.order.exception.BusinessException;
import com.mall.order.mapper.ProductMapper;
import com.mall.order.service.ProductService;
import com.mall.order.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 1. `@RequiredArgsConstructor`是 Lombok 注解，会为`final`字段生成构造器。
 * 2. Spring 会通过构造器注入 ProductMapper。
 * 3. `@Transactional`用于控制数据库事务。
 * 4. `convert()`用于将 Entity 转换为 VO。
 * 5. 分页参数进行了基本限制，避免一次查询过多数据。
 */

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductMapper productMapper;

    private final StringRedisTemplate redisTemplate;

    @Override
    public ProductVO preview(ProductCreateRequest request) {
        ProductVO result = new ProductVO();
        result.setName(request.getName());
        result.setCategory(request.getCategory());
        result.setPrice(request.getPrice());
        result.setStock(request.getStock());
        return result;
    }

    @Override
    public List<ProductVO> previewBatch(List<ProductCreateRequest> requestsList) {
        log.info("商品预览 request - {}", JSON.toJSONString(requestsList));
        List<ProductVO> results = new ArrayList<>();

        requestsList.forEach(item -> {
            ProductVO productVO = new ProductVO();
            productVO.setName(item.getName());
            productVO.setCategory(item.getCategory());
            productVO.setPrice(item.getPrice());
            productVO.setStock(item.getStock());
            results.add(productVO);
        });
        log.info("商品生成成功 result - {}", JSON.toJSONString(results));
        return results;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductVO create(ProductCreateRequest request) {
        ProductEntity entity = new ProductEntity();

        entity.setName(request.getName());
        entity.setCategory(request.getCategory());
        entity.setPrice(request.getPrice());
        entity.setStock(request.getStock());
        entity.setStatus(1);

        productMapper.insert(entity);

        log.info("商品创建成功，商品id：{}, 商品名称：{}", entity.getId(), entity.getName());

        return convert(entity);
    }

    /**
     * 批量插入商品
     * @param requests 插入的商品列表
     * @return 最终返回结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ProductVO> create(List<ProductCreateRequest> requests) {
        List<ProductVO> productVOList = new ArrayList<>();
        List<ProductEntity> productEntityList = new ArrayList<>();
        requests.forEach(item -> {
            ProductEntity entity = new ProductEntity();
            entity.setName(item.getName());
            entity.setCategory(item.getCategory());
            entity.setPrice(item.getPrice());
            entity.setStock(item.getStock());
            entity.setStatus(1);
            productEntityList.add(entity);
            productVOList.add(convert(entity));
        });
        int rows = productMapper.insertByList(productEntityList);
        log.info("数据插入成功！新增商品：{} 条", rows);
        return productVOList;
    }

    @Override
    public ProductVO getById(Long id) {
        ProductEntity entity = productMapper.selectById(id);

        if (entity == null) {
            throw new BusinessException(4004, "商品不存在");
        }

        return convert(entity);
    }

    @Override
    public PageResult<ProductVO> page(String name, Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        if (pageSize > 100) {
            pageSize = 100;
        }

        int offset = (pageNum - 1) * pageSize;

        List<ProductEntity> entities = productMapper.selectPage(name, offset, pageSize);

        long total = productMapper.count(name);

        List<ProductVO> collect = entities.stream()
                .map(this::convert)
                .collect(Collectors.toList());
        return new PageResult<>(total, pageNum, pageSize, collect);
    }

    @Override
    public PageResult<ProductVO> page2(String param, Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        if (pageSize > 100) {
            pageSize = 100;
        }
        int offset = (pageNum - 1) * pageSize;
        ProductEntity entity = JSON.parseObject(param, ProductEntity.class);

        List<ProductEntity> entities = productMapper.selectPage2(entity, offset, pageSize);
        long total = productMapper.count2(entity);
        List<ProductVO> collect = entities.stream()
                .map(this::convert)
                .collect(Collectors.toList());
        return new PageResult<>(total, pageNum, pageSize, collect);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ProductEntity request) {
        ProductEntity entity = productMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(4004, "商品不存在");
        }
        request.setId(id);
        int rows = productMapper.updateById(request);
        if (rows == 0) {
            throw new BusinessException(4005, "商品修改失败");
        }
        // 修改成功后需要删除原本的商品缓存
        Boolean delete = redisTemplate.delete(CommonDict.PRODUCT_KEY_PREFIX + id);
        if (delete) {
            log.info("商品变更，删除缓存成功...");
        }
        log.info("商品修改成功，修改id: {}，成功条数: {}", id, rows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ProductEntity entity = productMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(4004, "商品不存在");
        }
        int rows = productMapper.deleteById(id);
        if (rows == 0) {
            throw new BusinessException(4004, "删除失败！");
        }
        Boolean delete = redisTemplate.delete(CommonDict.PRODUCT_KEY_PREFIX + id);
        if (delete) {
            log.info("商品删除，删除缓存成功...");
        }
        log.info("商品逻辑删除成功，删除id: {}，删除条数: {}", id, rows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStock(Long productId, Integer quantity) {
        if (productId == null || quantity == null || quantity <= 0) {
            throw new BusinessException(4001, "商品ID或扣减数量不合法...");
        }

        int rows = productMapper.deductStock(productId, quantity);

        if (rows == 0) {
            throw new BusinessException(4002, "商品不存在、已下架或库存不足！");
        }

        log.info("库存扣减成功，商品ID: {}, 扣减数量: {}.", productId, quantity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStockWithVersion(Long productId, Integer quantity) {
        if (productId == null || quantity == null || quantity <= 0) {
            throw new BusinessException(4001, "商品ID或扣减数量不合法...");
        }

        ProductEntity entity = productMapper.selectById(productId);

        if (entity == null) {
            throw new BusinessException(4004, "商品不存在！");
        }
        if (entity.getStock() < quantity) {
            throw new BusinessException(4004, "商品库存不足！");
        }

        int newStock = entity.getStock() - quantity;

        int rows = productMapper.updateStockWithVersion(productId, newStock, entity.getVersion());

        if (rows == 1) {
            log.info("乐观锁扣减成功，商品id：{}，扣减后的剩余库存：{}", productId, newStock);
            return;
        }

        log.error("商品库存发生并发冲突，准备重试，商品ID：{}", productId);
        throw new BusinessException(4004, "库存更新冲突，请稍后重试...");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStockWithPessimisticLock(Long productId, Integer quantity) {
        ProductEntity entity = productMapper.selectByIdForUpdate(productId);

        if (entity == null) {
            throw new BusinessException(4004, "商品不存在！");
        }
        if (entity.getStock() < quantity) {
            throw new BusinessException(4004, "商品库存不足！");
        }

        ProductEntity update = new ProductEntity();
        update.setId(productId);
        update.setStock(entity.getStock() - quantity);

        int rows = productMapper.updateById(update);
        if (rows == 1) {
            log.info("悲观锁扣减成功，商品id：{}，扣减后的剩余库存：{}", productId, entity.getStock() - quantity);
            return;
        }
        log.error("悲观锁处理失败！");
    }

    private ProductVO convert(ProductEntity entity) {
        ProductVO vo = new ProductVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setCategory(entity.getCategory());
        vo.setPrice(entity.getPrice());
        vo.setStock(entity.getStock());
        vo.setStatus(entity.getStatus());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}
