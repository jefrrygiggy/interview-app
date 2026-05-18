package com.interview.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.interview.dto.ReminderCreateDTO;
import com.interview.dto.ReminderUpdateDTO;
import com.interview.entity.Reminder;
import com.interview.mapper.ReminderMapper;
import com.interview.service.ReminderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReminderServiceImpl extends ServiceImpl<ReminderMapper, Reminder> implements ReminderService {

    private final ReminderMapper mapper;

    public ReminderServiceImpl(ReminderMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Reminder create(ReminderCreateDTO dto) {
        Reminder reminder = new Reminder();
        reminder.setTitle(dto.getTitle());
        reminder.setContent(dto.getContent());
        reminder.setRemindTime(dto.getRemindTime());
        reminder.setRepeatType(dto.getRepeatType());
        reminder.setRepeatDays(dto.getRepeatDays());
        reminder.setIsActive(1);
        mapper.insert(reminder);
        return reminder;
    }

    @Override
    @Transactional
    public Reminder update(Long id, ReminderUpdateDTO dto) {
        Reminder exist = mapper.selectById(id);
        if (exist == null) throw new IllegalArgumentException("提醒不存在");
        if (dto.getTitle() != null) exist.setTitle(dto.getTitle());
        if (dto.getContent() != null) exist.setContent(dto.getContent());
        if (dto.getRemindTime() != null) exist.setRemindTime(dto.getRemindTime());
        if (dto.getRepeatType() != null) exist.setRepeatType(dto.getRepeatType());
        if (dto.getRepeatDays() != null) exist.setRepeatDays(dto.getRepeatDays());
        mapper.updateById(exist);
        return exist;
    }

    @Override
    public void softDelete(Long id) {
        mapper.deleteById(id);
    }

    @Override
    public List<Reminder> listAll() {
        return mapper.selectList(null);
    }

    @Override
    @Transactional
    public void toggle(Long id) {
        Reminder r = mapper.selectById(id);
        if (r != null) {
            r.setIsActive(r.getIsActive() != null && r.getIsActive() == 1 ? 0 : 1);
            mapper.updateById(r);
        }
    }
}
