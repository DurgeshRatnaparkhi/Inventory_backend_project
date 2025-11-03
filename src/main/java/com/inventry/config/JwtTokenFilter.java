package com.inventry.config;

import com.inventry.service.serviceimpl.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component //  Marks as Spring Bean for automatic filter registration
public class JwtTokenFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider; //  JWT utility class
    private final UserDetailsServiceImpl userDetailsService; //  Loads user details from DB

    public JwtTokenFilter(JwtTokenProvider tokenProvider, UserDetailsServiceImpl userDetailsService) {
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI(); //  Current request path

        //  Skip authentication for login and register endpoints
        if (path.equals("/api/auth/login")
                || path.equals("/api/auth/register-admin")
                || path.equals("/api/auth/register-user")) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = parseJwt(request); //  Extract token from Authorization header
        if (jwt != null && tokenProvider.validateToken(jwt)) { //  Validate token
            String username = tokenProvider.getUsernameFromToken(jwt); //  Extract username

            //  Load user details from DB
            var userDetails = userDetailsService.loadUserByUsername(username);

            //  Build authentication object with authorities
            var authentication = new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities()
            );

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request)); //  Set request details

            //  Set authentication in SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response); // Continue filter chain
    }

    //  Extract Bearer token from Authorization header
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7); //  Remove "Bearer " prefix
        }
        return null; //  No token found
    }
}
