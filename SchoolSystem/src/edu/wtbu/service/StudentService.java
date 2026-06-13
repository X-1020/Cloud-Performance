package edu.wtbu.service;

import java.util.Map;

import edu.wtbu.pojo.Result;

public interface StudentService {

	Result addStudent(Map<String, Object> params);

	Result findStudent(Map<String, Object> params, int startPage, int pageSize);

	Result updateStudent(Map<String, Object> params);

	Result deleteStudent(int id);

	Result getStudentInfo(String studentNo);
}
