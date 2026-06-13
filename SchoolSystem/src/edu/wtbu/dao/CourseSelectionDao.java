package edu.wtbu.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

public interface CourseSelectionDao {

	int addSelection(Map<String, Object> params);

	boolean checkSelectionExists(@Param("studentNo") String studentNo, @Param("courseNo") String courseNo);

	HashMap<String, Object> getSelectionById(int id);

	int updateSelectionStatus(@Param("id") int id, @Param("status") int status);

	List<HashMap<String, Object>> findSelection(@Param("params") Map<String, Object> params,
			@Param("offset") int offset, @Param("pageSize") int pageSize);

	int countSelection(Map<String, Object> params);

	boolean checkStudentExists(String studentNo);

	boolean checkCourseExists(String courseNo);
}
