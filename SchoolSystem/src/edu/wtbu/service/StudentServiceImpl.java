package edu.wtbu.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import edu.wtbu.dao.StudentDao;
import edu.wtbu.pojo.Page;
import edu.wtbu.pojo.Result;

@Service
public class StudentServiceImpl implements StudentService {

	@Resource
	private StudentDao studentDao;

	@Override
	public Result addStudent(Map<String, Object> params) {
		try {
			String student_no = (String) params.get("StudentNo");
			String name = (String) params.get("name");
			Object genderObj = params.get("gender");
			String birth_date = (String) params.get("BirthDate");
			String enroll_date = (String) params.get("EnrollDate");
			String phone = (String) params.get("phone");
			Object class_idObj = params.get("ClassId");

			if (student_no == null || student_no.trim().isEmpty()) {
				return new Result("fail", "学号不能为空");
			}
			if (name == null || name.trim().isEmpty()) {
				return new Result("fail", "姓名不能为空");
			}
			if (genderObj == null) {
				return new Result("fail", "性别不能为空");
			}
			if (birth_date == null || birth_date.trim().isEmpty()) {
				return new Result("fail", "出生日期不能为空");
			}
			if (enroll_date == null || enroll_date.trim().isEmpty()) {
				return new Result("fail", "入学日期不能为空");
			}
			if (class_idObj == null) {
				return new Result("fail", "班级不能为空");
			}

			if (!student_no.matches("^\\d{10}$")) {
				return new Result("fail", "学号格式不正确，应为10位数字");
			}

			boolean exists = studentDao.checkStudentNoExists(student_no, null);
			if (exists) {
				return new Result("fail", "学号已存在");
			}

			int classId = Integer.parseInt(class_idObj.toString());
			boolean classExists = studentDao.checkClassExists(classId);
			if (!classExists) {
				return new Result("fail", "班级不存在");
			}

			HashMap<String, Object> paramMap = new HashMap<String, Object>();
			paramMap.put("StudentNo", student_no);
			paramMap.put("name", name);
			paramMap.put("gender", Integer.parseInt(genderObj.toString()));
			paramMap.put("BirthDate", birth_date);
			paramMap.put("EnrollDate", enroll_date);
			paramMap.put("phone", phone);
			paramMap.put("ClassId", classId);
			paramMap.put("Password", "123123");

			int rows = studentDao.addStudent(paramMap);
			if (rows > 0) {
				return new Result("success", "添加成功");
			} else {
				return new Result("fail", "添加失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result findStudent(Map<String, Object> params, int startPage, int pageSize) {
		try {
			int total = studentDao.countStudent(params);
			int offset = (startPage - 1) * pageSize;
			List<HashMap<String, Object>> list = studentDao.findStudent(params, offset, pageSize);
			Page page = new Page(total, startPage, pageSize);
			HashMap<String, Object> data = new HashMap<String, Object>();
			data.put("page", page);
			data.put("list", list);
			return new Result("success", data);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result updateStudent(Map<String, Object> params) {
		try {
			Object idObj = params.get("id");
			if (idObj == null) {
				return new Result("fail", "学生ID不能为空");
			}
			int id = Integer.parseInt(idObj.toString());

			HashMap<String, Object> student = studentDao.getStudentById(id);
			if (student == null) {
				return new Result("fail", "学生不存在");
			}

			String student_no = (String) params.get("StudentNo");
			if (student_no != null && !student_no.trim().isEmpty()) {
				if (!student_no.matches("^\\d{10}$")) {
					return new Result("fail", "学号格式不正确，应为10位数字");
				}
				boolean exists = studentDao.checkStudentNoExists(student_no, id);
				if (exists) {
					return new Result("fail", "学号已存在");
				}
			}

			Object class_idObj = params.get("ClassId");
			if (class_idObj != null) {
				int classId = Integer.parseInt(class_idObj.toString());
				boolean classExists = studentDao.checkClassExists(classId);
				if (!classExists) {
					return new Result("fail", "班级不存在");
				}
			}

			HashMap<String, Object> paramMap = new HashMap<String, Object>();
			paramMap.put("id", id);

			String name = (String) params.get("name");
			if (name != null && !name.trim().isEmpty()) {
				paramMap.put("name", name);
			}

			Object genderObj = params.get("gender");
			if (genderObj != null) {
				paramMap.put("gender", Integer.parseInt(genderObj.toString()));
			}

			String birth_date = (String) params.get("BirthDate");
			if (birth_date != null && !birth_date.trim().isEmpty()) {
				paramMap.put("BirthDate", birth_date);
			}

			String enroll_date = (String) params.get("EnrollDate");
			if (enroll_date != null && !enroll_date.trim().isEmpty()) {
				paramMap.put("EnrollDate", enroll_date);
			}

			String phone = (String) params.get("phone");
			if (phone != null && !phone.trim().isEmpty()) {
				paramMap.put("phone", phone);
			}

			if (student_no != null && !student_no.trim().isEmpty()) {
				paramMap.put("StudentNo", student_no);
			}

			if (class_idObj != null) {
				paramMap.put("ClassId", Integer.parseInt(class_idObj.toString()));
			}

			int rows = studentDao.updateStudent(paramMap);
			if (rows > 0) {
				return new Result("success", "更新成功");
			} else {
				return new Result("fail", "更新失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result deleteStudent(int id) {
		try {
			HashMap<String, Object> student = studentDao.getStudentById(id);
			if (student == null) {
				return new Result("fail", "学生不存在");
			}

			String studentNo = (String) student.get("StudentNo");
			boolean selectionExists = studentDao.checkSelectionExists(studentNo);
			if (selectionExists) {
				return new Result("fail", "该学生有关联选课记录，不可删除");
			}

			boolean gradeExists = studentDao.checkGradeExists(studentNo);
			if (gradeExists) {
				return new Result("fail", "该学生有关联成绩记录，不可删除");
			}

			int rows = studentDao.deleteStudent(id);
			if (rows > 0) {
				return new Result("success", "删除成功");
			} else {
				return new Result("fail", "删除失败");
			}
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}

	@Override
	public Result getStudentInfo(String studentNo) {
		try {
			if (studentNo == null || studentNo.trim().isEmpty()) {
				return new Result("fail", "学号不能为空");
			}
			HashMap<String, Object> student = studentDao.getStudentByNo(studentNo);
			if (student == null) {
				return new Result("fail", "学生不存在");
			}
			return new Result("success", student);
		} catch (Exception e) {
			return new Result("error", "系统异常");
		}
	}
}
