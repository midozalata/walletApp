package com.monsters.provider.asmeBank.exceptionHandler;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AdviceController {
	 private static final String APP_PACKAGE_PREFIX = "com.monolotic.banking_system.bankingDemo";

	    @ExceptionHandler(Exception.class)
	    public ResponseEntity<Map<String, Object>> handleAllExceptions(Exception ex) {
	        Map<String, Object> body = new HashMap<>();
	        
	        // 1. Basic error metadata
	        body.put("timestamp", LocalDateTime.now());
	        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
	        body.put("error", HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
	        body.put("exception_type", ex.getClass().getName());
	        body.put("message", ex.getMessage());

	        StackTraceElement[] stackTrace = ex.getStackTrace();

	        // 2. Filter out internal framework lines to get ONLY your application's trail
	        List<Map<String, Object>> applicationTrace = Arrays.stream(stackTrace)
	                .filter(element -> element.getClassName().startsWith(APP_PACKAGE_PREFIX))
	                .map(element -> {
	                    Map<String, Object> frame = new HashMap<>();
	                    frame.put("file_name", element.getFileName());
	                    frame.put("class_name", element.getClassName());
	                    frame.put("method_name", element.getMethodName());
	                    frame.put("line_number", element.getLineNumber());
	                    return frame;
	                })
	                .collect(Collectors.toList());

	        // 3. Pinpoint the specific line in YOUR code where it broke
	        if (!applicationTrace.isEmpty()) {
	            // The first element in this filtered list is the exact line in your code that failed
	            Map<String, Object> originPoint = applicationTrace.get(0);
	            body.put("failed_at_class", originPoint.get("class_name"));
	            body.put("failed_at_method", originPoint.get("method_name"));
	            body.put("failed_at_line", originPoint.get("line_number"));
	        } else if (stackTrace.length > 0) {
	            // Fallback: If your package isn't in the trace at all, return the raw top element
	            body.put("failed_at_class", stackTrace[0].getClassName());
	            body.put("failed_at_method", stackTrace[0].getMethodName());
	            body.put("failed_at_line", stackTrace[0].getLineNumber());
	        }

	        // 4. Attach the clean, filtered sequence of how it happened
	        body.put("application_call_chain", applicationTrace);

	        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
	    }
	}