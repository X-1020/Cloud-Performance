package edu.wtbu.service;

import java.util.Map;

import edu.wtbu.pojo.Result;

public interface CourseService {

	Result addCourse(Map<String, Object> params);

	Result findCourse(Map<String, Object> params, int startPage, int pageSize);

	Result updateCourse(Map<String, Object> params);

	Result deleteCourse(String courseNo);
}
