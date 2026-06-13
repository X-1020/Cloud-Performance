package edu.wtbu.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

public interface CourseDao {

	int addCourse(Map<String, Object> params);

	List<HashMap<String, Object>> findCourse(@Param("params") Map<String, Object> params, @Param("offset") int offset,
			@Param("pageSize") int pageSize);

	int countCourse(Map<String, Object> params);

	boolean checkCourseNoExists(@Param("courseNo") String courseNo);

	HashMap<String, Object> getCourseByNo(@Param("courseNo") String courseNo);

	int updateCourse(Map<String, Object> params);

	boolean checkSelectionExists(@Param("courseNo") String courseNo);

	boolean checkGradeExists(@Param("courseNo") String courseNo);

	int deleteCourse(@Param("courseNo") String courseNo);

	boolean checkTeacherExists(@Param("teacherNo") String teacherNo);
}
