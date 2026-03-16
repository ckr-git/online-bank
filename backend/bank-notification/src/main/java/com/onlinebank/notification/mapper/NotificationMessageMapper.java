package com.onlinebank.notification.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.notification.entity.NotificationMessage;

@Mapper
public interface NotificationMessageMapper extends BaseMapper<NotificationMessage> {
}
