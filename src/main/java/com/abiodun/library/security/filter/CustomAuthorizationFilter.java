//package com.abiodun.library.security.filter;
//
//import com.abiodun.library.repositories.AuthorRepository;
//
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.Cookie;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.util.AntPathMatcher;
//import lombok.AllArgsConstructor;
//import lombok.NonNull;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//import java.util.List;
//
//import static org.springframework.http.HttpHeaders.AUTHORIZATION;
//import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
//
//@Component
//@AllArgsConstructor
//@Slf4j
//public class CustomAuthorizationFilter extends OncePerRequestFilter {
//
//    private final AuthorRepository authorRepository;
//    private final AntPathMatcher pathMatcher = new AntPathMatcher();
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    @NonNull HttpServletResponse response,
//                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
//
//        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        String requestPath = request.getRequestURI();
//        boolean isRequestPathPublic = isPublicEndpoint(requestPath);
//        if (isRequestPathPublic) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//        String authorizationHeader = request.getHeader(AUTHORIZATION);
//        String token = null;
//
//        if (authorizationHeader != null && authorizationHeader.startsWith(JWT_PREFIX)) {
//            token = authorizationHeader.substring(JWT_PREFIX.length()).strip();
//        } else {
//            token = getTokenFromCookies(request);
//        }
//
//        if (token != null) {
//            if (isTokenBlacklisted(response, token)) return;
//            if (!isAuthorized(token, response)) return;
//        } else {
//            sendErrorResponse(response, "Access token required");
//            return;
//        }
//        filterChain.doFilter(request, response);
//    }
//
//    private boolean isTokenBlacklisted(HttpServletResponse response, String token) throws IOException {
//        if (authService.isTokenBlacklisted(token)) {
//            sendErrorResponse(response,"expired token");
//            return true;
//        }
//        return false;
//    }
//
//    private boolean isAuthorized(String token, HttpServletResponse response) throws IOException {
//        Algorithm algorithm = Algorithm.RSA512(rsaKeys.publicKey(), rsaKeys.privateKey());
//        DecodedJWT decodedJWT;
//        try {
//            JWTVerifier jwtVerifier = JWT.require(algorithm)
//                    .withIssuer("OriginalInvoiceAccessToken")
//                    .withClaimPresence("roles")
//                    .withClaimPresence("principal")
//                    .withClaimPresence("credentials")
//                    .build();
//
//            decodedJWT = jwtVerifier.verify(token);
//        } catch (JWTVerificationException exception) {
//            sendErrorResponse(response,"Expired or invalid token");
//            return false;
//        }
//
//
//        List<? extends GrantedAuthority> authorities = decodedJWT.getClaim("roles")
//                .asList(SimpleGrantedAuthority.class);
//        String principal = decodedJWT.getClaim("principal").asString();
//        User user = userRepository.findByEmail(principal)
//                .orElseThrow(() -> new UsernameNotFoundException("Invalid credential Provided"));
//
//        if (!token.equals(user.getCurrentToken())) {
//            sendErrorResponse(response, "Session expired - Please Try logging in again");
//            return false;
//        }
//        String credentials = decodedJWT.getClaim("credentials").asString();
//        Authentication authentication = new UsernamePasswordAuthenticationToken(principal, credentials, authorities);
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//        return true;
//    }
//
//    private boolean isPublicEndpoint(String requestPath) {
//        for (String pattern : PUBLIC_ENDPOINTS) {
//            if (pathMatcher.match(pattern, requestPath)) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//    private String getTokenFromCookies(HttpServletRequest request) {
//        Cookie[] cookies = request.getCookies();
//        if (cookies != null) {
//            for (Cookie cookie : cookies) {
//                if ("accessToken".equals(cookie.getName())) {
//                    return cookie.getValue();
//                }
//            }
//        }
//        return null;
//    }
//
//    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
//        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//        response.setContentType(APPLICATION_JSON_VALUE);
//        response.getWriter().write("{\"error\": \"" + message + "\"}");
//        response.getWriter().flush();
//    }
//}
