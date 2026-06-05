package com.fresh.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fresh.delivery.entity.Cart;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartMapper extends BaseMapper<Cart> {
}
