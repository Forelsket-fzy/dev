package org.fangzy.service;

import jakarta.validation.Valid;
import org.fangzy.dto.LoginRequest;
import org.fangzy.dto.RegisterRequest;
import org.fangzy.pojo.User;
import com.baomidou.mybatisplus.extension.service.IService;
import org.fangzy.security.LoginUser;

import java.util.Map;

/**
* @author f1805
* @description 针对表【user(用户表)】的数据库操作Service
* @createDate 2026-02-09 15:40:20
*/
public interface UserService {

    Map<String,String> login(LoginRequest req);


    User findByUsername(String username);

    boolean existsByEmail(String email);

    Map<String,String> insert(@Valid RegisterRequest req);
}
