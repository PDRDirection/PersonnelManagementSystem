package com.example.pms.service.impl;

import com.example.pms.common.PageParam;
import com.example.pms.common.PageResult;
import com.example.pms.entity.Position;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.mapper.PositionMapper;
import com.example.pms.service.PositionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PositionServiceImpl implements PositionService {

    private final PositionMapper positionMapper;
    private final EmployeeMapper employeeMapper;

    public PositionServiceImpl(PositionMapper positionMapper, EmployeeMapper employeeMapper) {
        this.positionMapper = positionMapper;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public PageResult<Position> page(String keyword, int page, int size) {
        PageParam pp = PageParam.of(page, size);
        return new PageResult<>(positionMapper.count(keyword), positionMapper.findPage(keyword, pp.offset(), pp.size()));
    }

    @Override
    public List<Position> listAll() {
        return positionMapper.findAll();
    }

    @Override
    public Position create(Position position) {
        if (positionMapper.findByName(position.getName()) != null) {
            throw new IllegalArgumentException("职位名称已存在");
        }
        positionMapper.insert(position);
        return positionMapper.findById(position.getId());
    }

    @Override
    public Position update(Long id, Position position) {
        Position existing = positionMapper.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("职位不存在");
        }
        Position sameName = positionMapper.findByName(position.getName());
        if (sameName != null && !sameName.getId().equals(id)) {
            throw new IllegalArgumentException("职位名称已存在");
        }
        position.setId(id);
        positionMapper.update(position);
        return positionMapper.findById(id);
    }

    @Override
    public void delete(Long id) {
        Position existing = positionMapper.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("职位不存在");
        }
        long empCount = employeeMapper.countByPositionName(existing.getName());
        if (empCount > 0) {
            throw new IllegalArgumentException("该职位下还有 " + empCount + " 名员工，无法删除");
        }
        positionMapper.deleteById(id);
    }
}
