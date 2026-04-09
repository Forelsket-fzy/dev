package org.fangzy.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.checkerframework.checker.units.qual.A;
import org.fangzy.mapper.UserMapper;
import org.fangzy.pojo.Role;
import org.fangzy.pojo.User;
import org.fangzy.security.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AuthoritiesCacheService authoritiesCacheService;

    @Autowired
    private UserCacheService userCacheService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        //查询用户
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, username));

        if(user==null){
            throw new UsernameNotFoundException("用户不存在");
        }

        //将用户信息放入缓存
        userCacheService.savePrincipal(user.getId(),user);

        //将用户权限放入缓存中
        List<String> authorityStrings = authoritiesCacheService.getAuthorities(user.getId());
        if(authorityStrings == null){
        authorityStrings = loadAuthoritiesFromDb(user.getId());
            authoritiesCacheService.saveAuthorities(user.getId(),authorityStrings);
        }

        //返回用户权限
        List<GrantedAuthority> authorities = authorityStrings.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        return new LoginUser(user.getId(), user.getUsername(), user.getPassword(),true, authorities);

    }

    public List<String> loadAuthoritiesFromDb(Integer userId) {
        List<String> result = new ArrayList<>();

        List<Role> roles = userMapper.findRolesByUserId(userId);
        if (roles != null) {
            for (Role role : roles) {
                if (role.getRoleCode() != null && !role.getRoleCode().isBlank()) {
                    result.add(role.getRoleCode());
                }
            }
        }

        List<String> perms = userMapper.findPermissionCodesByUserId(userId);
        if (perms != null) {
            for (String p : perms) {
                if (p != null && !p.isBlank()) {
                    result.add(p);
                }
            }
        }

        return result;
    }


}
