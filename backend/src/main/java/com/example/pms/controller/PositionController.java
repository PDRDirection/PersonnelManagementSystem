package com.example.pms.controller;

import com.example.pms.common.PageResult;
import com.example.pms.common.Result;
import com.example.pms.dto.PositionRequest;
import com.example.pms.entity.Position;
import com.example.pms.service.PositionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/positions")
public class PositionController {

    private final PositionService positionService;

    public PositionController(PositionService positionService) {
        this.positionService = positionService;
    }

    @GetMapping
    public Result<?> page(@RequestParam(required = false) String keyword,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size) {
        PageResult<Position> data = positionService.page(keyword, page, size);
        return Result.ok(data);
    }

    @GetMapping("/all")
    public Result<?> all() {
        return Result.ok(positionService.listAll());
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody PositionRequest req) {
        Position p = new Position();
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        return Result.ok(positionService.create(p));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody PositionRequest req) {
        Position p = new Position();
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        return Result.ok(positionService.update(id, p));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        positionService.delete(id);
        return Result.ok(null);
    }
}
