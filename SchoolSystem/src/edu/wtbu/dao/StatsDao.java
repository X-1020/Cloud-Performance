package edu.wtbu.dao;

import java.util.HashMap;
import java.util.List;

import org.apache.ibatis.annotations.Param;

public interface StatsDao {

	List<HashMap<String, Object>> getStudentGrades(@Param("studentNo") String studentNo);

	boolean checkStudentExists(@Param("studentNo") String studentNo);

	List<HashMap<String, Object>> getClassGradesByName(@Param("className") String className);
}
