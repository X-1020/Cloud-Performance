package edu.wtbu.service;

import java.util.Map;

import edu.wtbu.pojo.Result;

public interface TeacherService {

	Result addTeacher(Map<String, Object> params);

	Result findTeacher(Map<String, Object> params, int startPage, int pageSize);

	Result updateTeacher(Map<String, Object> params);

	Result deleteTeacher(int id);
}
