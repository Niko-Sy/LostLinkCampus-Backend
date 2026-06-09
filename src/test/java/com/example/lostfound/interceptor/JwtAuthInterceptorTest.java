package com.example.lostfound.interceptor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.example.lostfound.exception.UnauthorizedException;
import com.example.lostfound.mapper.UserMapper;
import com.example.lostfound.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class JwtAuthInterceptorTest {
    private final JwtUtil jwtUtil = mock(JwtUtil.class);
    private final UserMapper userMapper = mock(UserMapper.class);
    private final JwtAuthInterceptor interceptor = new JwtAuthInterceptor(jwtUtil, userMapper);

    @Test
    void publicItemListDoesNotRequireLogin() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/items");

        assertDoesNotThrow(() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
        verifyNoInteractions(jwtUtil, userMapper);
    }

    @Test
    void publicItemDetailDoesNotRequireLogin() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/items/1");

        assertDoesNotThrow(() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
        verifyNoInteractions(jwtUtil, userMapper);
    }

    @Test
    void publicViewIncreaseDoesNotRequireLogin() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/items/1/view/increase");

        assertDoesNotThrow(() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
        verifyNoInteractions(jwtUtil, userMapper);
    }

    @Test
    void itemWriteApiRequiresLogin() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/items");

        assertThrows(UnauthorizedException.class,
                () -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
        verifyNoInteractions(jwtUtil, userMapper);
    }

    @Test
    void privateItemDetailRequiresLogin() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/items/1/private-detail");

        assertThrows(UnauthorizedException.class,
                () -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
        verifyNoInteractions(jwtUtil, userMapper);
    }

    @Test
    void adminApiRequiresLogin() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/admin/items/1/similar");

        assertThrows(UnauthorizedException.class,
                () -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
        verifyNoInteractions(jwtUtil, userMapper);
    }
}
