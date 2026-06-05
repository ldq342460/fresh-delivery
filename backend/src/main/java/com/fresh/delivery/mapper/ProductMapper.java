package com.fresh.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fresh.delivery.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
