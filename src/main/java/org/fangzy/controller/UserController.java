package org.fangzy.controller;

import jakarta.validation.Valid;
import org.fangzy.dto.LoginRequest;
import org.fangzy.dto.RegisterRequest;
import org.fangzy.pojo.User;
import org.fangzy.result.Result;
import org.fangzy.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result login(@Valid @RequestBody LoginRequest req){
        return Result.success(userService.login(req));
    }

    @PostMapping("/register")
    public Result register(@Valid @RequestBody RegisterRequest req){

        User user = userService.findByUsername(req.getUsername());
        if(user == null){
            return Result.error("此用户已经存在");
        }

        if (userService.existsByEmail(req.getEmail())){
            return Result.error("邮箱已经存在");
        }
        //验证码比对



        return Result.success(userService.insert(req));
    }

    @GetMapping("/test")
    public Result test(){


        return Result.success("hello");
    }

}
