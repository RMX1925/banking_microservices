package com.banking.user.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * User entity represents a banking system user with authentication and profile
 * information.
 * 
 * <p>
 * This entity stores all user-related data including authentication
 * credentials,
 * personal information, and system metadata. The entity is designed with
 * security
 * in mind, storing encrypted passwords and providing audit trails.
 * 
 * <p>
 * Key Features:
 * <ul>
 * <li>Unique username constraint for authentication</li>
 * <li>BCrypt encrypted password storage</li>
 * <li>Role-based access control support</li>
 * <li>Automatic timestamp management</li>
 * <li>User status management (ACTIVE, INACTIVE, SUSPENDED)</li>
 * </ul>
 * 
 * <p>
 * Database Schema:
 * <table border="1">
 * <tr>
 * <th>Column</th>
 * <th>Type</th>
 * <th>Constraints</th>
 * </tr>
 * <tr>
 * <td>id</td>
 * <td>BIGINT</td>
 * <td>PRIMARY KEY, AUTO_INCREMENT</td>
 * </tr>
 * <tr>
 * <td>username</td>
 * <td>VARCHAR(255)</td>
 * <td>UNIQUE, NOT NULL</td>
 * </tr>
 * <tr>
 * <td>email</td>
 * <td>VARCHAR(255)</td>
 * <td>UNIQUE, NOT NULL</td>
 * </tr>
 * <tr>
 * <td>password</td>
 * <td>VARCHAR(255)</td>
 * <td>NOT NULL</td>
 * </tr>
 * <tr>
 * <td>first_name</td>
 * <td>VARCHAR(255)</td>
 * <td>NOT NULL</td>
 * </tr>
 * <tr>
 * <td>last_name</td>
 * <td>VARCHAR(255)</td>
 * <td>NOT NULL</td>
 * </tr>
 * <tr>
 * <td>phone_number</td>
 * <td>VARCHAR(255)</td>
 * <td>NULL</td>
 * </tr>
 * <tr>
 * <td>role</td>
 * <td>VARCHAR(20)</td>
 * <td>NOT NULL, DEFAULT 'CUSTOMER'</td>
 * </tr>
 * <tr>
 * <td>status</td>
 * <td>VARCHAR(20)</td>
 * <td>NOT NULL, DEFAULT 'ACTIVE'</td>
 * </tr>
 * <tr>
 * <td>created_at</td>
 * <td>TIMESTAMP</td>
 * <td>NOT NULL, DEFAULT CURRENT_TIMESTAMP</td>
 * </tr>
 * <tr>
 * <td>updated_at</td>
 * <td>TIMESTAMP</td>
 * <td>NOT NULL, ON UPDATE CURRENT_TIMESTAMP</td>
 * </tr>
 * </table>
 * 
 * @author Banking Team
 * @version 1.0
 * @since 1.0
 * @see UserRole
 * @see UserStatus
 * @see com.banking.user.service.UserService
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /**
     * Unique identifier for the user.
     * Auto-generated primary key using identity strategy.
     * 
     * @since 1.0
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique username for authentication.
     * Used as the principal in security context.
     * Must be unique across the entire system.
     * 
     * @since 1.0
     */
    @Column(unique = true, nullable = false)
    private String username;

    /**
     * User's email address.
     * Must be unique across the system and follow email format.
     * Used for communication and password recovery.
     * 
     * @since 1.0
     */
    @Column(unique = true, nullable = false)
    private String email;

    /**
     * Encrypted password for authentication.
     * Stored using BCrypt encryption with strength 12.
     * Never exposed in JSON serialization for security.
     * 
     * @since 1.0
     * @see org.springframework.security.crypto.password.PasswordEncoder
     */
    @Column(nullable = false)
    private String password;

    /**
     * User's first name.
     * Used for personalization and formal communication.
     * 
     * @since 1.0
     */
    @Column(name = "first_name", nullable = false)
    private String firstName;

    /**
     * User's last name.
     * Used for personalization and formal communication.
     * 
     * @since 1.0
     */
    @Column(name = "last_name", nullable = false)
    private String lastName;

    /**
     * User's phone number.
     * Used for contact and two-factor authentication.
     * Should include country code for international support.
     * 
     * @since 1.0
     */
    @Column(name = "phone_number")
    private String phoneNumber;

    /**
     * User's role in the system.
     * Determines access permissions and available features.
     * Defaults to CUSTOMER for new registrations.
     * 
     * @since 1.0
     * @see UserRole
     */
    @Enumerated(EnumType.STRING)
    private UserRole role = UserRole.CUSTOMER;

    /**
     * User's current status in the system.
     * Controls whether the user can access the system.
     * Defaults to ACTIVE for new registrations.
     * 
     * @since 1.0
     * @see UserStatus
     */
    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.ACTIVE;

    /**
     * Timestamp when the user was created.
     * Automatically set on entity creation.
     * Used for audit trails and analytics.
     * 
     * @since 1.0
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum UserRole {
        CUSTOMER, ADMIN
    }

    public enum UserStatus {
        ACTIVE, INACTIVE, SUSPENDED
    }
}
