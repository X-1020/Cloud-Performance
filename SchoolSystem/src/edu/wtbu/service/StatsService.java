package edu.wtbu.service;

import edu.wtbu.pojo.Result;

public interface StatsService {

	Result studentGradeStats(String studentNo);

	Result classGradeStats(String className);
}
