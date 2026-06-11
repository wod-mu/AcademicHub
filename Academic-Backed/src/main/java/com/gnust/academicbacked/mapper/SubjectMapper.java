package com.gnust.academicbacked.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gnust.academicbacked.pojo.entity.Subject;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SubjectMapper extends BaseMapper<Subject> {

    @Select("select * from subject order by sort_order")
    List<Subject> getSubjectList();

    @Select("select * from subject where name = #{name}")
    Subject selectSubjectByName(String name);

    @Insert("insert into subject(name, parent_id, sort_order) values(#{name}, #{parentId}, #{sortOrder})")
    void addSubject(Subject subject);

    @Select("select * from subject where id = #{id}")
    Subject selectSubjectById(Integer id);

    @Insert("update subject set name = #{name}, parent_id = #{parentId}, sort_order = #{sortOrder} where id = #{id}")
    void updateSubjectById(Subject subject);

    @Delete("delete from subject where id = #{id}")
    void deleteSubjectById(Integer id);

    @Select("<script>" +
            "SELECT id, name, parent_id, sort_order FROM subject " +
            "WHERE id IN " +
            "<foreach collection='subjectIds' item='id' open='(' close=')' separator=','>#{id}</foreach>" +
            " ORDER BY sort_order ASC" +
            "</script>")
    List<Subject> selectByIdsOrdered(@Param("subjectIds") List<Integer> subjectIds);

}
