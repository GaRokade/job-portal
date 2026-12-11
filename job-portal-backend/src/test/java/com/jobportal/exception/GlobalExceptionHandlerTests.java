//package com.jobportal.exception;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.when;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//
//import jakarta.servlet.http.HttpServletRequest;
//
//class GlobalExceptionHandlerTests {
//
//    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
//
//    private HttpServletRequest request() {
//        HttpServletRequest req = mock(HttpServletRequest.class);
//        when(req.getRequestURI()).thenReturn("/api/test");
//        return req;
//    }
//
//    @Test
//    void notFoundShouldMapTo404() {
//        ResponseEntity<ApiError> response =
//                handler.handleNotFound(new ResourceNotFoundException("Job not found with id 9"), request());
//
//        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//        assertEquals("Job not found with id 9", response.getBody().message());
//        assertEquals("/api/test", response.getBody().path());
//    }
//
//    @Test
//    void duplicateShouldMapTo409() {
//        ResponseEntity<ApiError> response =
//                handler.handleDuplicate(new DuplicateResourceException("Already applied"), request());
//
//        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
//    }
//
//    @Test
//    void unexpectedErrorShouldHideInternalMessage() {
//        ResponseEntity<ApiError> response =
//                handler.handleUnexpected(new RuntimeException("password=secret in SQL"), request());
//
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//        assertEquals("Something went wrong. Please try again later", response.getBody().message());
//    }
//@Test
//void accessDeniedShouldMapTo403() {
//    ResponseEntity<ApiError> response =
//            handler.handleAccessDenied(new AccessDeniedException("denied"), request());
//
//    assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
//    assertEquals("You do not have permission to perform this action", response.getBody().message());
//}
//}