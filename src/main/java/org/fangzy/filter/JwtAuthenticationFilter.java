package org.fangzy.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.fangzy.service.impl.AuthoritiesCacheService;
import org.fangzy.service.impl.UserDetailsServiceImpl;
import org.fangzy.utils.JwtUtil;
import org.fangzy.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private AuthoritiesCacheService authoritiesCacheService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        //如果是登⼊地址 就不需要验证token
        String usr=request.getRequestURI();
        if ("/user/login".equals(usr) || "/user/register".equals(usr)){
            filterChain.doFilter(request,response);
        }else{
            //验证token

            //从header中获取token
            String token=request.getHeader("Authorization");
            //验证token
            if (token==null || token.isEmpty()){
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,"token不能为空");
                return;
            }
            if (!JwtUtil.verifyToken(token)){
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,"token验证失败");
            }

            //从token中获取⽤户信息
            Map<String, Object> claims = JwtUtil.parseClaims(token);

            //将用户信息存入线程
            ThreadLocalUtil.set(claims);

            Integer userId = (Integer) claims.get("id");
            String username = claims.get("username").toString();

            //需要更改
            List<GrantedAuthority> authorities = authoritiesCacheService.getAuthorities(userId)
                    .stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());

            //构造UserDetails对象（不需要密码）
            UserDetails userDetails = new User(username, "", authorities);

            // 6. 构建已认证的Authentication对象username
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, token, authorities);

            // 7. 存入SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        filterChain.doFilter(request,response);
    }

}