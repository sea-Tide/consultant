package com.itheima.consultant.service;

import com.itheima.consultant.pojo.Reservation;

public interface ReservationService {
    // 添加
    public void insert(Reservation reservation);

    // 查找
    public Reservation getByPhone(String phone);
}
