package org.fangzy.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.fangzy.dto.LoginRequest;
import org.fangzy.dto.RegisterRequest;
import org.fangzy.mapper.UserMapper;
import org.fangzy.pojo.User;
import org.fangzy.security.LoginUser;
import org.fangzy.service.UserService;
import org.fangzy.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;

/**
* @author f1805
* @description 针对表【user(用户表)】的数据库操作Service实现
* @createDate 2026-02-09 15:40:20
*/
@Service
public class UserServiceImpl implements UserService {


    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private UserMapper userMapper;

    @Override
    public Map<String, String> login(LoginRequest req) {

        //AuthenticationManager进行认证
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        //将认证信息存入SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);
        //获取用户信息
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();

        //生成JWT令牌
        if (loginUser != null) {
            String token = JwtUtil.generateToken(loginUser.getId(), loginUser.getUsername());
            return Map.of("token", token);
        }

        return null;
    }

    //添加用户返回token
    @Override
    public Map<String, String> insert(RegisterRequest req) {
        //明文密码 加密
        String encode = new BCryptPasswordEncoder().encode(req.getPassword());

        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(encode);
        user.setEmail(req.getEmail());

        Integer id = userMapper.insert(user);
        System.out.println(id);
        //将新用户储存在缓存中



        return Map.of();
    }



    @Override
    public User findByUsername(String username){
        return userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, username));
    }

    @Override
    public boolean existsByEmail(String email) {
        return userMapper.existsByEmail(email) == null;
    }



}




