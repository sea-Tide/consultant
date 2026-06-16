package com.itheima.consultant.mapper;

import com.itheima.consultant.pojo.Reservation;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ReservationMapper {
    // 添加
    @Insert("insert into reservation(name, gender, phone, communication_time, province, estimated_score) values(#{name}, #{gender}, #{phone}, #{communicationTime}, #{province}, #{estimatedScore})")
    public void insert(Reservation reservation);

    // 查找
    @Select("select * from reservation where phone =#{phone}")
    public Reservation getByPhone(String phone);
}