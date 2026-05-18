package com.interview.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.interview.entity.DailyLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DailyLogMapper extends BaseMapper<DailyLog> {
}
