package com.blog.service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.blog.domain.Student;
import com.blog.mapper.StudentMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentService {

   //주입 : StudentService 에서 StudentMapper 를 사용하겠다
   //라고 주입해준다
   
   private final StudentMapper studentMapper;
   
   @Value("${file.upload.path}")
   private String uploadPath;
   
   //생성자를 직접 만들어
   
//   public StudentService(StudentMapper studentMapper) {
//      this.studentMapper = studentMapper;
//   }
   
   /*
    * 학생추가 메서드
    */
   public void addStudent(Student student) {
      studentMapper.ainsertStuent(student);
   }
   
   /*
    * 모든 학생 검색 메서드
    */
   
   public List<Student> getAllStudents() {
      List<Student> list = studentMapper.aselectAllStudents();
      return list;
      
   }
   //학생 한명 검색
   public Student getStudentById(Integer id) {
      //Student student = studentMapper.selectStudentById(id);
      return studentMapper.aselectStudentById(id);
   }
   
   //학생수정
   public void modifyStudent(Student student) {
      studentMapper.aupdateStudent(student);
   }
   
   //학생삭제
   public void removeStudent(Integer id) {
      studentMapper.adeleteStudent(id);
   }
   
   //학생 추가 + 파일 업로드
   
   public void addStudentWithFile(Student student, MultipartFile file) throws Exception {
      if(file != null && !file.isEmpty()) {
         saveFileToStudent(student, file);
      }
      studentMapper.ainsertStuent(student);
   }
   
   private void saveFileToStudent(Student student, MultipartFile file) throws Exception {
      //업로드 디렉토리 생성
      File uploadDir = new File(uploadPath);
      //파일이나 폴더의 경로를 객체로 표현
      if(!uploadDir.exists()) {
         uploadDir.mkdirs();
      }
      //유니크한 파일명 생성(UUID+원본명)
      String originalName = file.getOriginalFilename();
      String uniqueName = UUID.randomUUID() + "_" + originalName;
      
      //파일 저장
      Path savePath = Paths.get(uploadPath, uniqueName);
      //Path :  파일이나 폴더의 경로를 객체로 표현
      //Files.copy(file.getInputStream(), savePath);
      file.transferTo(savePath.toFile());
      
      //Student 객체에 파일 정보 세팅
      student.setFilePath(savePath.toString());
      student.setFileName(originalName);
      student.setFileSize(file.getSize());
      
   }
   
// 학생 수정 + 파일 (기존 파일 있으면 덮어쓰기 로직 등)
   public void modifyStudentWithFile(Student student, MultipartFile file) throws Exception {
       // 1. 새 파일이 들어왔다면 업로드 진행
       if (file != null && !file.isEmpty()) {
           
           // (선택사항) 기존 파일 삭제 로직을 여기에 넣을 수도 있음
           // Student oldStudent = studentMapper.aselectStudentById(student.getId());
           // if(oldStudent.getFilePath() != null) { ... 파일 삭제 ... }

           saveFileToStudent(student, file); // 기존에 만들어둔 private 메서드 재사용
       }
       
       // 2. DB 업데이트 실행
       studentMapper.aupdateStudent(student);
   }
   
}