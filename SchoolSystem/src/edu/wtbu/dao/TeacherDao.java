package edu.wtbu.dao;

import java.util.HashMap;
import java.util.List;

import org.apache.ibatis.annotations.Param;

public interface TeacherDao {

	int addTeacher(HashMap<String, Object> params);

	List<HashMap<String, Object>> findTeacher(@Param("params") HashMap<String, Object> params, @Param("offset") int offset, @Param("pageSize") int pageSize);

	int countTeacher(HashMap<String, Object> params);

	boolean checkTeacherNoExists(@Param("teacherNo") String teacherNo, @Param("excludeId") Integer excludeId);

	HashMap<String, Object> getTeacherById(int id);

	int updateTeacher(HashMap<String, Object> params);

	boolean checkCourseExists(@Param("teacherId") int teacherId);

	int deleteTeacher(int id);
}
