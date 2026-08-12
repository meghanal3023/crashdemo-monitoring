package com.example.crashdemo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.crashdemo.service.CrashService;

@RestController
@RequestMapping("/api")
public class CrashController {
	
	 private final CrashService crashService;
	 
	 public CrashController(CrashService crashService) {
	        this.crashService = crashService;
	    }
	
	    @GetMapping("/health")
	    public String health() {
	        return "Application is running successfully";
	    }

	    @GetMapping("/crash")
	    public String crash() {
	    	crashService.crashApplication();
	        return "This will never excecute";
	    }
	}
