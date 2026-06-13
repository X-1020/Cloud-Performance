package edu.wtbu.dao;

import java.util.HashMap;
import java.util.List;

import org.apache.ibatis.annotations.Param;

public interface UserDao {

	List<HashMap<String, Object>> teacherLogin(@Param("teacherNo") String teacherNo, @Param("password") String password);

	boolean teacherExists(@Param("teacherNo") String teacherNo);

	List<HashMap<String, Object>> studentLogin(@Param("studentNo") String studentNo, @Param("password") String password);

	boolean studentExists(@Param("studentNo") String studentNo);
}
