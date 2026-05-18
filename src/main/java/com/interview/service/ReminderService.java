package com.interview.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.interview.dto.ReminderCreateDTO;
import com.interview.dto.ReminderUpdateDTO;
import com.interview.entity.Reminder;

import java.util.List;

public interface ReminderService extends IService<Reminder> {

    Reminder create(ReminderCreateDTO dto);

    Reminder update(Long id, ReminderUpdateDTO dto);

    void softDelete(Long id);

    List<Reminder> listAll();

    void toggle(Long id);
}
