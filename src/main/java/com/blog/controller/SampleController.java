package com.blog.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.blog.domain.SampleDto;
import com.blog.domain.SampleUser;

@Controller
@RequestMapping("/sample")
public class SampleController {

	@GetMapping("")
	public void basic() {
		System.out.println("basic Method ...");
	}
	
	@GetMapping("/ex01")
	public void ex01(Model model) { // Model 속성에 담아서 forward한 후 html로 출력하고 싶을 때
		System.out.println("ex01 ...");
	}
	
	// localhost:8089/sample/ex02?name=hong&age=500
	@GetMapping("/ex02")
	public void ex02(SampleDto dto, Model model) {
		// System.out.println("name : " + dto.getName());
		// System.out.println("age  : " + dto.getAge());
		model.addAttribute("viewDto", dto);
	}
	
	// localhost:8089/sample/ex03?name=park&age=222
	@GetMapping("/ex03")
	public String ex03(
			@RequestParam("name") String name,
			@RequestParam("age") int age,
			Model model) {
		// Controller에서 Method의 return type : void 이면 요청한 주소의 html을 바로 찾아가라
		System.out.println("age  : " + age);
		System.out.println("name : " + name);
		
		SampleDto dto = new SampleDto();
		dto.setAge(age);
		dto.setName(name);
		
		model.addAttribute("viewDto", dto);
		return "/sample/ex02";
	}
	
	// List, Array Processing
	// localhost:8089/sample/ex04?ids=111&ids=222&ids=333
	@GetMapping("/ex04")
	public String ex04(@RequestParam("ids") ArrayList<Integer> ids) {
		for(int i = 0; i < ids.size(); i++) {
			System.out.printf("ids[%d] : %d\n", i, ids.get(i));
		}
		return "/sample/list";
	}
	
	// localhost:8089/sample/ex05?name=hong&age=500&regdate=2026/01/23
	@GetMapping("/ex05")
	public String ex05(SampleDto dto) {
		// 자동으로 객체를 생성하고 url을 통해서 파라미터 데이터가 DTO변수와 같을경우 자동으로 저장
		System.out.println("dto : " + dto);
		return "/sample/ex05";
	}
	
	@GetMapping("/write")
	public String memberWrite(SampleDto dto) { // Controller 에서만, String은 문자열 리턴이 아님
		return "sample/sampleForm";
	}
	
	@PostMapping("/write")
	public void memberInsert(SampleDto dto) {
		System.out.println("age  :" + dto.getAge());
		System.out.println("name :" + dto.getName());
	}
	
	@GetMapping("/morning")
	public String home(Model model) {
		model.addAttribute("message", "good morning");
		model.addAttribute("name", "홍길동");
		return "/sample/home";
	}
	
	@GetMapping("/variable")
	public String variable(Model model) {
		model.addAttribute("message", "hello");
		model.addAttribute("price", 10000);
		model.addAttribute("quantity", 3);
		
		SampleUser user = new SampleUser(1L, "홍길동", 25, "hong@email.com", "user", true);
		model.addAttribute("user", user);
		
		return "/sample/variable";
	}
	
	@GetMapping("/messages")
	public String messages(Model model) {
		SampleUser user = new SampleUser(1L, "홍길동", 25, "hong@email.com", "user", true);
		model.addAttribute("user", user);
		
		return "sample/messages";
	}
	
	@GetMapping("/link")
	public String link(Model model) {
		model.addAttribute("message", "hello");
		model.addAttribute("price", 10000);
		model.addAttribute("quantity", 3);
		model.addAttribute("keyword", "자바");
		model.addAttribute("page", "3");
		
		SampleUser user = new SampleUser(1L, "홍길동", 25, "hong@email.com", "user", true);
		model.addAttribute("user", user);
		
		return "sample/link";
	}
	
	@GetMapping("/condition")
	public String condition(Model model) {
		SampleUser suser = new SampleUser();
		suser.setId(1L);
		suser.setName("홍길동");
		suser.setAge(22);
		suser.setRole("ADMIN");
		suser.setActive(true);
		
		model.addAttribute("user", suser);
		model.addAttribute("message", "say i love you");
		
		List<String> items = Arrays.asList("사과", "바나나", "오렌지");
		model.addAttribute("items", items);
		
		List<SampleUser> users = Arrays.asList(
				new SampleUser(1L, "홍길동", 200, "hong@email.com", "ADMIN", true),
				new SampleUser(2L, "박길동", 100, "park@email.com", "USER", true),
				new SampleUser(3L, "최길동", 300, "choi@email.com", "USER", true)
				);
		model.addAttribute("users", users);
		
		Map<String, Integer> map = new HashMap<>();
		map.put("apple", 1000);
		map.put("banana", 1500);
		map.put("orange", 3000);
		model.addAttribute("map", map);
		
		model.addAttribute("title", "자바야");
		model.addAttribute("canSubmit", true);
		model.addAttribute("active", true);
		model.addAttribute("error", true);
		model.addAttribute("agreed", true);
		
		return "/sample/condition";
	}
	
	@GetMapping("/users")
	public String list(Model model) {
		List<SampleUser> users = Arrays.asList(
				SampleUser.builder()
					.id(1L)
					.name("김장수")
					.age(25)
					.email("java@shop.com")
					.role("ADMIN")
					.active(true)
					.build(),
				SampleUser.builder()
					.name("홍철수")
					.id(2L)
					.active(false)
					.email("java02@shop.com")
					.role("USER")
					.age(30)
					.build()
				);
		model.addAttribute("users", users);
		model.addAttribute("totalCount", users.size());
		model.addAttribute("menu", "users");
		
		return "sample/list";
	}
	
	// 사용자 상세 페이지 localhost:8089/sample/2
	@GetMapping("/{id}")
	public String detail(@PathVariable("id") Long id, Model model) {
		SampleUser user = SampleUser.builder()
				.name("홍철수")
				.id(2L)
				.active(false)
				.email("java02@shop.com")
				.role("USER")
				.age(30)
				.build();
		
		model.addAttribute("user", user);
		model.addAttribute("menu", "users");
		
		return "sample/detail";
	}
	
	@GetMapping("/register")
	public String form(Model model) {
		model.addAttribute("user", new SampleUser());  // 빈 객체 생성
		model.addAttribute("menu", "register");
		return "sample/form";
	}
	
	@PostMapping("/register")
    public String submit(@ModelAttribute SampleUser user, Model model) {
        // 실제로는 DB에 저장
        // userRepository.save(user);
        
        // ID 자동 생성 (실제로는 DB에서 자동 증가)
        user.setId(System.currentTimeMillis());
        
        // 결과 페이지에 전달
        model.addAttribute("user", user);
        model.addAttribute("menu", "register");
        
        return "sample/result";
	}
	
	
}
