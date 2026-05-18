package com.interview.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.interview.entity.Pomodoro;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PomodoroMapper extends BaseMapper<Pomodoro> {
}
