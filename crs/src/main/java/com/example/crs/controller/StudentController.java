package com.example.crs.controller;

import com.example.crs.model.Student; // import Student 

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@CrossOrigin(origins = "http://localhost:5173") // Stay consistent with CourseController for Vue
@RestController
@RequestMapping("/api")
public class StudentController {

	// Task 1: Simulate "in-memory" Student "Database"
	private static final Map<String, Student> studentDatabase = new ConcurrentHashMap<>();

	// generate a test account
	static {
		Student defaultStudent = new Student();
		defaultStudent.setStudentId("1001");
		defaultStudent.setPassword("123456");
		defaultStudent.setName("Test Student");
		defaultStudent.setEmail("test@school.edu");
		studentDatabase.put("1001", defaultStudent);
	}

	// ==========================================
	// Please finish the codes for Step2/3, where you can use AI
	// ==========================================

	// @PostMapping("/login")
	// public ResponseEntity<?> login(...) { ... }
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody StudentLoginRequest loginRequest) { // @RequestBody Map<String, String>
																					// loginRequest
		String userId = loginRequest.getUserId();
		String password = loginRequest.getPassword();

		String role = loginRequest.getRole(); // "STUDENT" or "FACULTY"

		Map<String, Object> response = new HashMap<>();
		// 1. Check Faculty Login (Hardcoded test account for Quiz2)
		if ("FACULTY".equals(role)) {
			if ("faculty1".equals(userId) && "123".equals(password)) {
				response.put("status", "success");
				response.put("userId", userId);
				response.put("role", "FACULTY");
				return ResponseEntity.ok(response);
			} else {
				response.put("status", "error");
				response.put("message", "Invalid Faculty credentials.");
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
			}
			// TODO: Write your implementation here
		}
		// Check Student Login (Outside the FACULTY block)
		// 1. Look up the studentId in studentDatabase
		Student student = studentDatabase.get(userId);
		// 2. Verify if the student exists AND the password matches
		if (student != null && student.getPassword().equals(password)) { // 3. If valid, return ResponseEntity.ok(...)
																			// with their real name and id
			response.put("userId", student.getStudentId());
			response.put("name", student.getName());
			response.put("role", "STUDENT");
			return ResponseEntity.ok(response);
		}
		// 4. If invalid, return HttpStatus.UNAUTHORIZED
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Student ID or password");
	}

	@PostMapping("/remove")
	public ResponseEntity<?> removeStudent(@RequestBody Student theStudent) {
		if (theStudent.getStudentId() == null || ((String) theStudent.getStudentId()).trim().isEmpty()) {
			Map<String, String> errorResponse = new HashMap<>();
			errorResponse.put("message", "Student ID cannot be empty.");
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
		}
		// 1. Check if studentId already exists using studentDatabase.containsKey()
		if (studentDatabase.containsKey(theStudent.getStudentId())) {
			// 2. If it exists, return ResponseEntity.status(HttpStatus.CONFLICT).body(...)
			studentDatabase.remove(theStudent.getStudentId(), theStudent);
			Map<String, Object> response = new HashMap<>();
			response.put("id", theStudent.getStudentId());
			response.put("name", theStudent.getName());
			response.put("message", "This student has been successfully removed");
			return ResponseEntity.ok(response);
		} else {
			Map<String, String> error = new HashMap<>();
			error.put("message", "Student does not exist");
			return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
		}
	}

	// @PostMapping("/register")
	// public ResponseEntity<?> registerStudent(...) { ... }
	@PostMapping("/register")
	public ResponseEntity<?> registerStudent(@RequestBody Student newStudent) {
		// 1. Check if studentId already exists using studentDatabase.containsKey()
		if (studentDatabase.containsKey(newStudent.getStudentId())) {
			// 2. If it exists, return ResponseEntity.status(HttpStatus.CONFLICT).body(...)
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body("Student ID" + newStudent.getStudentId() + " already exists.");
		}
		// 3. If it doesn't exist, save it to your map:
		studentDatabase.put(newStudent.getStudentId(), newStudent);
		// 4. Return HttpStatus.CREATED response.
		return ResponseEntity.status(HttpStatus.CREATED).body(newStudent);
		// TODO: Write your implementation here
	}

}
