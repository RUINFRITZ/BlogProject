package com.blog.mapper;

import com.blog.domain.User;
import org.apache.ibatis.annotations.Mapper;

/*
 * UserMapper 인터페이스
 * - 사용자 정보 조회
 */
@Mapper
public interface UserMapper {
    
    /*
     * 사용자명으로 사용자 조회
     * @param username 사용자명
     * @return User 객체
     */
    User findByUsername(String username);
    
    /*
     * 사용자 추가 (회원가입)
     * @param user 사용자 객체
     */
    void insertUser(User user);
    
    /*
     * 사용자명 중복 확인
     * @param username 사용자명
     * @return 존재하면 1, 없으면 0
     */
    int existsByUsername(String username);
}