package com.mycompany.chatrealtime.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        log.error("Responding with unauthorized error. Message - {}", authException.getMessage());

        response.setContentType("application/json;charset=UTF-8"); // Dữ liệu server trả về là JSON, và được mã hóa theo UTF-8.
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // Đặt mã trạng thái HTTP cho response là 401 Unauthorized

        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("error", "Unauthorized"); // loại lỗi
        errorDetails.put("message", authException.getMessage()); // in ra lí do sao lỗi
        errorDetails.put("path", request.getServletPath()); // thông báo API nào bị lỗi

        ObjectMapper mapper = new ObjectMapper(); // Dùng để chuyển đổi giữa Object Java ↔ JSON string
        response.getWriter().write(mapper.writeValueAsString(errorDetails)); // Ghi JSON đó vào body HTTP rồi Gửi trả cho client
    }
}
