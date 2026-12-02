package com.eurasia.pro_skill.mapper;

import com.eurasia.pro_skill.entity.HoldEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

// 预约单的 SQL 只写在这一层。
@Mapper
public interface HoldMapper {

    /**
     * 插入一行预约。id 不在列清单里，由数据库自增。
     * useGeneratedKeys 把生成的主键写回 entity.id。返回值是写下了几行，成功是 1。
     */
    @Insert("INSERT INTO stock_hold (hold_no, sku_id, location_id, quantity) VALUES (#{holdNo}, #{skuId}, #{locationId}, #{quantity})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(HoldEntity entity);

    // #{holdNo} 是 HOLD-主键。#{id} 是刚插入得到的主键。
    @Update("UPDATE stock_hold SET hold_no = #{holdNo} WHERE id = #{id}")
    int updateHoldNo(@Param("id") Long id, @Param("holdNo") String holdNo);

    // 防重时第二次请求拿 Redis 里的单号来查。查不到返回 null。
    @Select("SELECT * FROM stock_hold WHERE hold_no = #{holdNo}")
    HoldEntity getByHoldNo(String holdNo);

    @Select("SELECT * FROM stock_hold ORDER BY id DESC")
    List<HoldEntity> list();
}
