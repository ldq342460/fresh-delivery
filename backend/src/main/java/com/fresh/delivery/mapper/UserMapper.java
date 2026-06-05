package com.fresh.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fresh.delivery.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
