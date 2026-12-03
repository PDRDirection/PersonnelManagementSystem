package com.example.pms.mapper;

import com.example.pms.entity.LeaveRequest;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface LeaveRequestMapper {

    List<LeaveRequest> findPage(@Param("employeeKeyword") String employeeKeyword,
                                @Param("status") String status,
                                @Param("offset") int offset,
                                @Param("size") int size);

    long count(@Param("employeeKeyword") String employeeKeyword,
               @Param("status") String status);

    LeaveRequest findById(@Param("id") Long id);

    void insert(LeaveRequest leave);

    void update(LeaveRequest leave);

    void updateStatus(@Param("id") Long id,
                      @Param("status") String status,
                      @Param("remark") String remark);

    void deleteById(@Param("id") Long id);
}
