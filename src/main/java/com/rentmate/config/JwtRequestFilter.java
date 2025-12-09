package com.rentmate.config;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import com.rentmate.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

import io.jsonwebtoken.security.SignatureException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private final AntPathMatcher AntPathMatcher = new AntPathMatcher();

    // Skip the filter for these endpoints
    private final List<String> excludedEndpoints = Arrays.asList(
            "/auth/login",
            "/auth/register",
            "/mail",
            "/auth/logout"
    );
    @Autowired
    private JwtUtils jwtUtils;

    @Autowired 
    private UserDetailsService userDetailsService;
    
    @Value("${jwt.cookie-name}")
    private String cookieName;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
         FilterChain filterChain) throws ServletException, IOException {
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'doFilterInternal'");
        try {
            String email, jwt;

            Cookie cookie = WebUtils.getCookie(request, cookieName);

            if(cookie != null) {
                jwt = cookie.getValue();
            } else {
                throw new BadCredentialsException("Expired or missing JWT");
            }

            email = jwtUtils.getEmail(jwt);

            if(email != null && SecurityContextHolder.getContext().getAuthentication() == null){
                User userDetails = (User) userDetailsService.loadUserByUsername(email);

                if(jwtUtils.isTokenValid(jwt,userDetails.getUsername())){
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        userDetails,null, userDetails.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    throw new BadCredentialsException("Invalid JWT");
                }
            }
            //Continue the filter chain
            filterChain.doFilter(request, response);
        } catch (BadCredentialsException | UsernameNotFoundException | SignatureException e){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Authorization error: " + e.getMessage());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Error processing the JWT: " + e.getMessage());
        }
    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request){
        final String uri = request.getRequestURI();
        return excludedEndpoints.stream().anyMatch(p -> AntPathMatcher.match(p,uri));
    }
}
