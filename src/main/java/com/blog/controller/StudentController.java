package com.blog.controller;

import java.util.List;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.blog.domain.Student;
import com.blog.service.StudentService;

import lombok.AllArgsConstructor;

@RestController // 요청 받으면 JSON으로 응답하는 @Controller + @ResponseBody
@AllArgsConstructor
@RequestMapping("/student")
public class StudentController {

	// 서비스 주입
	private final StudentService studentService;
	
	@PostMapping("/insert") // localhost:8089/student/insert
	public String createStudent(@RequestBody Student student) {
		studentService.addStudent(student);
		
		return " - INSERT Complete (JSON) ID : " + student.getId();
		// RestController : return type String이면 문자열을 클라이언트로 보낸다.
		// Controller     : return type String이면 .html을 실행한다.
	}
	
	/*
	 * 모든 학생 조회 http://localhost:8089/student/list
	 * @ResponseBody : Java Object -> JSON 변환
	 * @RequestBody  : JSON -> Java Object 변환
	 * @RestController : Controller + ResponseBody 
	 */
	@GetMapping("/list")
	// @ResponseBody
	public List<Student> getAllStudents(Model model) {
		List<Student> list = studentService.getAllStudents();
		model.addAttribute("list", list);
		
		return list;
	}
	
	/*
	 * 특정 학생 조회 http://localhost:8089/student/2
	 * @PathVariable : URL 경로의 {id}값을 파라미터로 받음
	 */
	@GetMapping("/{id}")
	public Student getStudentById(@PathVariable("id") Integer id, Model model) {
		Student std = studentService.getStudentById(id);
		model.addAttribute(std);
		return std;
	}
	
//	@PostMapping("/update")
//	public String updateStudent(Student student) {
//		studentService.modifyStudent(student);
//		
//		return "student/list";
//	}
	
	@PutMapping("/{id}")
	public String updateStudent(@PathVariable("id") Integer id, @RequestBody Student student) {
		student.setId(id);
		studentService.modifyStudent(student);
		
		return " - UPDATE Complete";
	}
	
//	@PostMapping("/delete")
//	public String deleteStudent(@RequestParam("id") Integer id) {
//		studentService.removeStudent(id);
//		
//		return " - DELETE COMPLETE";
//	}
	
	// 학생 삭제 http://localhost:8089/student/1
	@DeleteMapping("/{id}")
	public String deleteStudent(@PathVariable("id") Integer id) {
		studentService.removeStudent(id);
		
		return " - 학생이 삭제 되었습니다.";
	}
	
	/*
	 * 학생 개념 정리
	 * MyBatis의 역할 : SQL을 Java Code에서 분리하여 XML로 관리
	 * Mapper Interface : SQL을 호출하는 Method 정의
	 * Mapper XML : 실제 SQL 쿼리 작성
	 * #{변수} : PreparedStatement 방식으로 안전하게 값 바인딩
	 * @Mapper : Spring이 자동으로 구현체 생성 
	 */
	
}
