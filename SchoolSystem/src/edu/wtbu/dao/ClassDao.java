package edu.wtbu.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

public interface ClassDao {

	int addClass(Map<String, Object> params);

	List<HashMap<String, Object>> findClass(@Param("params") Map<String, Object> params, @Param("offset") int offset,
			@Param("pageSize") int pageSize);

	int countClass(Map<String, Object> params);

	List<HashMap<String, Object>> findAllClass();

	boolean checkClassNameExists(@Param("className") String className, @Param("excludeId") Integer excludeId);

	HashMap<String, Object> getClassById(int id);

	int updateClass(Map<String, Object> params);

	boolean checkStudentExists(int classId);

	int deleteClass(int id);
}
