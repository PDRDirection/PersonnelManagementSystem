package com.example.pms.mapper;

import com.example.pms.entity.Position;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PositionMapper {

    List<Position> findPage(@Param("keyword") String keyword,
                            @Param("offset") int offset,
                            @Param("size") int size);

    long count(@Param("keyword") String keyword);

    List<Position> findAll();

    Position findById(@Param("id") Long id);

    Position findByName(@Param("name") String name);

    int insert(Position position);

    int update(Position position);

    int deleteById(@Param("id") Long id);
}
