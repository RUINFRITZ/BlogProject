package com.blog.domain;

import lombok.Data;

@Data
public class Student {
	// NULL을 허용하기 위해서 Object 사용
	private Integer id; // INT auto_increment PRIMARY KEY,
    private String name; // VARCHAR(50) NOT NULL,
    private Integer age; // INT NOT NULL,
    private String major; // VARCHAR(50)

    private String filePath;
    private String fileName;
    private Long fileSize;
}
