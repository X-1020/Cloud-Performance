package edu.wtbu.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

public interface StudentDao {

	int addStudent(Map<String, Object> params);

	List<HashMap<String, Object>> findStudent(@Param("params") Map<String, Object> params, @Param("offset") int offset, @Param("pageSize") int pageSize);

	int countStudent(Map<String, Object> params);

	boolean checkStudentNoExists(@Param("studentNo") String studentNo, @Param("excludeId") Integer excludeId);

	HashMap<String, Object> getStudentById(int id);

	int updateStudent(Map<String, Object> params);

	boolean checkSelectionExists(@Param("studentNo") String studentNo);

	boolean checkGradeExists(@Param("studentNo") String studentNo);

	int deleteStudent(int id);

	boolean checkClassExists(@Param("classId") int classId);

	HashMap<String, Object> getStudentByNo(@Param("studentNo") String studentNo);
}
