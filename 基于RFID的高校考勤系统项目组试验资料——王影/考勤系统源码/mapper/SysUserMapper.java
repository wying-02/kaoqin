package com.kaoqin.mapper;

import com.kaoqin.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysUserMapper {
    SysUser selectById(Long id);
    List<SysUser> selectList();
    void insert(SysUser user);
    void updateById(SysUser user);
    void deleteById(Long id);
    SysUser selectOneByUsername(String username);
    List<SysUser> selectByRole(String role);
    SysUser selectByRfidCard(String rfidCard);
    SysUser selectByStudentNo(String studentNo);
    SysUser selectByUsername(String username);
}
