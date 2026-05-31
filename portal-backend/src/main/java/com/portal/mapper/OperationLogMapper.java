package com.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.portal.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
