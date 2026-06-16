package com.itheima.consultant.service.impl;

import com.itheima.consultant.mapper.ReservationMapper;
import com.itheima.consultant.pojo.Reservation;
import com.itheima.consultant.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReservationServiceImpl implements ReservationService {
    @Autowired
    private ReservationMapper reservationMapper;

    // 添加
    @Override
    public void insert(Reservation reservation) {
        reservationMapper.insert(reservation);
    }

    // 查找
    @Override
    public Reservation getByPhone(String phone) {
        return reservationMapper.getByPhone(phone);
    }
}
