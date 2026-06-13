package edu.wtbu.service;

import java.util.Map;

import edu.wtbu.pojo.Result;

public interface ClassService {

	Result addClass(Map<String, Object> params);

	Result findClass(Map<String, Object> params, int startPage, int pageSize);

	Result findAllClass();

	Result updateClass(Map<String, Object> params);

	Result deleteClass(int id);
}
