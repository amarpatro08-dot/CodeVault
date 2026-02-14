package com.snippets.code_snippet_manager;

import com.snippets.code_snippet_manager.model.Role;
import com.snippets.code_snippet_manager.model.enums.ERole;
import com.snippets.code_snippet_manager.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling; // Add this if needed for other features, not directly for auth

@SpringBootApplication
public class CodeSnippetManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeSnippetManagerApplication.class, args);
    }

    // This bean will run once after the application context is loaded
    @Bean
    public CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {
            // Check if ROLE_USER exists, if not, create it
            if (roleRepository.findByName(ERole.ROLE_USER).isEmpty()) {
                roleRepository.save(new Role(null, ERole.ROLE_USER));
                System.out.println("ROLE_USER created.");
            }
            // Optionally add other roles like MODERATOR, ADMIN
            if (roleRepository.findByName(ERole.ROLE_ADMIN).isEmpty()) {
                roleRepository.save(new Role(null, ERole.ROLE_ADMIN));
                System.out.println("ROLE_ADMIN created.");
            }
        };
    }
}