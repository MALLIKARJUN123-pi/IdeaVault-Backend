package com.ideavault.backend.config;

import com.ideavault.backend.entity.Idea;
import com.ideavault.backend.entity.User;
import com.ideavault.backend.repository.IdeaRepository;
import com.ideavault.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseSeeder.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private IdeaRepository ideaRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            logger.info("Database already seeded. Skipping seeder.");
            return;
        }

        logger.info("Database is empty. Seeding initial users and ideas...");

        // Create Seed Users
        User jane = User.builder()
                .name("Jane Doe")
                .email("jane@example.com")
                .password(encoder.encode("password"))
                .role("ROLE_USER")
                .build();

        User admin = User.builder()
                .name("John Admin")
                .email("admin@example.com")
                .password(encoder.encode("password"))
                .role("ROLE_ADMIN")
                .build();

        userRepository.saveAll(Arrays.asList(jane, admin));

        // Create Seed Ideas for Jane Doe
        Idea idea1 = Idea.builder()
                .user(jane)
                .title("AI Automated Meeting Minutes Generator")
                .description("A service that connects to zoom/teams meetings, transcribes the conversation, and uses LLMs to compile summaries, assign action items, and email them to the team.")
                .category("Artificial Intelligence")
                .tags("AI,SaaS,Productivity")
                .status("In Progress")
                .priority("High")
                .notes("Integrate with Zoom and Teams APIs.")
                .favorite(true)
                .pinned(true)
                .color("#1890ff")
                .build();

        Idea idea2 = Idea.builder()
                .user(jane)
                .title("Decentralized Micro-Donations Platform")
                .description("A platform for creators to receive micro-donations in stablecoins, with zero gas fees and instant settlement.")
                .category("Web3 & Blockchain")
                .tags("Crypto,Finance")
                .status("New")
                .priority("Medium")
                .notes("Research gasless L2 chains.")
                .favorite(false)
                .pinned(false)
                .color("#722ed1")
                .build();

        Idea idea3 = Idea.builder()
                .user(jane)
                .title("Local-first Markdown Editor")
                .description("An offline-capable markdown editor with bidirectional linking, mind mapping, and encrypted sync between devices.")
                .category("Productivity")
                .tags("Markdown,Web App")
                .status("Completed")
                .priority("Low")
                .notes("Focus on offline availability first.")
                .favorite(true)
                .pinned(false)
                .color("#52c41a")
                .build();

        Idea idea4 = Idea.builder()
                .user(jane)
                .title("Smart Grocery List Planner")
                .description("App that tracks expiration dates, generates recipes based on what is in the fridge, and auto-builds grocery lists.")
                .category("Lifestyle")
                .tags("Mobile App,AI")
                .status("New")
                .priority("Medium")
                .notes("Plan to launch on iOS first.")
                .favorite(false)
                .pinned(false)
                .color("#fa8c16")
                .build();

        ideaRepository.saveAll(Arrays.asList(idea1, idea2, idea3, idea4));

        logger.info("Programmatic seeding completed successfully.");
    }
}
