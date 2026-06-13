package edu.wtbu.service;

import edu.wtbu.pojo.Result;

public interface UserService {

	Result login(String role, String userNo, String password);
}
