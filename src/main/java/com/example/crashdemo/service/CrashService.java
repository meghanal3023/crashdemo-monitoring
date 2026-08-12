package com.example.crashdemo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class CrashService {
	
	public void crashApplication() {
		
		List<byte[]> memory = new ArrayList<>();

		try {
            while (true) {
                memory.add(new byte[10 * 1024 * 1024]);
            }
        } catch (OutOfMemoryError e) {
            e.printStackTrace();

            // Force JVM termination
            System.exit(1);
        }
}
}