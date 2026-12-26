package com.codeb.mis.health;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.codeb.mis.user.UserService;

@Service
public class HealthService {

    private static final Logger logger = LoggerFactory.getLogger(HealthService.class);

    private final UserService userService;

    public HealthService(UserService userService) {
        this.userService = userService;
    }

    public HealthResponse getHealth() {
        try {
            return new HealthResponse("UP", "UP", userService.countUsers());
        } catch (DataAccessException exception) {
            logger.warn("Database health check failed", exception);
            return new HealthResponse("UP", "DOWN", null);
        }
    }
}
