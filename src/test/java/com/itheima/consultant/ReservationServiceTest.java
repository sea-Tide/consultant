package com.itheima.consultant;

import com.itheima.consultant.pojo.Reservation;
import com.itheima.consultant.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

@SpringBootTest
public class ReservationServiceTest {
    @Autowired
    private ReservationService reservationService;

    @Test
    public void testInsert() {
        Reservation reservation = new Reservation(null, "小明", "男", "18054906248", LocalDateTime.now(), "上海", 580);
        reservationService.insert(reservation);
    }

    @Test
    public void testSelect() {
        String phone = "18054906248";
        Reservation reservation = reservationService.getByPhone(phone);
        System.out.println(reservation);
    }

}
