package com.example.pms.service;

import com.example.pms.common.PageResult;
import com.example.pms.entity.Position;

import java.util.List;

public interface PositionService {

    PageResult<Position> page(String keyword, int page, int size);

    List<Position> listAll();

    Position create(Position position);

    Position update(Long id, Position position);

    void delete(Long id);
}
