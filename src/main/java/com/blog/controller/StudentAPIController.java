package com.blog.controller;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.blog.domain.Student;
import com.blog.service.StudentService;

import lombok.AllArgsConstructor;

@Controller //요청 받으면 ->JSON으로 응답하는 콘트롤러(@Controller + @ResponseBody)
@RequestMapping("/student")
@AllArgsConstructor
public class StudentAPIController {

   //서비스주입
   private final StudentService studentService;
   
   @GetMapping("/api")
    public String studentPage() {
        return "student/list"; // templates/student/list.html
    }
   
   @PostMapping("/api/insert")
   @ResponseBody
   public Student createStudent(@RequestBody Student student) {
       studentService.addStudent(student);
       return student; // ⭐ JSON으로 반환
   }
   
   @PostMapping(value="/api/file/insert", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
   @ResponseBody
   public ResponseEntity<Student> createStudentWithFile (
         @ModelAttribute Student student,
         @RequestPart(value = "file", required = false) MultipartFile file
         ) {
      
      try {
         studentService.addStudentWithFile(student, file);
         return ResponseEntity.status(HttpStatus.CREATED).body(student);
      } catch (Exception e) {
         e.printStackTrace();
         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
      }
      
   }
   
   /*
    * 모든 학생조회
    * http://localhost/student/list
    */
   
   @GetMapping("/api/list")
   @ResponseBody
   public List<Student> getAllStudents() {
      List<Student> list = studentService.getAllStudents();
      return list;
   }
   
   @GetMapping("/file/image/{id}")
   public ResponseEntity<Resource> showImage(@PathVariable("id") int id) throws Exception {

       Student student = studentService.getStudentById(id);
       
       
       if (student == null) {
           return ResponseEntity.notFound().build();
       }
       
       
       if (student.getFilePath() == null) {
           return ResponseEntity.notFound().build();
       }

       File file = new File(student.getFilePath());
       if (!file.exists()) {
           return ResponseEntity.notFound().build();
       }

       Resource resource = new FileSystemResource(file);

       return ResponseEntity.ok()
               .header(HttpHeaders.CONTENT_TYPE, Files.probeContentType(file.toPath()))
               .body(resource);
   }

   
   /*
    *postman 으로 테스트 할때 http://localhost/student/postmanlist
    *@ResponseBody : 자바객체를 -> JSON으로 변환
    *@RequestBody : JSON - > java 변환
    *@RestController : Controller + ResponseBody 
    */
   
   @GetMapping("/api/postmanlist")
   public List<Student> getAllStudentsPostman(Model model) {
      List<Student> list = studentService.getAllStudents();
      model.addAttribute("list",list);
      return list;
   }
   
   /*
    * 특정 학생조회
    * url : http://localhost:8089/student/2
    * @PathVariable : URL 경로의 {id}값을 파라미터로 받음
    * 
    * 결과는 Student 객체를 JSON 데이터 형식으로 변환하여 보내진다. 왜?? @RestController 때문에
    */
   
   @GetMapping("/api/{id}")
   @ResponseBody //Student 객체가 JSON 데이터 변환해서 클라이언트로 보내준다
   public Student getStudent(@PathVariable("id") Integer id) {
      return studentService.getStudentById(id);
   }
   
   /*
    * 학생 수정
    * localhost:8089/student/2
    * 요청 body : 수정할 정보가 담긴 JSON
    */
   
   @PutMapping(value = "/api/file/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
   @ResponseBody
   public ResponseEntity<Student> updateStudentWithFile(
           @PathVariable("id") Integer id,
           @ModelAttribute Student student,
           @RequestPart(value = "file", required = false) MultipartFile file
   ) {
       try {
           student.setId(id);
           // 서비스에 '수정 + 파일업로드' 메서드가 필요합니다. (아래 2번 참조)
           studentService.modifyStudentWithFile(student, file); 
           return ResponseEntity.ok(student);
       } catch (Exception e) {
           e.printStackTrace();
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
       }
   }
   
   /*
    * 학생삭제
    * URL : localhost:8089/student/1
    */
   
   @DeleteMapping("/api/file/{id}") // 경로 수정됨 (/api -> /api/file)
   @ResponseBody
   public String deleteStudent(@PathVariable("id") Integer id) {
      studentService.removeStudent(id);
      return " - 학생이 삭제 되었습니다.";
   }
   
   /*
    * 핵샘 개념 정리
    * MyBatis 의 역활 : SQL을 자바코드에서 분리하여 XML로 관리 
    * Mapper 인터페이스 : SQL을 호출하는 메서드 정의
    * Mapper XML : 실제 SQL 쿼리 작성
    * #{변수} : PreparedStatement 방식으로 안전하게 값 바인딩
    * @Mppper : Spring이 자동으로 구현체 생성
    */
}
