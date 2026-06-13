package edu.wtbu.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

public interface GradeDao {

	int addGrade(Map<String, Object> params);

	boolean checkGradeExists(@Param("studentNo") String studentNo, @Param("courseNo") String courseNo);

	int checkSelectionStatus(@Param("studentNo") String studentNo, @Param("courseNo") String courseNo);

	HashMap<String, Object> getGradeById(int id);

	int updateGrade(Map<String, Object> params);

	List<HashMap<String, Object>> findGrade(@Param("params") Map<String, Object> params, @Param("offset") int offset,
			@Param("pageSize") int pageSize);

	int countGrade(Map<String, Object> params);

	boolean checkStudentExists(String studentNo);

	boolean checkCourseExists(String courseNo);
}
