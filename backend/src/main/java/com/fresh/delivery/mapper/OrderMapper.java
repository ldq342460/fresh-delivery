package com.fresh.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fresh.delivery.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
