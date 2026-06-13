package edu.wtbu.service;

import java.util.Map;

import edu.wtbu.pojo.Result;

public interface CourseSelectionService {

	Result selectCourse(Map<String, Object> params);

	Result cancelSelection(int id);

	Result registerSelection(int id);

	Result findSelection(Map<String, Object> params, int startPage, int pageSize);
}
