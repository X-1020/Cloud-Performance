package edu.wtbu.service;

import java.util.Map;

import edu.wtbu.pojo.Result;

public interface GradeService {

	Result addGrade(Map<String, Object> params);

	Result findGrade(Map<String, Object> params, int startPage, int pageSize);

	Result updateGrade(Map<String, Object> params);
}
